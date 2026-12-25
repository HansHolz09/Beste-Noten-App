package com.hansholz.bestenotenapp.screens.home.greetings

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.greeting_after_school
import bestenotenapp.composeapp.generated.resources.greeting_almost_weekend
import bestenotenapp.composeapp.generated.resources.greeting_before_school
import bestenotenapp.composeapp.generated.resources.greeting_day_overview
import bestenotenapp.composeapp.generated.resources.greeting_during_school
import bestenotenapp.composeapp.generated.resources.greeting_end_earlier
import bestenotenapp.composeapp.generated.resources.greeting_evening
import bestenotenapp.composeapp.generated.resources.greeting_free_today
import bestenotenapp.composeapp.generated.resources.greeting_free_tomorrow
import bestenotenapp.composeapp.generated.resources.greeting_friday
import bestenotenapp.composeapp.generated.resources.greeting_gap
import bestenotenapp.composeapp.generated.resources.greeting_holidays
import bestenotenapp.composeapp.generated.resources.greeting_last_subject
import bestenotenapp.composeapp.generated.resources.greeting_monday
import bestenotenapp.composeapp.generated.resources.greeting_next_lesson
import bestenotenapp.composeapp.generated.resources.greeting_next_week_free
import bestenotenapp.composeapp.generated.resources.greeting_plan_changed
import bestenotenapp.composeapp.generated.resources.greeting_plan_jokes
import bestenotenapp.composeapp.generated.resources.greeting_saturday
import bestenotenapp.composeapp.generated.resources.greeting_start_later
import bestenotenapp.composeapp.generated.resources.greeting_sunday
import bestenotenapp.composeapp.generated.resources.greeting_sunday_evening
import bestenotenapp.composeapp.generated.resources.greeting_thursday
import bestenotenapp.composeapp.generated.resources.greeting_tomorrow
import bestenotenapp.composeapp.generated.resources.greeting_tomorrow_later
import bestenotenapp.composeapp.generated.resources.greeting_tuesday
import bestenotenapp.composeapp.generated.resources.greeting_wednesday
import bestenotenapp.composeapp.generated.resources.greeting_weekend
import com.hansholz.bestenotenapp.utils.SimpleTime
import com.hansholz.bestenotenapp.utils.isSchoolDay
import com.hansholz.bestenotenapp.utils.isWeekend
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.atTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus

fun GreetingContext.dayGreetings(): List<Greeting> =
    buildList {
        val weekday = today.dayOfWeek
        val isWeekend = today.isWeekend()
        val nextMonday = monday.plus(7, DateTimeUnit.DAY)
        val yesterday = week.getOrNull(weekday.isoDayNumber - 2)
        val restOfWeek = week.drop(weekday.isoDayNumber - 1)
        val currentHolidays = holidays.find { today in it.from..it.to }
        val isHolidays =
            currentHolidays != null ||
                if (isWeekend) nextWeek.all { it?.isFree == true } else restOfWeek.all { it?.isFree == true } && (restOfWeek.size > 2 || week.all { it?.isFree == true })
        val isFreeDay = !isHolidays && day?.isFree == true

        val start = day?.start
        val end = day?.end
        val isSchoolDay = start != null && end != null
        val isBeforeSchool = isSchoolDay && time < start
        val isDuringSchool = isSchoolDay && time >= start && time < end
        val isAfterSchool = isSchoolDay && time >= end
        val currentLesson = day?.lessons?.find { time >= it.from && time < it.to }
        val upcoming = day?.lessons.orEmpty().filter { it.from > time }
        val unfinished = day?.lessons.orEmpty().filter { it.to > time }
        val isBreak = isDuringSchool && currentLesson == null
        val previousLesson = day?.lessons?.lastOrNull { it.to <= time }
        val breakMinutes =
            previousLesson
                ?.to
                ?.minutesUntil(upcoming.firstOrNull()?.from ?: previousLesson.to)
                ?.toInt()
                ?.takeIf { isBreak }
        val isEvening = now.hour >= 18

        addSafely { helloGreetings(isHolidays, isFreeDay, isSchoolDay && !isBeforeSchool, isBreak) }
        addSafely { calendarGreetings(isSchoolDay, isHolidays) }

        if (isSchoolDay && time.hour >= 5) {
            val lessons = day.lessons.size
            val firstLesson = day.lessons.first()
            val lastLesson = day.lessons.last()
            val canceledAtStart = day.canceled.filter { it.nr < firstLesson.nr }
            val canceledAtEnd = day.canceled.filter { it.nr > lastLesson.nr }
            val minutesLeft = time.minutesUntil(end).toInt()

            if (!isAfterSchool && week.all { it?.start != null }) {
                add(
                    when (weekday) {
                        DayOfWeek.MONDAY -> Res.array.greeting_monday
                        DayOfWeek.TUESDAY -> Res.array.greeting_tuesday
                        DayOfWeek.WEDNESDAY -> Res.array.greeting_wednesday
                        DayOfWeek.THURSDAY -> Res.array.greeting_thursday
                        else -> Res.array.greeting_friday
                    },
                    12,
                    "beforeSchool" to flag(isBeforeSchool),
                    "morning" to flag(now.hour < 12),
                    "afterWeekend" to flag(freeDates != null && isSchoolDay(today.minus(3, DateTimeUnit.DAY), freeDates, listOfNotNull(year))),
                )
            }

            if (isBeforeSchool) {
                add(
                    Res.array.greeting_before_school,
                    12,
                    "start" to start.text(),
                    "end" to end.text(),
                    "firstSubject" to firstLesson.subject,
                    "firstRoom" to firstLesson.room,
                    "lessons" to lessons.from(2),
                    "fewerLessons" to lessons.from(2).takeIf { yesterday != null && lessons < yesterday.lessons.size },
                    "moreLessons" to lessons.toString().takeIf { yesterday != null && yesterday.lessons.size in 2..<lessons },
                    "yesterdayLessons" to yesterday?.lessons?.size?.from(2),
                    "minutesLeft" to
                        time
                            .minutesUntil(start)
                            .toInt()
                            .takeIf { it in 2..60 }
                            ?.toString(),
                    "sevenStart" to flag(start.hour == 7),
                    "lateStart" to flag(start >= SimpleTime(8, 40)),
                    "dark" to flag((today.month.number == 12 || (today.month.number == 1 && today.day <= 20)) && start <= SimpleTime(7, 40)),
                    "monday" to flag(weekday == DayOfWeek.MONDAY),
                    "friday" to flag(weekday == DayOfWeek.FRIDAY),
                )

                if (canceledAtStart.isNotEmpty()) {
                    val plannedStart = canceledAtStart.first().from
                    add(
                        Res.array.greeting_start_later,
                        120,
                        "start" to start.text(),
                        "plannedStart" to plannedStart.text(),
                        "subject" to canceledAtStart.first().subject,
                        "nextSubject" to firstLesson.subject,
                        "nextRoom" to firstLesson.room,
                        "lesson" to firstLesson.nr.from(2),
                        "minutes" to plannedStart.minutesUntil(start).toInt().from(2),
                        "canceled" to canceledAtStart.size.from(2),
                        "early" to flag(time < plannedStart),
                    )
                }

                history.announcedStart?.split("|")?.takeIf { it.first() == today.toString() }?.last()?.let(SimpleTime::parse)?.takeIf { it != start }?.let {
                    add(
                        Res.array.greeting_plan_changed,
                        300,
                        "start" to start.text(),
                        "announced" to it.text(),
                        "earlier" to start.text().takeIf { _ -> start < it },
                        "later" to start.text().takeIf { _ -> start > it },
                    )
                }

                if (!day.hasCancellations) {
                    val mainRoom =
                        day.lessons
                            .groupBy { it.room }
                            .maxBy { it.value.size }
                            .takeIf { it.key != null && it.value.size >= 3 && it.value.size * 4 >= lessons * 3 && it.value.size < lessons }
                    val elsewhere = day.lessons.filter { it.room != mainRoom?.key }
                    add(
                        Res.array.greeting_day_overview,
                        14,
                        "lessons" to lessons.from(2),
                        "subjects" to day.subjects.size.from(2),
                        "start" to start.text(),
                        "end" to end.text(),
                        "firstSubject" to firstLesson.subject,
                        "firstRoom" to firstLesson.room,
                        "lastSubject" to lastLesson.subject.takeIf { it != firstLesson.subject },
                        "list" to list(day.subjects).takeIf { day.subjects.size in 2..4 },
                        "onlyDouble" to day.doubles.singleOrNull(),
                        "sportLesson" to
                            day.lessons
                                .find { subjectKey(it.subject) == "sport" }
                                ?.nr
                                ?.toString(),
                        "mainRoom" to mainRoom?.key,
                        "otherSubject" to
                            elsewhere
                                .singleOrNull()
                                ?.takeIf { lesson ->
                                    mainRoom != null && lesson.room != null && day.lessons.count { it.subject == lesson.subject } == 1
                                }?.subject,
                        "otherRoom" to elsewhere.singleOrNull()?.room,
                        "yesterdayLessons" to
                            yesterday
                                ?.lessons
                                ?.size
                                ?.takeIf { it != lessons }
                                ?.from(2),
                        "half" to
                            day.lessons
                                .getOrNull(lessons / 2 - 1)
                                ?.to
                                ?.text()
                                .takeIf { lessons >= 4 && lessons % 2 == 0 },
                        "long" to lessons.from(7),
                    )
                }
            }

            if (isDuringSchool) {
                add(
                    Res.array.greeting_during_school,
                    12,
                    "break" to flag(breakMinutes in 5..45),
                    "breakMinutes" to breakMinutes?.takeIf { it in 5..45 }?.toString(),
                    "bigBreak" to flag(breakMinutes in 15..45),
                    "shortBreak" to flag(breakMinutes in 5..10),
                    "lastLesson" to flag(currentLesson == lastLesson),
                    "fridayLastLesson" to flag(currentLesson == lastLesson && weekday == DayOfWeek.FRIDAY),
                    "lastSubject" to
                        upcoming
                            .map { it.subject }
                            .distinct()
                            .singleOrNull()
                            .takeIf { isBreak },
                    "lessonsLeft" to upcoming.size.from(2),
                    "soonEnd" to end.text().takeIf { minutesLeft <= 30 },
                    "ninetyMinutes" to flag(minutesLeft in 85..95 && breakMinutes == null && unfinished.size == 2),
                    "halfMonday" to flag(weekday == DayOfWeek.MONDAY && unfinished.size * 2 <= lessons),
                    "halfDay" to flag(unfinished.size * 2 <= lessons),
                    "currentSubject" to currentLesson?.subject,
                )
            }

            if (!isAfterSchool) {
                add(
                    Res.array.greeting_plan_jokes,
                    12,
                    "lessons" to lessons.from(2),
                    "manyLessons" to lessons.from(8),
                    "fewLessons" to lessons.takeIf { it in 2..4 }?.toString(),
                    "fridayLessons" to lessons.from(7).takeIf { weekday == DayOfWeek.FRIDAY },
                    "start" to start.text(),
                    "end" to end.text(),
                    "rooms" to day.rooms.size.from(3),
                    "onlyRoom" to day.rooms.singleOrNull().takeIf { lessons >= 3 && day.lessons.all { it.room != null } },
                    "fewSubjects" to
                        day.subjects.size
                            .takeIf { it in 2..3 && lessons >= 5 }
                            ?.toString(),
                    "double" to day.doubles.firstOrNull { double -> upcoming.count { it.subject == double } > 1 },
                    "split" to
                        day.subjects.firstOrNull { subject ->
                            val numbers = day.lessons.filter { it.subject == subject }.map { it.nr }
                            numbers.size == 2 && numbers.last() - numbers.first() > 1
                        },
                    "gapEnd" to
                        upcoming
                            .firstOrNull()
                            ?.from
                            ?.text()
                            .takeIf { breakMinutes != null && breakMinutes > 45 },
                    "canceledStart" to
                        canceledAtStart
                            .firstOrNull()
                            ?.from
                            ?.text()
                            .takeIf { isBeforeSchool },
                    "lastCanceled" to flag(canceledAtEnd.isNotEmpty()),
                    "afterLunch" to
                        day.lessons
                            .zipWithNext()
                            .find { [before, after] ->
                                before.to.minutesUntil(after.from) >= 30 && before.to >= SimpleTime(11, 0) && subjectKey(after.subject) == "sport" && after.from > time
                            }?.second
                            ?.subject,
                    "fridayMath" to lastLesson.subject.takeIf { weekday == DayOfWeek.FRIDAY && subjectKey(it) == "math" },
                    "noScience" to
                        flag(
                            listOf("math", "physics", "chemistry").let { science ->
                                day.subjects.none { subjectKey(it) in science } &&
                                    science.all { key -> week.filterNotNull().any { other -> other.subjects.any { subjectKey(it) == key } } }
                            },
                        ),
                )

                if (canceledAtEnd.isNotEmpty()) {
                    val plannedEnd = canceledAtEnd.last().to
                    add(
                        Res.array.greeting_end_earlier,
                        60,
                        "end" to end.text(),
                        "plannedEnd" to plannedEnd.text(),
                        "subject" to canceledAtEnd.last().subject.takeIf { it != lastLesson.subject },
                        "lastSubject" to lastLesson.subject,
                        "lesson" to lastLesson.nr.toString(),
                        "minutes" to end.minutesUntil(plannedEnd).toInt().from(2),
                        "planned" to (lessons + day.canceled.size).from(2),
                        "left" to lessons.from(2),
                    )
                }

                day.lessons.zipWithNext().forEach { [before, next] ->
                    val allCanceled = day.canceled.filter { it.nr > before.nr && it.nr < next.nr }
                    val canceled = allCanceled.firstOrNull() ?: return@forEach
                    if (time >= next.from) return@forEach
                    add(
                        Res.array.greeting_gap,
                        50,
                        "subject" to canceled.subject,
                        "from" to canceled.from.text(),
                        "to" to allCanceled.last().to.text(),
                        "nextSubject" to next.subject,
                        "next" to next.from.text(),
                        "lesson" to canceled.nr.toString(),
                        "minutes" to before.to.minutesUntil(next.from).toString(),
                        "before" to before.to.text(),
                        id = canceled.nr.toString(),
                    )
                }

                val restSubject = unfinished.map { it.subject }.distinct().singleOrNull()
                if (restSubject != null && unfinished.size < lessons) {
                    if (weekday == DayOfWeek.FRIDAY) {
                        val weekLessons = week.sumOf { it?.lessons?.size ?: 0 }.takeIf { week.all { it != null } }
                        add(
                            Res.array.greeting_almost_weekend,
                            30,
                            "subject" to restSubject,
                            "end" to end.text(),
                            "minutes" to minutesLeft.from(2).takeIf { currentLesson != null },
                            "done" to weekLessons?.let { it - unfinished.size }?.from(2),
                            "weekLessons" to weekLessons?.toString(),
                        )
                    } else {
                        add(
                            Res.array.greeting_last_subject,
                            20,
                            "subject" to restSubject,
                            "end" to end.text(),
                            "room" to unfinished.map { it.room }.distinct().singleOrNull(),
                            "minutes" to minutesLeft.from(2).takeIf { currentLesson != null },
                            "done" to (lessons - unfinished.size).from(2),
                            "lessons" to lessons.toString(),
                        )
                    }
                }

                val next = upcoming.firstOrNull()
                val minutesToNext = next?.let { time.minutesUntil(it.from).toInt() }
                if (next != null && currentLesson == null && minutesToNext!! <= 15) {
                    add(
                        Res.array.greeting_next_lesson,
                        40,
                        "subject" to next.subject,
                        "room" to next.room,
                        "minutes" to minutesToNext.from(2),
                        "start" to next.from.text(),
                        "end" to next.to.text(),
                        "fromRoom" to previousLesson?.room.takeIf { next.room != null && it != next.room },
                        "sameRoom" to flag(previousLesson?.room != null && previousLesson.room == next.room),
                        "double" to flag(upcoming.getOrNull(1)?.let { it.subject == next.subject && it.nr == next.nr + 1 } == true),
                        "previousSubject" to previousLesson?.subject.takeIf { it != next.subject },
                    )
                }

                addSafely { testGreetings(day, unfinished) }
            }

            if (isAfterSchool && !isEvening) {
                day.subjects.forEach { subject ->
                    add(
                        Res.array.greeting_after_school,
                        25,
                        "end" to end.text(),
                        "lessons" to lessons.from(2),
                        "subjects" to day.subjects.size.from(2),
                        "lastSubject" to lastLesson.subject,
                        "anySubject" to subject,
                        "shortDay" to flag(lessons <= 4),
                        "longDay" to flag(end.hour >= 15),
                        "lunch" to flag(now.hour < 15),
                        "wednesday" to flag(weekday == DayOfWeek.WEDNESDAY),
                        "friday" to flag(weekday == DayOfWeek.FRIDAY),
                        "breaks" to flag(day.lessons.zipWithNext().count { [before, after] -> before.to.minutesUntil(after.from) >= 10 } > 1),
                        "tomorrowSubject" to subject.takeIf { tomorrow != null && it in tomorrow.subjects },
                        "tomorrowStart" to tomorrow?.start?.text(),
                        id = subject,
                    )
                }
            }

            addSafely { subjectGreetings(day, unfinished) }
            week.filterNotNull().takeIf { it.size == 5 }?.let { addSafely { weekGreetings(day, it) } }
        }

        if (tomorrow?.start != null && (isAfterSchool || !isSchoolDay || isEvening)) {
            val tomorrowStart = tomorrow.start
            val tomorrowFirst = tomorrow.lessons.first()
            val canceledAtStart = tomorrow.canceled.filter { it.nr < tomorrowFirst.nr }
            if (now.hour >= 15 && canceledAtStart.isNotEmpty()) {
                add(
                    Res.array.greeting_tomorrow_later,
                    100,
                    "start" to tomorrowStart.text(),
                    "plannedStart" to canceledAtStart.first().from.text(),
                    "subject" to canceledAtStart.first().subject,
                    "nextSubject" to tomorrowFirst.subject,
                    "lesson" to tomorrowFirst.nr.from(2),
                    "minutes" to
                        canceledAtStart
                            .first()
                            .from
                            .minutesUntil(tomorrowStart)
                            .toInt()
                            .from(2),
                    "evening" to flag(isEvening),
                )
            }
            if (now.hour >= 15 && isSchoolDay && !tomorrow.hasCancellations) {
                val lateTomorrowSubject =
                    day.subjects.firstNotNullOfOrNull { subject ->
                        week
                            .drop(weekday.isoDayNumber + 1)
                            .takeWhile { it != null }
                            .firstOrNull { subject in it!!.subjects }
                            ?.let { subject to weekday(it.date) }
                            ?.takeIf { subject !in tomorrow.subjects }
                    }
                add(
                    Res.array.greeting_tomorrow,
                    25,
                    "lessons" to tomorrow.lessons.size.from(2),
                    "start" to tomorrowStart.text(),
                    "end" to tomorrow.end!!.text(),
                    "firstSubject" to tomorrowFirst.subject,
                    "firstRoom" to tomorrowFirst.room,
                    "list" to list(tomorrow.subjects).takeIf { tomorrow.subjects.size in 2..4 },
                    "fewer" to (day.lessons.size - tomorrow.lessons.size).from(2),
                    "earlyEnd" to tomorrow.end.text().takeIf { tomorrow.end < SimpleTime(12, 30) },
                    "sport" to tomorrow.subjects.find { subjectKey(it) == "sport" },
                    "tomorrowWeekday" to weekday(tomorrow.date),
                    "fewLessons" to
                        tomorrow.lessons.size
                            .takeIf { it in 2..5 }
                            ?.toString(),
                    "todayOnly" to lateTomorrowSubject?.first,
                    "todayOnlyDay" to lateTomorrowSubject?.second,
                    "evening" to flag(isEvening),
                )
            }
            if (now.hour >= 14) addSafely { entryGreetings(tomorrow, isAfterSchool || now.hour >= 15) }
        }

        if (isEvening && !isHolidays && weekday != DayOfWeek.FRIDAY && weekday != DayOfWeek.SATURDAY && tomorrow != null && (day != null || isWeekend)) {
            add(
                Res.array.greeting_evening,
                20,
                "tomorrowFree" to flag(tomorrow.isFree && !isWeekend),
                "tomorrowStart" to tomorrow.start?.text(),
                "tomorrowSubject" to tomorrow.lessons.firstOrNull()?.subject,
                "tomorrowLessons" to tomorrow.lessons.size.from(2),
                "tomorrowDouble" to tomorrow.doubles.firstOrNull(),
                "todayFirst" to day?.lessons?.firstOrNull()?.subject,
                "monday" to flag(weekday == DayOfWeek.MONDAY && isSchoolDay),
                "twoDaysLeft" to flag(weekday == DayOfWeek.WEDNESDAY && week[3]?.start != null && week[4]?.start != null),
                "lateStart" to tomorrow.start?.takeIf { it >= SimpleTime(8, 40) }?.text(),
                "fridayLessons" to
                    tomorrow.lessons.size
                        .from(2)
                        .takeIf { weekday == DayOfWeek.THURSDAY },
            )
        }

        val mondaySchool = nextWeek.first()?.takeIf { it.start != null }
        if (isWeekend && !isHolidays && mondaySchool != null) {
            val hoursLeft = hoursUntil(nextMonday.atTime(0, 0))
            if (weekday == DayOfWeek.SATURDAY) {
                add(
                    Res.array.greeting_saturday,
                    15,
                    "morning" to flag(now.hour in 5..11),
                    "evening" to flag(isEvening),
                    "lessonTime" to flag(time >= mondaySchool.lessons.first().to && time < mondaySchool.end!!),
                )
            } else {
                add(
                    Res.array.greeting_sunday,
                    15,
                    "morning" to flag(now.hour in 5..11),
                    "brunch" to flag(now.hour in 9..13),
                    "evening" to flag(isEvening),
                    "hoursLeft" to hoursLeft.from(5),
                )
                if (now.hour >= 15) {
                    add(
                        Res.array.greeting_sunday_evening,
                        20,
                        "start" to mondaySchool.start!!.text(),
                        "firstSubject" to mondaySchool.lessons.first().subject,
                        "lessons" to mondaySchool.lessons.size.from(2),
                        "lateLesson" to
                            mondaySchool.lessons
                                .first()
                                .nr
                                .from(2),
                        "weekLessons" to nextWeek.takeIf { days -> days.all { it != null } }?.sumOf { it!!.lessons.size }?.from(2),
                        "earlyEnd" to mondaySchool.end?.takeIf { it < SimpleTime(12, 30) }?.text(),
                    )
                }
            }
            add(
                Res.array.greeting_weekend,
                20,
                "saturday" to flag(weekday == DayOfWeek.SATURDAY),
                "sunday" to flag(weekday == DayOfWeek.SUNDAY),
                "fridaySubject" to yesterday?.lessons?.find { time >= it.from && time < it.to }?.subject,
                "early" to flag(now.hour in 5..7),
                "breakfast" to flag(time >= SimpleTime(10, 0) && time < SimpleTime(12, 30)),
                "afternoon" to flag(now.hour in 14..17),
                "evening" to flag(isEvening),
                "mondaySubject" to mondaySchool.lessons.first().subject,
                "hoursLeft" to hoursLeft.from(2),
            )
        }

        addSafely { holidayGreetings(week.mapNotNull { it?.lessons?.size?.takeIf { size -> size > 0 } }.takeIf { it.isNotEmpty() }?.average()) }

        if (isWeekend && nextWeek.all { it?.isFree == true } && (currentHolidays == null || currentHolidays.from >= monday.plus(4, DateTimeUnit.DAY))) {
            add(Res.array.greeting_next_week_free, 30, "saturday" to flag(weekday == DayOfWeek.SATURDAY))
        }

        if (isFreeDay && week.any { it?.start != null }) {
            add(
                Res.array.greeting_free_today,
                60,
                "midweek" to flag(weekday in DayOfWeek.TUESDAY..DayOfWeek.THURSDAY),
                "morning" to flag(now.hour in 5..11),
                "tomorrowStart" to tomorrow?.start?.text(),
                "tomorrowSubject" to tomorrow?.lessons?.firstOrNull()?.subject,
                "yesterdayLessons" to yesterday?.lessons?.size?.from(2),
                "fourDays" to flag(week.count { it?.start != null } == 4),
                "longWeekend" to
                    flag(
                        weekday == DayOfWeek.FRIDAY && yesterday?.start != null &&
                            (nextWeek.first()?.let { it.start != null } ?: (freeDates != null && isSchoolDay(monday.plus(7, DateTimeUnit.DAY), freeDates, listOfNotNull(year)))),
                    ),
                "monday" to flag(weekday == DayOfWeek.MONDAY),
            )
        }

        if (isSchoolDay && tomorrow?.isFree == true && holidays.none { tomorrow.date in it.from..it.to } &&
            !week.drop(weekday.isoDayNumber).let { rest -> rest.size > 2 && rest.all { it?.isFree == true } }
        ) {
            val back =
                (week + nextWeek)
                    .drop(weekday.isoDayNumber)
                    .takeWhile { it != null }
                    .find { it!!.start != null }
                    ?.takeIf { today.daysUntil(it.date) < 7 }
            add(
                Res.array.greeting_free_tomorrow,
                60,
                "todayLessons" to day.lessons.size.from(2),
                "backDay" to back?.let { weekday(it.date) },
                "backSubject" to
                    back
                        ?.lessons
                        ?.first()
                        ?.subject
                        .takeIf { back?.date == today.plus(2, DateTimeUnit.DAY) },
                "lastSubject" to
                    day.lessons
                        .last()
                        .subject
                        .takeIf { !isAfterSchool },
                "hours" to back?.takeIf { isAfterSchool }?.let { hoursUntil(it.date.atTime(it.start!!.hour, it.start.minute)) }?.from(2),
                "evening" to flag(isEvening),
                "thursday" to flag(weekday == DayOfWeek.THURSDAY),
            )
        }

        if (isHolidays) {
            val knownHolidays = currentHolidays?.takeIf { it.from > yearStart!! && it.to < yearEnd!! }
            val holidayDay = knownHolidays?.let { it.from.daysUntil(today) + 1 }
            val holidayLength = knownHolidays?.let { it.from.daysUntil(it.to) + 1 }
            val daysLeft = knownHolidays?.let { today.daysUntil(it.to) }
            val name = currentHolidays?.let { holidayNames[it.name] }
            add(
                Res.array.greeting_holidays,
                60,
                "monday" to flag(weekday == DayOfWeek.MONDAY),
                "sunday" to flag(weekday == DayOfWeek.SUNDAY && nextWeek.first()?.isFree == true),
                "schoolMorning" to flag(!isWeekend && now.hour in 8..12),
                "workWeek" to flag(!isWeekend && week.all { it?.isFree == true }),
                "holidays" to name,
                "holidayDay" to holidayDay?.toString(),
                "holidayLength" to holidayLength?.toString(),
                "daysLeft" to daysLeft?.from(2),
                "daysToSchool" to daysLeft?.plus(1)?.from(2),
                "weeksLeft" to daysLeft?.div(7)?.from(2),
                "backDate" to knownHolidays?.let { date(it.to.plus(1, DateTimeUnit.DAY)) },
                "firstDay" to name.takeIf { holidayDay == 1 },
                "lastDay" to name.takeIf { holidayDay != null && holidayDay == holidayLength },
                "halfway" to name.takeIf { holidayDay != null && holidayDay == (holidayLength!! + 1) / 2 },
                "mostLeft" to name.takeIf { holidayDay != null && holidayDay * 2 < holidayLength!! },
                "nextWeekFree" to flag(currentHolidays != null && nextMonday.plus(4, DateTimeUnit.DAY) <= currentHolidays.to),
            )
        }
    }
