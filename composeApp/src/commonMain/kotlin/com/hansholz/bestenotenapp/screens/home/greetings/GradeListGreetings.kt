package com.hansholz.bestenotenapp.screens.home.greetings

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.greeting_distribution
import bestenotenapp.composeapp.generated.resources.greeting_earlier_years
import bestenotenapp.composeapp.generated.resources.greeting_grade_count
import bestenotenapp.composeapp.generated.resources.greeting_look_back
import bestenotenapp.composeapp.generated.resources.greeting_streaks
import bestenotenapp.composeapp.generated.resources.greeting_weekday_grades
import bestenotenapp.composeapp.generated.resources.greeting_written_oral
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.isSchoolDay
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.roundToDecimals
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.math.roundToInt

fun GreetingContext.gradeListGreetings(
    subjects: Map<String, List<GreetingGrade>>,
    overall: Float?,
    timetableSubjects: List<String>,
): List<Greeting> =
    buildList {
        val count = yearGrades.size
        if (count < 8) return@buildList
        val weekday = today.dayOfWeek
        val veryGood = if (isSekTwo) 10f else 2f
        val thisWeek = yearGrades.filter { it.date >= monday }
        val lastWeekCount = yearGrades.count { it.date < monday && it.date.daysUntil(monday) <= 7 }
        val months = yearGrades.groupBy { LocalDate(it.date.year, it.date.month, 1) }
        val thisMonth = months[monthStart].orEmpty()
        val lastMonthStart = monthStart.minus(1, DateTimeUnit.MONTH)
        val lastMonth = months[lastMonthStart].orEmpty()
        val values = yearGrades.map { it.value }

        if (count >= 10) {
            val monthAverages = months.mapValues { [_, grades] -> grades.map { it.value }.averageOrNull()!! }
            val bestMonth =
                monthAverages.entries.find { best ->
                    months.getValue(best.key).size > 3 && monthAverages.size > 1 && monthAverages.all { it.key == best.key || lead(best.value, it.value) > 0f }
                }
            val thisMonthAverage = thisMonth.map { it.value }.averageOrNull()?.takeIf { thisMonth.size > 2 }
            val lastMonthAverage = lastMonth.map { it.value }.averageOrNull()?.takeIf { lastMonth.size > 2 }
            val lastWorse = yearGrades.lastOrNull { overall != null && lead(it.value, overall) <= 0f }?.date
            val streak = if (overall == null) 0 else yearGrades.count { lastWorse == null || it.date > lastWorse }
            val goodStreaks =
                values.fold(listOf(0)) { streaks, value -> if (lead(value, veryGood) >= 0f) streaks.dropLast(1) + (streaks.last() + 1) else streaks + 0 }
            val [limit, limitDate] =
                listOf(veryGood, good).map { limit -> limit to yearGrades.lastOrNull { lead(it.value, limit) < 0f }?.date }.find { [_, date] ->
                    val since = date ?: yearGrades.first().date
                    since.daysUntil(today) >= 21 && yearGrades.count { it.date > since } > 3
                } ?: (null to null)
            val onesThisWeek = thisWeek.filter { !isSekTwo && it.value == 1f }
            val weeks = yearGrades.groupBy { it.date.minus(it.date.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY) }
            val weekAverages = weeks.mapValues { [_, grades] -> grades.map { it.value }.averageOrNull()!! }
            val bestWeek =
                weekAverages.entries.find { best ->
                    weeks.getValue(best.key).size > 2 && weekAverages.size > 2 && weekAverages.all { it.key == best.key || lead(best.value, it.value) > 0f }
                }
            val worstAverage =
                subjects.values
                    .mapNotNull { average(it)?.roundToDecimals(2) }
                    .takeIf { it.size > 3 }
                    ?.reduce { first, second -> if (lead(first, second, 2) > 0f) second else first }
            add(
                Res.array.greeting_streaks,
                6,
                "streak" to streak.from(3),
                "bestMonth" to bestMonth?.let { month(it.key) },
                "bestMonthAverage" to bestMonth?.let { decimal(it.value) },
                "betterMonth" to month(today).takeIf { thisMonthAverage != null && lastMonthAverage != null && lead(thisMonthAverage, lastMonthAverage) > 0f },
                "betterMonthAverage" to thisMonthAverage?.let { decimal(it) },
                "worseMonth" to month(lastMonthStart),
                "worseMonthAverage" to lastMonthAverage?.let { decimal(it) },
                "weeks" to limit?.let { ((limitDate ?: yearGrades.first().date).daysUntil(today) / 7).toString() },
                "limit" to limit?.let { grade(it) },
                "onesWeek" to onesThisWeek.size.from(2).takeIf { onesThisWeek.distinctBy { it.subject }.size == onesThisWeek.size },
                "currentStreak" to goodStreaks.last().from(3).takeIf { goodStreaks.max() > goodStreaks.last() },
                "recordStreak" to goodStreaks.max().toString(),
                "monthCount" to thisMonth.size.from(3).takeIf { overall != null && thisMonth.all { lead(it.value, overall) > 0f } },
                "bestWeek" to bestWeek?.let { date(it.key) },
                "bestWeekAverage" to bestWeek?.let { decimal(it.value) },
                "worstSubject" to worstAverage?.takeIf { lead(it, good, 2) >= 0f }?.let { decimal(it, 2) },
            )
            subjects.forEach { [subject, grades] ->
                val subjectValues = grades.map { it.value }
                val goodInRow = subjectValues.takeLastWhile { lead(it, veryGood) >= 0f && (isSekTwo || it % 1f == 0f) }.size.from(3)
                add(
                    Res.array.greeting_streaks,
                    6,
                    "subject" to subject,
                    "goodInRow" to goodInRow.takeIf { !isSekTwo },
                    "goodPointsInRow" to goodInRow.takeIf { isSekTwo },
                    "record" to
                        subject.takeIf {
                            grades.size > 3 && grades.last().date.daysUntil(today) <= 21 && lead(subjectValues.last(), veryGood) >= 0f &&
                                subjectValues.dropLast(1).all { lead(subjectValues.last(), it) > 0f }
                        },
                    "twos" to subjectValues.takeLastWhile { !isSekTwo && it == 2f }.size.from(3),
                    id = subject,
                )
            }

            val byValue = values.groupingBy { it }.eachCount()
            val mostCount = byValue.values.max()
            val most =
                byValue.keys
                    .singleOrNull { byValue[it] == mostCount }
                    ?.takeIf { it % 1f == 0f }
                    ?.toInt()
            val [ones, twos, threes] = (1..3).map { value -> values.count { !isSekTwo && it == value.toFloat() } }
            val twoDigits = values.count { isSekTwo && it >= 10f }
            val onesBySubject = subjects.mapValues { [_, grades] -> grades.count { !isSekTwo && it.value == 1f } }.filterValues { it > 0 }
            val oneSubject = onesBySubject.maxByOrNull { it.value }?.takeIf { max -> max.value > 1 && onesBySubject.values.count { it == max.value } == 1 }
            add(
                Res.array.greeting_distribution,
                5,
                "most" to most?.takeIf { !isSekTwo && it <= 3 }?.toString(),
                "mostPoints" to most?.takeIf { isSekTwo && it >= 7 }?.toString(),
                "ones" to ones.from(2),
                "goodShare" to ((ones + twos) * 100f / count).roundToInt().from(50).takeIf { !isSekTwo },
                "total" to count.toString(),
                "twoDigits" to twoDigits.from(2),
                "fifteens" to values.count { isSekTwo && it == 15f }.from(2),
                "half" to most?.takeIf { !isSekTwo && it <= 3 && mostCount * 100 / count in 45..55 }?.toString(),
                "threes" to threes.from(2).takeIf { threes < ones },
                "sameThrees" to threes.from(2).takeIf { threes == ones },
                "twos" to twos.from(3),
                "oneSubject" to oneSubject?.key,
                "oneSubjectCount" to oneSubject?.value?.toString(),
                "oneSubjects" to onesBySubject.size.from(2),
            )
        }

        val top = subjects.entries.maxBy { it.value.size }.takeIf { max -> max.value.size > 3 && subjects.values.count { it.size == max.value.size } == 1 }
        val topMonth = months.entries.maxBy { it.value.size }.takeIf { max -> months.size > 1 && max.value.size > 1 && months.values.count { it.size == max.value.size } == 1 }
        val topDay =
            yearGrades
                .groupBy { it.date }
                .entries
                .maxBy { it.value.size }
                .takeIf { it.value.size > 2 }
        val quiet =
            subjects
                .mapValues {
                    it.value
                        .last()
                        .date
                        .daysUntil(today) / 7
                }.maxBy { it.value }
                .takeIf { it.value > 3 }
        val weeks = yearStart!!.daysUntil(today) / 7
        val halfWeeks =
            halfYears
                .getOrNull(1)
                ?.let { parseDateOrNull(it.from) }
                ?.daysUntil(today)
                ?.div(7)
                ?.takeIf { currentHalf == 1 }
        add(
            Res.array.greeting_grade_count,
            6,
            "count" to count.toString(),
            "thisWeek" to thisWeek.size.from(2),
            "weeks" to weeks.from(2),
            "perWeek" to (count * 7f / yearStart.daysUntil(today).coerceAtLeast(1)).roundToInt().from(2).takeIf { weeks >= 6 },
            "top" to top?.key,
            "topCount" to top?.value?.size?.toString(),
            "rare" to subjects.entries.find { it.value.size == 1 }?.key,
            "days" to
                yearGrades
                    .last()
                    .date
                    .daysUntil(today)
                    .from(3)
                    .takeIf { newGrades.isEmpty() },
            "lastSubject" to yearGrades.last().subject,
            "jump" to thisWeek.size.from(2).takeIf { lastWeekCount == 1 },
            "lastMonth" to month(lastMonthStart),
            "lastMonthCount" to lastMonth.size.from(2),
            "month" to month(today),
            "monthCount" to thisMonth.size.from(2),
            "topMonth" to topMonth?.let { month(it.key) },
            "topMonthCount" to topMonth?.value?.size?.toString(),
            "jubilee" to count.takeIf { it in listOf(25, 50, 75, 100) && yearGrades.last().date.daysUntil(today) <= 7 }?.toString(),
            "nextJubilee" to (count + 1).takeIf { it in listOf(25, 50, 75, 100) && today < (summerHolidays?.from ?: yearEnd!!.minus(56, DateTimeUnit.DAY)) }?.toString(),
            "quiet" to quiet?.key,
            "quietWeeks" to quiet?.value?.toString(),
            "noneYet" to flag(weekday <= DayOfWeek.WEDNESDAY && thisWeek.isEmpty() && day?.start != null),
            "longestPause" to yearGrades.zipWithNext { first, second -> first.date.daysUntil(second.date) }.maxOrNull()?.from(10),
            "dayCount" to topDay?.value?.size?.toString(),
            "dayDate" to topDay?.let { date(it.key) },
            "allSubjects" to timetableSubjects.size.from(2).takeIf { timetableSubjects.toSet() == subjects.keys },
            "halfWeeks" to halfWeeks?.from(2),
            "halfCount" to yearGrades.count { it.half == 1 }.from(2).takeIf { currentHalf == 1 },
        )

        val written =
            yearGrades
                .filter { (it.isExam || it.isShortTest) && subjectKey(it.subject) != "sport" }
                .map { it.value }
                .takeIf { it.size > 3 }
                ?.averageOrNull()
        val oral =
            yearGrades
                .filter { it.isOral && subjectKey(it.subject) != "sport" }
                .map { it.value }
                .takeIf { it.size > 3 }
                ?.averageOrNull()
        val oralLead = if (written != null && oral != null) lead(oral, written) else null
        val bySubject =
            subjects.filterKeys { subjectKey(it) != "sport" }.mapNotNull { [subject, grades] ->
                val subjectWritten =
                    grades
                        .filter { it.isExam || it.isShortTest }
                        .map { it.value }
                        .takeIf { it.size > 1 }
                        ?.averageOrNull() ?: return@mapNotNull null
                val subjectOral =
                    grades
                        .filter { it.isOral }
                        .map { it.value }
                        .takeIf { it.size > 1 }
                        ?.averageOrNull() ?: return@mapNotNull null
                Triple(subject, subjectOral, subjectWritten)
            }
        val talker = bySubject.maxByOrNull { lead(it.second, it.third) }?.takeIf { lead(it.second, it.third) >= step }
        val writer = bySubject.maxByOrNull { lead(it.third, it.second) }?.takeIf { lead(it.third, it.second) >= step }
        val exams = yearGrades.filter { it.isExam }
        val examAverage = exams.map { it.value }.takeIf { it.size > 1 }?.averageOrNull()
        val shortTestAverage =
            yearGrades
                .filter { it.isShortTest }
                .map { it.value }
                .takeIf { it.size > 2 }
                ?.averageOrNull()
        val bestExam = exams.takeIf { it.size > 1 }?.find { best -> exams.all { it.id == best.id || lead(best.value, it.value) > 0f } }
        add(
            Res.array.greeting_written_oral,
            5,
            "written" to written?.let { decimal(it) },
            "oral" to oral?.let { decimal(it) },
            "oralAhead" to oralLead?.takeIf { it >= 0.2f }?.let { decimal(it) },
            "writtenAhead" to oralLead?.takeIf { it <= -0.2f }?.let { decimal(-it) },
            "talker" to talker?.first,
            "talkerOral" to talker?.let { decimal(it.second) },
            "talkerWritten" to talker?.let { decimal(it.third) },
            "writer" to writer?.first,
            "writerWritten" to writer?.let { decimal(it.third) },
            "writerOral" to writer?.let { decimal(it.second) },
            "equal" to oralLead?.takeIf { it in listOf(-0.1f, 0.1f) }?.let { decimal(0.1f) },
            "classTests" to exams.size.from(2).takeIf { !isSekTwo },
            "classTestAverage" to examAverage?.takeIf { !isSekTwo }?.let { decimal(it) },
            "bestClassTest" to bestExam?.subject.takeIf { !isSekTwo },
            "shortTestAverage" to shortTestAverage?.takeIf { examAverage != null && lead(it, examAverage) > 0f }?.let { decimal(it) },
            "exams" to exams.size.from(2).takeIf { isSekTwo },
            "examAverage" to examAverage?.takeIf { isSekTwo }?.let { decimal(it) },
            "bestExam" to bestExam?.subject.takeIf { isSekTwo },
            "bestExamPoints" to bestExam?.let { grade(it.value) },
        )

        if (count >= 20) {
            val weekdays = yearGrades.groupBy { it.date.dayOfWeek }
            val counts = DayOfWeek.entries.associateWith { weekdays[it].orEmpty().size }
            val weekdayAverages = weekdays.mapValues { [_, grades] -> grades.map { it.value }.averageOrNull()!! }
            val top = counts.keys.singleOrNull { counts[it] == counts.values.max() }?.takeIf { it <= DayOfWeek.FRIDAY }
            val fewest = counts.filterKeys { it <= DayOfWeek.FRIDAY }.let { counts -> counts.keys.singleOrNull { counts[it] == counts.values.min() } }
            val [best, weak] =
                listOf(1, -1).map { sign ->
                    weekdayAverages.entries.find { found ->
                        found.key <= DayOfWeek.FRIDAY && weekdays.getValue(found.key).size > 3 && weekdayAverages.size > 2 &&
                            weekdayAverages.all { it.key == found.key || lead(found.value, it.value) * sign > 0f }
                    }
                }
            add(
                Res.array.greeting_weekday_grades,
                4,
                "top" to top?.let { weekday(it) },
                "topCount" to top?.let { counts[it] }?.toString(),
                "total" to count.toString(),
                "isTop" to flag(top == weekday),
                "best" to best?.let { weekday(it.key) },
                "bestAverage" to best?.let { decimal(it.value) },
                "weak" to weak?.let { weekday(it.key) },
                "weakAverage" to weak?.let { decimal(it.value) },
                "fewest" to fewest?.let { weekday(it) },
                "bestMonday" to flag(best?.key == DayOfWeek.MONDAY),
            )
        }
    }

fun GreetingContext.earlierGradeGreetings(): List<Greeting> =
    buildList {
        if (stage == null || year == null || yearStart == null || yearGrades.isEmpty()) return@buildList
        val yearAgo = today.minus(1, DateTimeUnit.YEAR)
        val yearGroups =
            viewModel.years
                .asSequence()
                .distinctBy { it.id }
                .sortedByDescending { it.from }
                .filter { it.from <= year.from }
                .map { schoolYear -> schoolYear to grades.filter { it.yearId == schoolYear.id && it.stage == stage } }
                .takeWhile { it.second.size >= 8 }
                .toList()
        val averages =
            yearGroups.map { [_, grades] ->
                grades.groupBy { it.subject }.mapNotNull { [subject, subjectGrades] -> average(subjectGrades)?.let { subject to it.roundToDecimals(1) } }.toMap()
            }
        val lastGrades = yearGroups.getOrNull(1)?.second.orEmpty()

        // In the second half-year of the upper secondary level, the average of the whole year is not shown anywhere
        if (yearGroups.size > 1 && averages.none { it.isEmpty() } && !(isSekTwo && currentHalf == 1)) {
            val [current, last] = averages
            val overalls = yearGroups.mapNotNull { overallAverage(it.second) }.takeIf { it.size == yearGroups.size }.orEmpty()
            val best = averages.map { all -> all.keys.singleOrNull { subject -> all.all { it.key == subject || lead(all.getValue(subject), it.value) > 0f } } }
            val inRow = best.takeWhile { it != null && it == best.first() }.size
            val improvements = current.mapNotNull { [subject, now] -> last[subject]?.let { subject to lead(now, it) } }.filter { it.second > 0f }
            val overallYearAgo =
                lastGrades
                    .takeIf { grades -> grades.filter { it.date <= yearAgo }.distinctBy { it.subject }.size > 3 }
                    ?.let { overallAverage(it, yearAgo) }
            val weakest =
                averages.withIndex().drop(2).firstNotNullOfOrNull { [index, all] ->
                    all.keys
                        .find { subject -> all.all { it.key == subject || lead(it.value, all.getValue(subject)) > 0f } }
                        ?.takeIf { subject -> subject in current && lead(current.getValue(subject), all.getValue(subject)) >= if (isSekTwo) 3f else 1f }
                        ?.let { index to it }
                }
            val bestYear = overalls.indices.find { index -> overalls.size > 2 && overalls.indices.all { it == index || lead(overalls[index], overalls[it]) > 0f } }
            val yearTotals = yearGroups.map { it.second.size }
            add(
                Res.array.greeting_earlier_years,
                6,
                "lastBest" to best[1]?.takeIf { it != best[0] },
                "nowBest" to best[0],
                "inRow" to inRow.from(2),
                "agoYears" to best.lastIndex.from(2),
                "agoBest" to best.last(),
                "total" to yearTotals.sum().toString().takeIf { viewModel.allGradeCollectionsLoaded.value },
                "yearCount" to yearGroups.size.toString(),
                "lastTotal" to yearTotals[1].toString(),
                "nowTotal" to yearTotals[0].takeIf { it >= yearTotals[1] * 0.8f }?.toString(),
                "overallLast" to overallYearAgo?.takeIf { overalls.isNotEmpty() && lead(overalls[0], it) > 0f }?.let { decimal(it, 2) },
                "overallNow" to overalls.firstOrNull()?.let { decimal(it, 2) },
                "threeYears" to overalls.takeIf { it.size > 2 }?.let { all -> list(all.take(3).reversed().map { decimal(it, 2) }) },
                "weakYears" to weakest?.first?.toString(),
                "weakSubject" to weakest?.second,
                "weakNow" to weakest?.let { decimal(current.getValue(it.second)) },
                "moreOnes" to flag(!isSekTwo && yearGrades.count { it.value == 1f } > lastGrades.count { it.value == 1f }),
                "bestYear" to bestYear?.let { yearGroups[it].first.name },
                "bestYearAverage" to bestYear?.let { decimal(overalls[it], 2) },
                "betterCount" to improvements.size.from(2),
                "betterMost" to improvements.maxByOrNull { it.second }?.takeIf { max -> max.second >= step && improvements.count { it.second == max.second } == 1 }?.first,
            )
            current.forEach { [subject, now] ->
                val previous =
                    averages
                        .drop(1)
                        .map { it[subject] }
                        .takeWhile { it != null }
                        .filterNotNull()
                val betterYears = previous.takeWhile { lead(now, it) > 0f }.size
                val yearsWithoutOne =
                    yearGroups
                        .drop(1)
                        .map { it.second }
                        .takeWhile { grades -> grades.any { it.subject == subject } && grades.none { it.subject == subject && it.value == 1f } }
                        .size
                val worst =
                    yearGroups
                        .take(previous.size + 1)
                        .mapNotNull { [_, grades] -> average(grades.filter { it.subject == subject })?.roundToDecimals(2) }
                        .reduce { first, second -> if (lead(first, second, 2) > 0f) second else first }
                add(
                    Res.array.greeting_earlier_years,
                    6,
                    "subject" to subject,
                    "last" to last[subject]?.takeIf { lead(now, it) >= step }?.let { decimal(it) },
                    "now" to decimal(now),
                    "difference" to last[subject]?.let { lead(now, it) }?.takeIf { it >= step }?.let { decimal(it) },
                    "years" to betterYears.from(2),
                    "equalSubject" to subject.takeIf { last[subject] == now },
                    "firstOne" to subject.takeIf { !isSekTwo && yearGrades.find { it.subject == subject && it.value == 1f }?.let { it.date.daysUntil(today) <= 30 } == true },
                    "firstOneYears" to yearsWithoutOne.from(2),
                    "neverWorse" to subject.takeIf { lead(worst, if (isSekTwo) 10f else 2.5f, 2) >= 0f },
                    "neverWorseAverage" to decimal(worst, 2),
                    "neverWorseYears" to (previous.size + 1).from(3),
                    id = subject,
                )
            }

            last.keys.filter { it in current }.forEach { subject ->
                val before = average(lastGrades.filter { it.subject == subject }, yearAgo)?.roundToDecimals(1) ?: return@forEach
                if (lead(current.getValue(subject), before) <= 0f) return@forEach
                add(
                    Res.array.greeting_look_back,
                    5,
                    "yearSubject" to subject,
                    "yearAverage" to decimal(before),
                    "now" to decimal(current.getValue(subject)),
                    id = subject,
                )
            }
        }

        val fromYearAgo = grades.filter { it.date == yearAgo }
        val topGrade = fromYearAgo.find { it.stage == SecondaryStage.TWO && it.value >= 10f }
        val agoGrade = fromYearAgo.firstOrNull { it.collection.type.length > 4 }
        val [agoYears, agoCount] = (2..8).map { years -> years to grades.count { it.date == today.minus(years, DateTimeUnit.YEAR) } }.find { it.second > 1 } ?: (null to null)
        val monthBefore = yearGrades.count { it.date <= today.minus(1, DateTimeUnit.MONTH) }
        val firstDate = yearGrades.first().date
        val firstSchoolDate =
            generateSequence(yearStart) { it.plus(1, DateTimeUnit.DAY) }.takeWhile { it <= firstDate }.find { freeDates != null && isSchoolDay(it, freeDates, listOf(year)) }
        val veryFirst =
            grades.first().takeIf { first -> viewModel.allGradeCollectionsLoaded.value && first.yearId != year.id && grades.count { it.date == first.date } == 1 }
        add(
            Res.array.greeting_look_back,
            5,
            "oneSubject" to fromYearAgo.find { it.stage == SecondaryStage.ONE && it.value == 1f }?.subject,
            "topSubject" to topGrade?.subject,
            "topPoints" to topGrade?.let { grade(it.value) },
            "agoSubject" to agoGrade?.subject,
            "agoType" to agoGrade?.collection?.type,
            "agoYears" to agoYears?.toString(),
            "agoCount" to agoCount?.toString(),
            "firstSubject" to yearGrades.first().subject.takeIf { yearGrades.count { it.date == firstDate } == 1 },
            "firstDays" to firstSchoolDate?.daysUntil(firstDate)?.takeIf { it in 2..14 }?.toString(),
            "monthBefore" to monthBefore.from(2).takeIf { monthBefore < yearGrades.size },
            "count" to yearGrades.size.toString(),
            "veryFirst" to veryFirst?.subject,
            "veryFirstDate" to veryFirst?.let { "${month(it.date)} ${it.date.year}" },
        )
    }
