package com.hansholz.bestenotenapp.screens.home.greetings

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.greeting_entries_done
import bestenotenapp.composeapp.generated.resources.greeting_entries_tomorrow
import bestenotenapp.composeapp.generated.resources.greeting_special_day
import bestenotenapp.composeapp.generated.resources.greeting_subject_done
import bestenotenapp.composeapp.generated.resources.greeting_subject_facts
import bestenotenapp.composeapp.generated.resources.greeting_subject_jokes
import bestenotenapp.composeapp.generated.resources.greeting_test_today
import bestenotenapp.composeapp.generated.resources.greeting_week_numbers
import com.hansholz.bestenotenapp.homework.HomeworkStatus
import com.hansholz.bestenotenapp.homework.HomeworkType
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.math.roundToInt

private val subjectPrefixes =
    listOf(
        "math" to listOf("mathe"),
        "german" to listOf("deutsch"),
        "english" to listOf("englisch"),
        "french" to listOf("französisch"),
        "latin" to listOf("latein"),
        "spanish" to listOf("spanisch"),
        "russian" to listOf("russisch"),
        "biology" to listOf("bio"),
        "chemistry" to listOf("chemie"),
        "physics" to listOf("physik"),
        "astronomy" to listOf("astronomie"),
        "history" to listOf("geschichte"),
        "geography" to listOf("geogra", "erdkunde"),
        "politics" to listOf("gemeinschaftskunde", "politik", "sozialkunde", "grw"),
        "art" to listOf("kunst"),
        "music" to listOf("musik"),
        "sport" to listOf("sport"),
        "computer" to listOf("informatik"),
        "ethics" to listOf("ethik", "philosophie"),
        "economics" to listOf("wirtschaft", "wth"),
        "technology" to listOf("technik", "tc", "werken"),
    )

val languageKeys = listOf("german", "english", "french", "latin", "spanish", "russian")

fun subjectKey(subject: String) =
    subjectPrefixes.firstOrNull { [_, prefixes] -> prefixes.any { subject.startsWith(it, ignoreCase = true) } }?.first
        ?: "religion".takeIf { subject.contains(it, ignoreCase = true) }

fun GreetingContext.subjectGreetings(
    day: SchoolDay,
    unfinished: List<SchoolLesson>,
): List<Greeting> =
    buildList {
        val subjects = unfinished.map { it.subject }.distinct()
        val values =
            buildMap {
                subjects.forEach { subject ->
                    val key = subjectKey(subject) ?: return@forEach
                    val lessons = day.lessons.filter { it.subject == subject }
                    put(key, subject)
                    put("${key}Double", subject.takeIf { it in day.doubles })
                    put("${key}First", subject.takeIf { day.lessons.first() in unfinished && day.lessons.first().subject == it })
                    put("${key}Last", subject.takeIf { day.lessons.last().subject == it })
                    put("${key}Single", subject.takeIf { lessons.size == 1 && lessons.first().let { it.from.minutesUntil(it.to) <= 45 } })
                    if (key == "geography") put("geographyRoom", lessons.first().room)
                }
                val languages = subjects.filter { subjectKey(it) in languageKeys }
                if (languages.size > 2) put("threeLanguages", list(languages))
            }.toList().toTypedArray()
        add(Res.array.greeting_subject_jokes, 20, *values)
        add(Res.array.greeting_subject_facts, 12, *values)
    }

fun GreetingContext.testGreetings(
    day: SchoolDay,
    unfinished: List<SchoolLesson>,
): List<Greeting> =
    buildList {
        val entries = homework.filter { it.type == HomeworkType.TEST && it.status != HomeworkStatus.DELETED }
        val exams = day.lessons.filter { it.isExam }
        val tests =
            day.lessons.filter { lesson ->
                lesson.isTest ||
                    entries.any {
                        it.dueDate == today &&
                            if (it.lessonNumber == null) {
                                it.subjectId == lesson.subjectId?.toString()
                            } else {
                                it.lessonNumber == lesson.nr && (it.subjectId == null || it.subjectId == lesson.subjectId?.toString())
                            }
                    }
            }
        val hasOtherTest = entries.any { entry -> entry.dueDate == today && tests.none { it.subjectId?.toString() == entry.subjectId } }
        val isOnlyTest =
            exams.isEmpty() && !hasOtherTest && tests.distinctBy { it.subject }.size == 1 &&
                week.all { it != null && (it.date == today || it.lessons.none { lesson -> lesson.isTest || lesson.isExam }) } &&
                entries.none { it.dueDate != today && it.dueDate in monday..monday.plus(6, DateTimeUnit.DAY) }
        (exams + tests).distinctBy { it.subject }.filter { it in unfinished }.forEach { lesson ->
            val block = day.lessons.dropWhile { it != lesson }.takeWhile { it.subject == lesson.subject }
            val after =
                day.lessons
                    .filter { it.from > block.last().from }
                    .map { it.subject }
                    .distinct()
            // The lesson is not known if there is only an entry for one of several lessons of the subject
            val isBefore = time < lesson.from && (lesson.isTest || lesson.isExam || day.lessons.count { it.subject == lesson.subject } == block.size)
            val second =
                tests.find { it.from > lesson.from && it.subject != lesson.subject }.takeIf { exams.isEmpty() && !hasOtherTest && tests.distinctBy { it.subject }.size == 2 }
            add(
                Res.array.greeting_test_today,
                80,
                "subject" to lesson.subject.takeIf { lesson !in exams },
                "examSubject" to lesson.subject.takeIf { lesson in exams && stage != null },
                "exam" to exam,
                "lesson" to lesson.nr.toString().takeIf { isBefore },
                "start" to lesson.from.text().takeIf { isBefore },
                "end" to
                    block
                        .last()
                        .to
                        .text()
                        .takeIf { isBefore },
                "after" to list(after).takeIf { after.size in 1..2 && lesson == unfinished.first() && lesson.subject !in after },
                "second" to second?.subject,
                "secondStart" to second?.from?.text(),
                "firstLesson" to flag(isBefore && lesson == day.lessons.first()),
                "onlyThisWeek" to flag(isOnlyTest),
                "beforeStart" to flag(isBefore),
                id = lesson.subject,
            )
        }
    }

fun GreetingContext.entryGreetings(
    tomorrow: SchoolDay,
    isAfterSchool: Boolean,
): List<Greeting> =
    buildList {
        val entries = homework.filter { it.status != HomeworkStatus.DELETED }
        val forTomorrow = entries.filter { it.dueDate == tomorrow.date }
        val [open, done] = forTomorrow.partition { it.status == HomeworkStatus.OPEN }
        val hasTest = tomorrow.lessons.any { it.isTest || it.isExam }
        if (open.isEmpty() && done.isNotEmpty() && !hasTest) {
            add(
                Res.array.greeting_entries_done,
                30,
                "count" to done.size.from(2),
                "evening" to flag(now.hour >= 18),
            )
        } else if (isAfterSchool && entries.isNotEmpty()) {
            val later =
                entries
                    .filter {
                        it.status == HomeworkStatus.OPEN && it.type == HomeworkType.HOMEWORK && it.subjectName != null && tomorrow.date.daysUntil(it.dueDate) in 1..5 &&
                            open.none { other -> other.subjectName == it.subjectName }
                    }.minByOrNull { it.dueDate }
            add(
                Res.array.greeting_entries_tomorrow,
                30,
                "count" to forTomorrow.size.from(2),
                "done" to done.size.from(1),
                "single" to forTomorrow.singleOrNull()?.subjectName,
                "homework" to open.find { it.type == HomeworkType.HOMEWORK }?.subjectName,
                "test" to open.find { it.type == HomeworkType.TEST }?.subjectName,
                "open" to open.singleOrNull()?.subjectName.takeIf { done.isNotEmpty() },
                "note" to open.find { it.type == HomeworkType.NOTE }?.subjectName,
                "later" to later?.subjectName,
                "laterDay" to later?.let { weekday(it.dueDate) },
                "openCount" to open.size.from(2),
                "none" to flag(forTomorrow.isEmpty() && !hasTest),
                "dayAfterFree" to flag(entries.none { it.dueDate == tomorrow.date.plus(1, DateTimeUnit.DAY) }),
            )
        }
    }

fun GreetingContext.weekGreetings(
    day: SchoolDay,
    week: List<SchoolDay>,
): List<Greeting> =
    buildList {
        val schoolDays = week.filter { it.start != null }
        val lessons = schoolDays.flatMap { it.lessons }
        val weekday = today.dayOfWeek
        val yesterday = week.getOrNull(weekday.isoDayNumber - 2)
        val end = day.end!!
        val counts = lessons.groupingBy { it.subject }.eachCount()

        if (time < end && schoolDays.size > 2) {
            val others = schoolDays - day
            val easyDay = schoolDays.filter { it.date > today }.minByOrNull { it.lessons.size }?.takeIf { easy -> schoolDays.count { it.lessons.size <= easy.lessons.size } == 1 }
            add(
                Res.array.greeting_special_day,
                20,
                "shortest" to
                    day.lessons.size
                        .from(2)
                        .takeIf { others.all { it.lessons.size > day.lessons.size } },
                "longest" to
                    day.lessons.size
                        .from(2)
                        .takeIf { others.all { it.lessons.size < day.lessons.size } },
                "longestEnd" to end.text().takeIf { others.all { it.end!! < end } },
                "earliestEnd" to end.text().takeIf { others.all { it.end!! > end } },
                "onlyLate" to day.start!!.text().takeIf { others.all { it.start!!.minutesUntil(day.start) >= 30 } },
                "yesterdayEnd" to yesterday?.end?.text(),
                "todayEnd" to end.text().takeIf { yesterday?.end != null && end.minutesUntil(yesterday.end) >= 90 },
                "easyDay" to easyDay?.let { weekday(it.date) },
                "easyLessons" to easyDay?.lessons?.size?.from(2),
                "without" to counts.keys.find { subject -> others.size == 4 && subject !in day.subjects && others.all { subject in it.subjects } },
            )
        }

        val finishedLessons = schoolDays.filter { it.date < today }.sumOf { it.lessons.size } + day.lessons.count { it.to <= time }
        val top = counts.maxBy { it.value }.takeIf { top -> counts.count { it.value == top.value } == 1 }
        val rare = counts.filter { it.value == 1 }.keys
        val pair =
            counts.keys.toList().let { subjects ->
                subjects.firstNotNullOfOrNull { first ->
                    subjects
                        .dropWhile { it != first }
                        .drop(1)
                        .find { second -> top != null && counts.getValue(first) + counts.getValue(second) == top.value }
                        ?.let { first to it }
                }
            }
        val rooms = lessons.map { it.room }
        val roomCounts = rooms.groupingBy { it }.eachCount()
        val topRoom = roomCounts.maxBy { it.value }.takeIf { top -> null !in rooms && roomCounts.values.count { it == top.value } == 1 }
        val mostlyDaily = counts.keys.firstOrNull { subject -> schoolDays.size == 5 && schoolDays.count { subject in it.subjects } == 4 }
        val lateDay = schoolDays.maxBy { it.start!! }
        val earlyStart =
            (schoolDays - lateDay)
                .map { it.start!! }
                .distinct()
                .singleOrNull()
                ?.takeIf { it < lateDay.start!! && schoolDays.size == 5 }
        add(
            Res.array.greeting_week_numbers,
            12,
            "lessons" to lessons.size.from(2),
            "done" to finishedLessons.from(2).takeIf { weekday != DayOfWeek.MONDAY },
            "left" to (lessons.size - finishedLessons).from(2),
            "subjects" to counts.size.from(2),
            "rooms" to roomCounts.size.from(2).takeIf { null !in rooms },
            "top" to top?.key,
            "topLessons" to top?.value?.from(2),
            "rare" to rare.firstOrNull(),
            "pairA" to pair?.first,
            "pairB" to pair?.second,
            "half" to finishedLessons.from(2).takeIf { finishedLessons * 2 == lessons.size },
            "roomChanges" to schoolDays.sumOf { it.lessons.zipWithNext().count { [first, second] -> first.room != second.room } }.from(2).takeIf { null !in rooms },
            "topRoom" to topRoom?.key,
            "topRoomLessons" to topRoom?.value?.from(2),
            "canceled" to week.sumOf { it.canceled.size }.from(2),
            "hours" to (lessons.sumOf { it.from.minutesUntil(it.to) } / 60f).roundToInt().from(2),
            "mornings" to schoolDays.count { it.date > today }.from(2).takeIf { weekday <= DayOfWeek.WEDNESDAY },
            "early" to (schoolDays.size - 1).from(2),
            "earlyStart" to earlyStart?.text(),
            "lateDay" to weekday(lateDay.date).takeIf { earlyStart != null },
            "rareToday" to rare.find { it in day.subjects },
            "share" to top?.let { (it.value * 100f / lessons.size).roundToInt() }?.from(2),
            "fourDays" to mostlyDaily,
            "freeOf" to mostlyDaily?.let { subject -> weekday(schoolDays.first { subject !in it.subjects }.date) },
        )

        val pastDays =
            (1..14)
                .map { today.minus(it, DateTimeUnit.DAY) }
                .filter { it.dayOfWeek <= DayOfWeek.FRIDAY }
                .map { schoolDay(it) }
                .takeWhile { it != null }
        day.subjects.forEach { subject ->
            val subjectLessons = day.lessons.filter { it.subject == subject }
            val left = subjectLessons.filter { it.to > time }
            val isLastDay = schoolDays.none { it.date > today && subject in it.subjects }
            val restDays = pastDays.find { subject in it!!.subjects }?.date?.daysUntil(today)
            add(
                Res.array.greeting_subject_done,
                15,
                "finished" to subject.takeIf { left.isEmpty() && isLastDay },
                "total" to counts.getValue(subject).from(2),
                "finalToday" to subject.takeIf { isLastDay && left.isNotEmpty() && left.first().from > time && left.last().nr - left.first().nr < left.size },
                "still" to day.subjects.find { other -> (other == subject || isLastDay) && schoolDays.any { it.date > today && other in it.subjects } },
                "rested" to subject.takeIf { restDays != null && restDays >= 4 && left == subjectLessons && left.first().from > time },
                "restDays" to restDays?.toString(),
                "restedStart" to subjectLessons.first().from.text(),
                id = subject,
            )
        }
    }
