package com.hansholz.bestenotenapp.screens.home.greetings

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.greeting_best_subject
import bestenotenapp.composeapp.generated.resources.greeting_comparison
import bestenotenapp.composeapp.generated.resources.greeting_dry_grades
import bestenotenapp.composeapp.generated.resources.greeting_grade_effect
import bestenotenapp.composeapp.generated.resources.greeting_new_grade
import bestenotenapp.composeapp.generated.resources.greeting_new_grades
import bestenotenapp.composeapp.generated.resources.greeting_overall_average
import bestenotenapp.composeapp.generated.resources.greeting_overall_trend
import bestenotenapp.composeapp.generated.resources.greeting_subject_average
import bestenotenapp.composeapp.generated.resources.greeting_subject_better
import bestenotenapp.composeapp.generated.resources.greeting_subject_stable
import bestenotenapp.composeapp.generated.resources.greeting_subject_worse
import bestenotenapp.composeapp.generated.resources.greeting_subjects_better
import com.hansholz.bestenotenapp.screens.grades.overallAverage
import com.hansholz.bestenotenapp.screens.grades.subjectAverage
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.roundToDecimals
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth
import kotlin.math.abs
import kotlin.math.roundToInt

fun GreetingContext.average(
    grades: List<GreetingGrade>,
    until: LocalDate = today,
): Float? {
    val collections = grades.filter { it.date <= until }.map { it.collection }
    return subjectAverage(viewModel, collections, gradeWeightings).takeUnless { it.hasError }?.average
}

fun GreetingContext.overallAverage(
    grades: List<GreetingGrade>,
    until: LocalDate = today,
) = overallAverage(viewModel, grades.filter { it.date <= until }.map { it.collection }, gradeWeightings, roundHalfYears, halfYearsByYear)
    ?.average
    ?.roundToDecimals(2)

fun List<Float>.averageOrNull() = if (isEmpty()) null else average().toFloat().roundToDecimals(1)

fun GreetingContext.lead(
    first: Float,
    second: Float,
    decimals: Int = 1,
) = (if (isSekTwo) first - second else second - first).roundToDecimals(decimals)

fun GreetingContext.gradeGreetings(timetableSubjects: List<String>): List<Greeting> =
    buildList {
        if (stage == null || yearStart == null || yearGrades.isEmpty()) return@buildList
        val subjects = (if (isSekTwo) yearGrades.filter { it.half == currentHalf } else yearGrades).groupBy { it.subject }
        val yearSubjects = yearGrades.groupBy { it.subject }

        fun averagesAt(date: LocalDate) = subjects.mapNotNull { [subject, grades] -> average(grades, date)?.let { subject to it.roundToDecimals(1) } }.toMap()

        fun overallAt(date: LocalDate) = overallAverage(subjects.values.flatten(), date)

        fun averages(grades: List<GreetingGrade>) = grades.map { it.date }.distinct().mapNotNull { average(grades, it)?.roundToDecimals(1) }

        val averages = averagesAt(today)
        val averagesBefore = (3..10).associateWith { averagesAt(today.minus(it * 7, DateTimeUnit.DAY)) }
        val overall = overallAt(today).takeIf { averages.size >= 4 && subjects.values.sumOf { it.size } >= 8 }
        val monthEnds = listOf(2, 1).map { monthStart.minus(it - 1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY) }
        val lastHolidays = holidays.lastOrNull { it.to < today }?.takeIf { it.to.daysUntil(today) in 14..70 }

        addSafely { newGradeGreetings(subjects, averages, overall) }

        val ranges =
            subjects
                .mapValues { [_, grades] -> averages(grades).drop(1) }
                .filterValues { it.size > 1 }
                .mapValues { [_, values] -> (values.max() - values.min()).roundToDecimals(1) }
        val spreads = subjects.filterValues { it.size > 1 }.mapValues { [_, grades] -> grades.maxOf { it.value } - grades.minOf { it.value } }
        val steadiest =
            ranges
                .minByOrNull { it.value }
                ?.takeIf { [subject, range] ->
                    ranges.size > 2 && subjects.getValue(subject).size >= 5 && ranges.values.count { it == range } == 1 && spreads.values.none { it < spreads.getValue(subject) }
                }?.key

        averages.forEach { [subject, now] ->
            val grades = subjects.getValue(subject)
            val values = grades.map { it.value }
            val [firstHalf, secondHalf] =
                listOf(0, 1).map { half ->
                    yearSubjects
                        .getValue(subject)
                        .filter { it.half == half }
                        .takeIf { it.size >= 3 && halfYears.isNotEmpty() }
                        ?.let { average(it) }
                        ?.roundToDecimals(1)
                }
            val earlier =
                averagesBefore
                    .filter { [weeks, _] ->
                        grades.count { it.date <= today.minus(weeks * 7, DateTimeUnit.DAY) } >= 2
                    }.mapNotNull { [weeks, all] -> all[subject]?.let { weeks to it } }

            if (grades.size >= 4) {
                val better = listOf(6, 8, 4, 10, 5, 7, 9, 3).firstNotNullOfOrNull { weeks -> earlier.find { it.first == weeks }?.takeIf { lead(now, it.second) >= step } }
                val weeks = better?.first
                val comparison = weeks?.let { today.minus(it * 7, DateTimeUnit.DAY) }
                val month =
                    comparison
                        ?.takeIf { it.month != today.month && lead(now, average(grades, it.yearMonth.lastDay) ?: now) >= step }
                        ?.let { month(it) }
                val before = weeks?.let { averagesBefore.getValue(it) }.orEmpty()
                val months = monthEnds.map { average(grades, it)?.roundToDecimals(1) }
                val beforeHolidays = lastHolidays?.let { average(grades, it.from) }?.roundToDecimals(1)?.takeIf { lead(now, it) >= step }
                val previousAverages = averages(yearSubjects.getValue(subject).filter { it !in grades }) + averages(grades).dropLastWhile { it == now }
                val firstGrade = yearSubjects.getValue(subject).first().value
                add(
                    Res.array.greeting_subject_better,
                    6,
                    "subject" to subject,
                    "before" to better?.second?.let { decimal(it) },
                    "now" to decimal(now),
                    "weeks" to weeks?.toString(),
                    "difference" to better?.let { decimal(lead(now, it.second)) },
                    "month" to month,
                    "quickWeeks" to weeks?.takeIf { it <= 4 }?.toString(),
                    "passed" to
                        before.count { [other, average] -> other in averages && lead(average, before.getValue(subject)) > 0f && lead(now, averages.getValue(other)) > 0f }.from(2),
                    "firstGrade" to grade(firstGrade).takeIf { lead(values.last(), firstGrade) >= 1f },
                    "lastGrade" to grade(values.last()),
                    "lastThree" to
                        flag(
                            values.size >= 6 && lead(
                                values.takeLast(3).average().toFloat(),
                                values
                                    .dropLast(3)
                                    .takeLast(3)
                                    .average()
                                    .toFloat(),
                            ) > 0f,
                        ),
                    "best" to decimal(now).takeIf { lead(now, good) >= 0f && previousAverages.size > 2 && previousAverages.all { lead(now, it) > 0f } },
                    "weakestIn" to
                        month.takeIf {
                            before.size > 3 && before.all { [other, average] -> other == subject || lead(average, before.getValue(subject)) > 0f } &&
                                averages.any { [other, average] -> other in before && lead(now, average) > 0f }
                        },
                    "monthOne" to months[0]?.takeIf { months[1] != null && lead(months[1]!!, it) > 0f && lead(now, months[1]!!) > 0f }?.let { decimal(it) },
                    "monthTwo" to months[1]?.let { decimal(it) },
                    "firstHalf" to firstHalf?.takeIf { secondHalf != null && lead(secondHalf, it) >= step }?.let { decimal(it) },
                    "secondHalf" to secondHalf?.let { decimal(it) },
                    "holidays" to lastHolidays?.let { holidayNames[it.name] },
                    "beforeHolidays" to beforeHolidays?.let { decimal(it) },
                    id = subject,
                )

                if (lead(now, good) >= 0f && newGrades.none { it.subject == subject }) {
                    val stable =
                        earlier.sortedByDescending { it.first }.find { [weeks, before] ->
                            val newer = grades.filter { it.date > today.minus(weeks * 7, DateTimeUnit.DAY) }
                            weeks >= 4 && newer.isNotEmpty() && (newer.mapNotNull { average(grades, it.date)?.roundToDecimals(1) } + before).all { abs(lead(it, now)) <= 0.1f }
                        }
                    val since = stable?.let { today.minus(it.first * 7, DateTimeUnit.DAY) }
                    add(
                        Res.array.greeting_subject_stable,
                        4,
                        "subject" to subject,
                        "average" to decimal(now).takeIf { stable != null },
                        "weeks" to stable?.first?.toString(),
                        "newGrades" to since?.let { grades.count { grade -> grade.date > it } }?.from(2),
                        "repeated" to grade(values.last()).takeIf { values.takeLast(3).distinct().size == 1 && lead(values.last(), good) >= 0f },
                        "halves" to secondHalf?.takeIf { it == firstHalf }?.let { decimal(it) },
                        "steadiest" to subject.takeIf { it == steadiest },
                        "month" to since?.takeIf { it.month != today.month }?.let { month(it) },
                        id = subject,
                    )
                }
            }

            val worse = listOf(6, 4, 8, 5, 7, 9, 10).firstNotNullOfOrNull { weeks -> earlier.find { it.first == weeks }?.takeIf { lead(it.second, now) >= step } }
            if (grades.size >= 5 && worse != null) {
                add(
                    Res.array.greeting_subject_worse,
                    1,
                    "subject" to subject,
                    "before" to decimal(worse.second),
                    "now" to decimal(now),
                    "weeks" to worse.first.toString(),
                    "only" to flag(averagesBefore.getValue(worse.first).all { [other, average] -> other == subject || lead(averages[other] ?: average, average) >= 0f }),
                    "halfYear" to flag(firstHalf != null && secondHalf != null && lead(firstHalf, secondHalf) >= step),
                    id = subject,
                )
            }

            if (grades.size >= 3 && lead(now, if (isSekTwo) 5f else 4f) >= 0f) {
                add(
                    Res.array.greeting_subject_average,
                    4,
                    "subject" to subject,
                    "average" to decimal(now),
                    "count" to grades.size.toString(),
                    "dinner" to flag(time.hour in 17..20),
                    "ahead" to overall?.let { lead(average(grades)!!.roundToDecimals(2), it, 2) }?.takeIf { it >= step }?.let { decimal(it, 2) },
                    "onAverage" to overall?.takeIf { average(grades)?.roundToDecimals(2) == it }?.let { decimal(it, 2) },
                    "smooth" to decimal(now).takeIf { average(grades)!!.roundToDecimals(2) % 1f == 0f && lead(now, good) >= 0f },
                    id = subject,
                )
            }
        }

        val monthLeads = averages.mapNotNull { [subject, now] -> averagesBefore.getValue(4)[subject]?.let { subject to lead(now, it) } }
        val riser = monthLeads.maxByOrNull { it.second }?.takeIf { max -> max.second >= step && monthLeads.count { it.second == max.second } == 1 }
        val [betterWeeks, betterSubjects] =
            averagesBefore.entries
                .reversed()
                .map { [weeks, before] -> weeks to before.filter { [subject, average] -> subject in averages && lead(averages.getValue(subject), average) >= step }.keys.toList() }
                .find { it.second.size == 2 }
                ?: (null to emptyList())
        add(
            Res.array.greeting_subjects_better,
            4,
            "count" to monthLeads.count { it.second > 0f }.from(2),
            "first" to betterSubjects.getOrNull(0),
            "second" to betterSubjects.getOrNull(1),
            "weeks" to betterWeeks?.toString(),
            "riser" to riser?.first,
            "riserDifference" to riser?.let { decimal(it.second) },
        )

        if (overall != null) {
            addSafely { overallGreetings(subjects, averages, overall, ::overallAt) }

            add(
                Res.array.greeting_overall_average,
                5,
                "overall" to decimal(overall, 2),
                "subjects" to averages.size.toString(),
                "grades" to subjects.values.sumOf { it.size }.toString(),
                "holidays" to flag(holidays.any { today in it.from..it.to }),
                "goodSubjects" to
                    subjects.values
                        .mapNotNull { average(it) }
                        .count { lead(it, if (isSekTwo) 9f else 2.5f, 2) > 0f }
                        .from(2),
                "limit" to if (isSekTwo) "9" else decimal(2.5f),
                "leadingOne" to decimal(overall, 2).takeIf { !isSekTwo && overall < 2f },
            )
        }

        addSafely { rankingGreetings(subjects, averages, averagesBefore, ::averagesAt) }
        addSafely { gradeListGreetings(yearSubjects, overall, timetableSubjects) }

        val deadlines = halfYears.filter { it.editableTo != it.to }.mapNotNull { parseDateOrNull(it.editableTo) }
        val almost =
            subjects.firstNotNullOfOrNull { [subject, grades] ->
                average(grades)?.roundToDecimals(2)?.takeIf { !isSekTwo && grades.size > 2 && it < 3.5f && (it * 100).roundToInt() % 100 in 45..49 }?.let { subject to it }
            }
        val smooth =
            subjects.firstNotNullOfOrNull { [subject, grades] ->
                average(grades)?.roundToDecimals(2)?.takeIf { grades.size > 2 && it % 1f == 0f && lead(it, good) >= 0f }?.let { subject to it }
            }
        val twins =
            averages.entries
                .groupBy { it.value }
                .values
                .find { it.size == 2 && lead(it.first().value, if (isSekTwo) 10f else 2.5f) >= 0f }
        val daysSinceLast = yearGrades.last().date.daysUntil(today)
        add(
            Res.array.greeting_dry_grades,
            8,
            "fifteen" to yearGrades.lastOrNull { isSekTwo && it.value == 15f && it.date.daysUntil(today) <= 14 }?.subject,
            "smooth" to smooth?.second?.let { decimal(it) },
            "smoothSubject" to smooth?.first,
            "almost" to almost?.second?.let { decimal(it, 2) },
            "almostTwo" to almost?.second?.takeIf { it > 2f && it < 3f }?.let { decimal(it, 2) },
            "almostSubject" to almost?.first,
            "leadingOne" to overall?.takeIf { !isSekTwo && it < 2f }?.let { decimal(it, 2) },
            "twinA" to twins?.get(0)?.key,
            "twinB" to twins?.get(1)?.key,
            "twin" to twins?.first()?.value?.let { decimal(it) },
            "mondayOne" to flag(!isSekTwo && today.dayOfWeek == DayOfWeek.MONDAY && yearGrades.any { it.date == today && it.value == 1f }),
            "none" to (week + nextWeek).flatMap { it?.subjects.orEmpty() }.find { it !in yearSubjects }.takeIf { yearStart.daysUntil(today) >= 42 },
            "days" to daysSinceLast.from(10).takeIf { newGrades.isEmpty() },
            "deadlineTomorrow" to flag(deadlines.any { today.daysUntil(it) == 1 }),
            "deadlineYesterday" to flag(deadlines.any { it.daysUntil(today) == 1 }),
        )
    }

private fun GreetingContext.newGradeGreetings(
    subjects: Map<String, List<GreetingGrade>>,
    averages: Map<String, Float>,
    overall: Float?,
): List<Greeting> =
    buildList {
        if (newGrades.isEmpty()) return@buildList
        val isAnnounced = newGrades.all { it.id in history.gradeIds.orEmpty() }
        val newSubjects = newGrades.map { it.subject }.distinct()
        val previous = yearGrades.lastOrNull { it !in newGrades }?.takeIf { it.date <= newGrades.first().date }
        val pause = previous?.date?.daysUntil(newGrades.first().date)
        if (newGrades.size == 1) {
            val grade = newGrades.first()
            val number = yearGrades.count { it.subject == grade.subject }
            add(
                Res.array.greeting_new_grade,
                if (isAnnounced) 40 else URGENT_GREETING_WEIGHT,
                "subject" to grade.subject,
                "number" to number.from(2),
                "before" to previous?.subject?.takeIf { it != grade.subject && pause!! <= 14 },
                "weeks" to pause?.div(7)?.from(2),
                "first" to grade.subject.takeIf { number == 1 },
                "corrected" to grade.subject.takeIf { grade.isExam },
                "title" to
                    grade.collection.name
                        ?.trim()
                        ?.takeIf { it.length in 3..40 },
                "exam" to exam,
            )
        } else {
            add(
                Res.array.greeting_new_grades,
                if (isAnnounced) 40 else URGENT_GREETING_WEIGHT,
                "count" to newGrades.size.toString(),
                "subjects" to newSubjects.size.from(2),
                "list" to list(newSubjects).takeIf { newSubjects.size in 2..3 },
                "first" to newSubjects.first().takeIf { newSubjects.size == 2 },
                "second" to newSubjects.last(),
                "many" to newGrades.size.from(4),
                "afterPause" to newGrades.size.toString().takeIf { pause != null && pause >= 5 && newGrades.first().date.daysUntil(newGrades.last().date) <= 3 },
                "same" to newSubjects.singleOrNull().takeIf { newGrades.size == 2 },
            )
        }

        val overallBefore = overallAverage(subjects.values.flatten().filter { it !in newGrades })
        newSubjects.filter { subject -> newGrades.count { it.subject == subject } == 1 && subjects[subject].orEmpty().any { it in newGrades } }.forEach { subject ->
            val oldGrades = subjects[subject].orEmpty().filter { it !in newGrades }
            val before = average(oldGrades)?.roundToDecimals(1)?.takeIf { oldGrades.size > 1 } ?: return@forEach
            val now = averages[subject] ?: return@forEach
            if (lead(now, before) < 0f) return@forEach
            val isBetter = lead(now, before) > 0f
            val overtaken = averages.entries.find { [other, average] -> other !in newSubjects && lead(average, before) > 0f && lead(now, average) > 0f }
            add(
                Res.array.greeting_grade_effect,
                40,
                "subject" to subject,
                "better" to decimal(now).takeIf { isBetter },
                "before" to decimal(before).takeIf { isBetter },
                "difference" to decimal(lead(now, before)).takeIf { isBetter },
                "overtaken" to overtaken?.key,
                "overtakenAverage" to overtaken?.value?.let { decimal(it) },
                "same" to decimal(now).takeIf { average(subjects.getValue(subject))?.roundToDecimals(2) == average(oldGrades)?.roundToDecimals(2) },
                "number" to subjects.getValue(subject).size.toString(),
                "leadingOne" to decimal(now).takeIf { !isSekTwo && now < 2f && before >= 2f },
                "twoDigits" to decimal(now).takeIf { isSekTwo && now >= 10f && before < 10f },
                "overall" to overall?.takeIf { newGrades.size == 1 && overallBefore != null && lead(it, overallBefore) > 0f }?.let { decimal(it, 2) },
                id = subject,
            )
        }
    }

private fun GreetingContext.overallGreetings(
    subjects: Map<String, List<GreetingGrade>>,
    averages: Map<String, Float>,
    now: Float,
    overallAt: (LocalDate) -> Float?,
): List<Greeting> =
    buildList {
        val grades = subjects.values.flatten().sortedBy { it.date }
        val firstDate = grades.first().date
        if (averages.size < 5 || grades.size < 12 || firstDate.daysUntil(today) < 42) return@buildList
        val [comparisonWeeks, before] =
            (10 downTo 3).firstNotNullOfOrNull { weeks ->
                val date = today.minus(weeks * 7, DateTimeUnit.DAY)
                overallAt(date)?.takeIf { lead(now, it) > 0f && grades.count { grade -> grade.date <= date } >= 6 }?.let { weeks to it }
            } ?: (null to null)
        val comparison = comparisonWeeks?.let { today.minus(it * 7, DateTimeUnit.DAY) }
        val lastMonths =
            generateSequence(0) { it + 1 }
                .map { monthStart.minus(it, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY) }
                .takeWhile { it >= firstDate.plus(14, DateTimeUnit.DAY) }
                .toList()
        val monthValues = lastMonths.map { overallAt(it) }
        val improvingMonths = (listOf<Float?>(now) + monthValues).zipWithNext().takeWhile { [later, earlier] -> later != null && earlier != null && lead(later, earlier) > 0f }.size
        val monthAgo = overallAt(today.minus(1, DateTimeUnit.MONTH))
        val start = overallAt(grades[5].date)
        val states =
            grades
                .map { it.date }
                .distinct()
                .filter { date -> subjects.values.count { it.first().date <= date } >= 4 }
                .mapNotNull(overallAt)
                .dropLastWhile { it == now }
        val leadsSince =
            averages.keys.mapNotNull { subject ->
                val subjectGrades = subjects.getValue(subject)
                comparison?.let { overallAverage(subjectGrades, it) }?.let { before -> subject to lead(overallAverage(subjectGrades)!!, before, 2) }
            }
        val driver =
            leadsSince.maxByOrNull { it.second }?.takeIf { max ->
                max.second > 0f && leadsSince.size == averages.size && leadsSince.count { it.second == max.second } == 1
            }
        val halves =
            List(2) { half ->
                yearGrades
                    .filter { it.half == half }
                    .groupBy { it.subject }
                    .mapNotNull { [subject, grades] -> average(grades)?.let { subject to it.roundToDecimals(1) } }
                    .toMap()
            }
        val leads = halves[1].mapNotNull { [subject, average] -> halves[0][subject]?.let { lead(average, it) } }.takeIf { halfYears.isNotEmpty() && it.size > 3 }
        val firstHalf =
            overallAverage(yearGrades.filter { it.half == 0 })
                ?.takeIf { halfYears.isNotEmpty() && currentHalf == 1 && lead(now, it) > 0f }
        add(
            Res.array.greeting_overall_trend,
            7,
            "month" to comparison?.takeIf { it.month != today.month && lead(now, overallAt(it.yearMonth.lastDay) ?: now) > 0f }?.let { month(it) },
            "before" to before?.let { decimal(it, 2) },
            "now" to decimal(now, 2).takeIf { before != null },
            "difference" to before?.let { decimal(lead(now, it, 2), 2) },
            "weeks" to comparisonWeeks?.toString(),
            "start" to start?.takeIf { lead(now, it) > 0f && !(isSekTwo && currentHalf == 1) }?.let { decimal(it, 2) },
            "steadily" to lastMonths.getOrNull(improvingMonths - 1)?.takeIf { improvingMonths > 1 }?.let { month(it) },
            "best" to decimal(now, 2).takeIf { states.size > 3 && states.all { lead(now, it) > 0f } && !(isSekTwo && currentHalf == 1) },
            "lastMonth" to monthAgo?.takeIf { lead(now, it) > 0f }?.let { decimal(lead(now, it, 2), 2) },
            "threeGone" to decimal(now, 2).takeIf { !isSekTwo && now < 3f && now >= 2f && before != null && before >= 3f },
            "monthA" to lastMonths.getOrNull(2)?.let { month(it) },
            "monthB" to lastMonths.getOrNull(1)?.let { month(it) },
            "monthC" to lastMonths.getOrNull(0)?.let { month(it) },
            "stable" to decimal(now).takeIf { monthValues.size > 2 && monthValues.take(3).all { it?.roundToDecimals(1) == now.roundToDecimals(1) } },
            "betterCount" to leads?.count { it > 0f }?.takeIf { count -> count > leads.count { it < 0f } }?.toString(),
            "equalCount" to leads?.count { it == 0f }?.toString(),
            "worseCount" to leads?.count { it < 0f }?.toString(),
            "driver" to driver?.first,
            "firstHalf" to firstHalf?.let { decimal(it, 2) },
            "current" to decimal(now, 2),
        )
    }

private fun GreetingContext.rankingGreetings(
    subjects: Map<String, List<GreetingGrade>>,
    averages: Map<String, Float>,
    averagesBefore: Map<Int, Map<String, Float>>,
    averagesAt: (LocalDate) -> Map<String, Float>,
): List<Greeting> =
    buildList {
        if (averages.count { subjects.getValue(it.key).size > 2 } < 4) return@buildList

        fun Map<String, Float>.best() = keys.filter { subject -> all { lead(getValue(subject), it.value) >= 0f } }

        val leaders = averages.best()
        val best = leaders.singleOrNull()?.takeIf { subjects.getValue(it).size > 2 }
        val ranking = averages.keys.sortedByDescending { if (isSekTwo) averages.getValue(it) else -averages.getValue(it) }
        val [second, third] =
            listOf(1, 2).map { place ->
                ranking[place].takeIf {
                    best != null && averages.getValue(it) != averages.getValue(ranking[place + 1]) && averages.getValue(it) != averages.getValue(ranking[place - 1])
                }
            }
        val formerBest = averagesAt(today.minus(7, DateTimeUnit.DAY)).best().singleOrNull()
        val leadingSince =
            subjects.values
                .asSequence()
                .flatten()
                .map { it.date }
                .distinct()
                .sortedDescending()
                .takeWhile { date -> best != null && averagesAt(date).takeIf { it.size > 3 }?.best() == leaders }
                .lastOrNull()
        val [written, oral] =
            listOf<(GreetingGrade) -> Boolean>({ it.isExam || it.isShortTest }, { it.isOral }).map { filter ->
                val values =
                    subjects.filterKeys { subjectKey(it) != "sport" }.mapValues { [_, grades] -> grades.filter(filter).map { it.value } }.filterValues { it.isNotEmpty() }
                values
                    .takeIf { all -> all.count { it.value.size > 1 } > 2 }
                    ?.mapValues { it.value.averageOrNull()!! }
                    ?.best()
                    ?.singleOrNull()
                    ?.takeIf { values.getValue(it).size > 1 }
            }
        val worst =
            best?.let {
                yearGrades.filter { grade -> grade.subject == it }.map { grade -> grade.value }.reduce { first, second -> if (lead(first, second) > 0f) second else first }
            }
        add(
            Res.array.greeting_best_subject,
            6,
            "best" to best,
            "average" to best?.let { decimal(averages.getValue(it)) },
            "second" to second,
            "third" to third.takeIf { second != null },
            "lead" to second?.let { decimal(lead(averages.getValue(best!!), averages.getValue(it))) },
            "newBest" to best?.takeIf { formerBest != null && formerBest != it },
            "formerBest" to formerBest,
            "lesson" to
                day
                    ?.lessons
                    ?.find { it.subject == best && it.from > time }
                    ?.nr
                    ?.toString(),
            "month" to leadingSince?.takeIf { it.daysUntil(today) >= 42 }?.let { month(it) },
            "tiedA" to leaders.first().takeIf { leaders.size == 2 },
            "tiedB" to leaders.last(),
            "tiedAverage" to decimal(averages.getValue(leaders.first())),
            "written" to written?.takeIf { it != oral },
            "oral" to oral,
            "worst" to worst?.takeIf { !isSekTwo && it <= 2f }?.let { grade(it) },
            "worstPoints" to worst?.takeIf { isSekTwo && it >= 11f }?.let { grade(it) },
        )

        val comparable = averages.keys.filter { subjects.getValue(it).size > 3 && lead(averages.getValue(it), if (isSekTwo) 5f else 4f) >= 0f }
        val creative = listOf("sport", "art", "music")
        ranking.filter { it in comparable }.let { sorted -> sorted.flatMapIndexed { index, first -> sorted.drop(index + 1).map { first to it } } }.forEach { [first, second] ->
            val firstAverage = averages.getValue(first)
            val secondAverage = averages.getValue(second)
            val lead = lead(firstAverage, secondAverage)
            val overtakenWeeks =
                listOf(4, 6, 8).find { weeks ->
                    averagesBefore.getValue(weeks).let { it[first] != null && it[second] != null && lead(it.getValue(second), it.getValue(first)) > 0f }
                }
            add(
                Res.array.greeting_comparison,
                5,
                "equalA" to first.takeIf { lead == 0f },
                "equal" to decimal(firstAverage).takeIf { lead == 0f },
                "unlikely" to flag((subjectKey(first) in creative) != (subjectKey(second) in creative) && subjectKey(first) != null && subjectKey(second) != null),
                "ahead" to first.takeIf { lead >= step },
                "closeA" to first.takeIf { lead == 0.1f },
                "overtaker" to first.takeIf { lead > 0f && overtakenWeeks != null },
                "second" to second,
                "firstAverage" to decimal(firstAverage),
                "secondAverage" to decimal(secondAverage),
                "difference" to decimal(lead),
                "month" to overtakenWeeks?.let { today.minus(it * 7, DateTimeUnit.DAY) }?.takeIf { it.month != today.month }?.let { month(it) },
                id = "$first|$second",
            )
        }
        val trio =
            averages.entries
                .groupBy { it.value }
                .values
                .find { it.size == 3 }
        val [languages, sciences] =
            listOf(languageKeys, listOf("biology", "chemistry", "physics")).map { keys ->
                averages
                    .filterKeys { subjectKey(it) in keys }
                    .values
                    .toList()
                    .takeIf { it.size > 1 }
                    ?.averageOrNull()
            }
        add(
            Res.array.greeting_comparison,
            5,
            "trio" to trio?.let { subjects -> list(subjects.map { it.key }) },
            "trioAverage" to trio?.first()?.value?.let { decimal(it) },
            "languages" to languages?.let { decimal(it) },
            "sciences" to sciences?.let { decimal(it) },
        )
    }
