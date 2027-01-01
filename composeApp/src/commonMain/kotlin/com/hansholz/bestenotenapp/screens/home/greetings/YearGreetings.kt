package com.hansholz.bestenotenapp.screens.home.greetings

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.abitur_warning_block_one
import bestenotenapp.composeapp.generated.resources.abitur_warning_block_one_parts
import bestenotenapp.composeapp.generated.resources.abitur_warning_block_two
import bestenotenapp.composeapp.generated.resources.abitur_warning_choose_advanced_courses
import bestenotenapp.composeapp.generated.resources.abitur_warning_exam_subjects_missing
import bestenotenapp.composeapp.generated.resources.abitur_warning_good_advanced_exams
import bestenotenapp.composeapp.generated.resources.abitur_warning_good_exams
import bestenotenapp.composeapp.generated.resources.abitur_warning_too_few_courses
import bestenotenapp.composeapp.generated.resources.abitur_warning_too_many_low_advanced_courses
import bestenotenapp.composeapp.generated.resources.abitur_warning_too_many_low_basic_courses
import bestenotenapp.composeapp.generated.resources.abitur_warning_too_many_low_courses
import bestenotenapp.composeapp.generated.resources.abitur_zero_course
import bestenotenapp.composeapp.generated.resources.abitur_zero_exam
import bestenotenapp.composeapp.generated.resources.greeting_abi_blocks
import bestenotenapp.composeapp.generated.resources.greeting_abi_courses
import bestenotenapp.composeapp.generated.resources.greeting_abi_forecast
import bestenotenapp.composeapp.generated.resources.greeting_abi_goals
import bestenotenapp.composeapp.generated.resources.greeting_abi_history
import bestenotenapp.composeapp.generated.resources.greeting_abi_tenth
import bestenotenapp.composeapp.generated.resources.greeting_absence
import bestenotenapp.composeapp.generated.resources.greeting_attendance
import bestenotenapp.composeapp.generated.resources.greeting_attendance_slots
import bestenotenapp.composeapp.generated.resources.greeting_days_left
import bestenotenapp.composeapp.generated.resources.greeting_dry_abi
import bestenotenapp.composeapp.generated.resources.greeting_dry_year
import bestenotenapp.composeapp.generated.resources.greeting_lesson_totals
import bestenotenapp.composeapp.generated.resources.greeting_school_career
import bestenotenapp.composeapp.generated.resources.greeting_term_end
import bestenotenapp.composeapp.generated.resources.greeting_year_progress
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiEvaluation
import com.hansholz.bestenotenapp.screens.grades.abitur.PointSource
import com.hansholz.bestenotenapp.screens.grades.abitur.abiTenths
import com.hansholz.bestenotenapp.screens.grades.abitur.abiThreshold
import com.hansholz.bestenotenapp.screens.grades.abitur.courseKey
import com.hansholz.bestenotenapp.utils.LocalizedText
import com.hansholz.bestenotenapp.utils.isSchoolDay
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.roundToDecimals
import com.hansholz.bestenotenapp.utils.schoolYearProgress
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.math.abs
import kotlin.math.roundToInt

private val blockingAbiWarnings =
    listOf(
        Res.string.abitur_warning_choose_advanced_courses,
        Res.string.abitur_warning_too_few_courses,
        Res.string.abitur_warning_too_many_low_courses,
        Res.string.abitur_warning_too_many_low_advanced_courses,
        Res.string.abitur_warning_too_many_low_basic_courses,
        Res.string.abitur_warning_block_one,
        Res.string.abitur_warning_block_one_parts,
        Res.string.abitur_warning_block_two,
        Res.string.abitur_warning_good_exams,
        Res.string.abitur_warning_good_advanced_exams,
        Res.string.abitur_zero_course,
        Res.string.abitur_zero_exam,
    )

val AbiEvaluation.isMeaningful get() = abiTenths(result.total) != null && result.warnings.none { it is LocalizedText.Resource && it.resource in blockingAbiWarnings }

fun GreetingContext.yearGreetings(): List<Greeting> =
    buildList {
        if (year == null || yearStart == null || yearEnd == null || today !in yearStart..yearEnd) return@buildList
        val dayLength = 1f / yearStart.daysUntil(yearEnd)
        val progress = schoolYearProgress(viewModel.intervals)?.first ?: (yearStart.daysUntil(today) * dayLength)
        val percent = (progress * 100).roundToInt()
        val isOutsideLessons = holidays.any { today in it.from..it.to && (it == summerHolidays || it.from <= yearStart) }
        add(
            Res.array.greeting_year_progress,
            if (isOutsideLessons) 0 else 6,
            "percent" to percent.from(2),
            "left" to (100 - percent).from(2),
            "half" to flag(abs(progress - 0.5f) < dayLength),
            "justHalf" to flag(progress - 0.5f in dayLength..3 * dayLength),
            "third" to flag(progress - 1 / 3f in 0f..3 * dayLength),
            "quarter" to flag(progress - 0.25f in 0f..3 * dayLength),
            "threeQuarters" to flag(progress - 0.75f in 0f..3 * dayLength),
            "minute" to ((progress * 90).toInt() + 1).coerceAtMost(90).toString(),
            "wrapped" to percent.takeIf { it in 1..5 }?.toString(),
            "finish" to percent.takeIf { it in 98..99 }?.toString(),
            "weeks" to (yearStart.daysUntil(today) / 7).from(2),
            "weeksLeft" to (today.daysUntil(yearEnd) / 7).from(2),
        )

        val lastDate = summerHolidays?.from?.minus(1, DateTimeUnit.DAY)
        val allSchoolDates =
            if (freeDates == null ||
                lastDate == null
            ) {
                emptyList()
            } else {
                generateSequence(yearStart) { it.plus(1, DateTimeUnit.DAY) }.takeWhile { it <= lastDate }.filter { isSchoolDay(it, freeDates, listOf(year)) }.toList()
            }
        val [doneDates, leftDates] = allSchoolDates.partition { it < today || (it == today && isSchoolOver) }
        val nextHolidays = holidays.find { it.from > today }
        if (leftDates.isNotEmpty()) {
            add(
                Res.array.greeting_days_left,
                6,
                "days" to leftDates.size.from(11),
                "hundred" to flag(leftDates.size == 100),
                "ninetyNine" to flag(leftDates.size == 99),
                "done" to doneDates.size.from(2),
                "mondays" to leftDates.count { it.dayOfWeek == DayOfWeek.MONDAY }.from(2),
                "weeks" to leftDates.distinctBy { it.minus(it.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY) }.size.from(2),
                "singleDigit" to leftDates.size.takeIf { it in 2..9 }?.toString(),
                "lastWeekday" to weekday(leftDates.last()),
                "lastDate" to date(leftDates.last()),
            )
        }

        val half = halfYears.getOrNull(currentHalf)
        val halfStart = parseDateOrNull(half?.from)
        val halfEnd = parseDateOrNull(half?.to)?.takeIf { it >= today }
        val deadline = parseDateOrNull(half?.editableTo)?.takeIf { half?.editableTo != half?.to }
        val weeksToEnd = halfEnd?.let { today.daysUntil(it) / 7 }
        val isDeadlineOver = deadline != null && deadline < today
        if (halfEnd != null) {
            add(
                Res.array.greeting_term_end,
                if (today.daysUntil(halfEnd) <= 42 && !isOutsideLessons) 12 else 0,
                "deadline" to deadline?.takeIf { !isDeadlineOver }?.let { date(it) },
                "days" to deadline?.let { today.daysUntil(it) }?.takeIf { it in 2..42 }?.toString(),
                "end" to date(halfEnd),
                "halfNumber" to (currentHalf + 1).toString(),
                "deadlineToday" to flag(deadline == today),
                "weeks" to weeksToEnd?.takeIf { it in 2..6 }?.toString(),
                "afterDeadline" to weeksToEnd?.takeIf { isDeadlineOver && it >= 2 }?.toString(),
                "grades" to yearGrades.count { it.half == 0 }.from(2).takeIf { currentHalf == 0 && isDeadlineOver },
                "lastDay" to flag(halfEnd == today),
            )
        }

        val lessons =
            viewModel.currentDayStudentCount.value
                ?.lessonsCount
                ?.toFloatOrNull()
                ?.toInt() ?: 0
        val absentLessons = viewModel.currentLessonStudentCount.value?.notPresentCount
        val days = viewModel.currentDayStudentCount.value?.count ?: 0
        val absentDays = viewModel.currentDayStudentCount.value?.notPresentCount
        val hours = lessons * 0.75f
        val milestone = lessons / 100 * 100
        val lessonsPerDay = if (days > 0) lessons.toFloat() / days else 0f
        add(
            Res.array.greeting_dry_year,
            6,
            "percent" to percent.takeIf { it in 50..60 }?.toString(),
            "startPercent" to percent.takeIf { it in 2..10 }?.toString(),
            "newHalf" to flag(currentHalf == 1 && halfStart != null && halfStart.daysUntil(today) < 7 && yearGrades.isNotEmpty() && yearGrades.none { it.half == 1 }),
            "newYear" to flag(allSchoolDates.isNotEmpty() && allSchoolDates.first() >= monday && day?.start != null),
            "reportDay" to flag(isReportDay),
            "daysToSummer" to leftDates.size.takeIf { it in 2..10 }?.toString(),
            "daysToHolidays" to leftDates.count { nextHolidays != null && it < nextHolidays.from }.takeIf { it in 2..4 }?.toString(),
            "repdigit" to (allSchoolDates.indexOf(today) + 1).takeIf { it in listOf(77, 99, 111) }?.toString(),
            "afterNewYear" to flag(today.month.ordinal == 0 && today.day <= 14 && day?.start != null),
            "lessons" to milestone.takeIf { it > 0 && lessons - it < 8 }?.let { number(it) },
            "daysLeft" to leftDates.size.from(11),
        )

        if (lessons >= 100) {
            add(
                Res.array.greeting_lesson_totals,
                5,
                "lessons" to number(lessons),
                "hours" to number(hours.roundToInt()),
                "daysNonstop" to (hours / 24).roundToInt().from(2),
                "movies" to number((hours / 2).toInt()),
                "matches" to number((hours / 1.5f).toInt()),
                "workWeeks" to (hours / 40).roundToInt().from(2),
                "kilometers" to number((hours * 5).toInt()),
                "potter" to (hours / 19.7f).toInt().from(2),
                "songs" to number((hours * 20).toInt()),
                "orbits" to number((hours * 60 / 92.5f).toInt()),
                "euros" to number((hours * 10).toInt()),
                "minutes" to number(lessons * 45),
                "perDay" to decimal(lessonsPerDay),
                "milestone" to number(milestone).takeIf { lessons - milestone < 8 },
                "toMilestone" to (milestone + 100 - lessons).from(2),
                "nextMilestone" to number(milestone + 100),
                "remaining" to (lessonsPerDay * leftDates.size).roundToInt().takeIf { it >= 20 }?.let { number(it) },
                "moreThanMoon" to flag(hours >= 80),
                "pizzas" to number((hours * 4).toInt()),
                "episodes" to number((hours * 3).toInt()),
                "flights" to (hours / 9).toInt().from(2),
                "marathons" to (hours / 4).toInt().from(2),
            )
        }

        // Rounded down so that only a full attendance is shown as 100 percent
        fun percentage(
            present: Int,
            count: Int,
        ) = (present * 1000L / count).toInt() / 10f

        val totalLessons =
            viewModel.dayStudentCount.value
                ?.lessonsCount
                ?.toFloatOrNull()
                ?.toInt() ?: 0
        val totalDays = viewModel.dayStudentCount.value?.count ?: 0
        val totalAttendance =
            viewModel.lessonStudentCount.value
                ?.notPresentCount
                ?.takeIf { totalLessons > 0 }
                ?.let { percentage(totalLessons - it, totalLessons) }
        val attendance = absentLessons?.takeIf { lessons >= 50 }?.let { percentage(lessons - it, lessons) }
        if (attendance != null && attendance >= 90f) {
            add(
                Res.array.greeting_attendance,
                4,
                "percent" to decimal(attendance),
                "lessons" to number(lessons),
                "present" to number(lessons - absentLessons),
                "high" to decimal(attendance).takeIf { attendance >= 96f },
                "full" to flag(absentLessons == 0),
                "total" to totalAttendance?.takeIf { totalLessons > lessons && it >= 90f }?.let { decimal(it) },
                "days" to days.toString(),
                "presentDays" to absentDays?.let { days - it }?.toString(),
            )
        }

        val slots = viewModel.currentLessonStudentBySlot.filter { it.weekday in 1..5 && (it.count ?: 0) >= 8 && it.presentCount != null && it.lessonNr?.toIntOrNull() != null }
        val attendanceByWeekday = slots.groupBy { it.weekday!! }.mapValues { [_, slots] -> percentage(slots.sumOf { it.presentCount!! }, slots.sumOf { it.count!! }) }
        val safest =
            attendanceByWeekday
                .maxByOrNull {
                    it.value
                }?.takeIf { max -> attendanceByWeekday.size > 3 && max.value >= 90f && attendanceByWeekday.values.count { it == max.value } == 1 }
        val mondayFirst = slots.find { it.weekday == 1 && it.lessonNr == "1" }?.let { percentage(it.presentCount!!, it.count!!) }
        val lastFriday = slots.filter { it.weekday == 5 }.maxByOrNull { it.lessonNr!!.toInt() }
        slots.filter { it.presentCount == it.count }.ifEmpty { listOf(null) }.forEach { full ->
            add(
                Res.array.greeting_attendance_slots,
                4,
                "mondayFirst" to mondayFirst?.takeIf { it >= 90f }?.let { decimal(it) },
                "safest" to safest?.let { weekday(DayOfWeek(it.key)) },
                "safestPercent" to safest?.let { decimal(it.value) },
                "fridayLesson" to lastFriday?.lessonNr,
                "fridayPercent" to lastFriday?.let { percentage(it.presentCount!!, it.count!!) }?.takeIf { it >= 90f }?.let { decimal(it) },
                "neverDay" to full?.let { weekday(DayOfWeek(it.weekday!!)) },
                "neverLesson" to full?.lessonNr,
                id = full?.let { "${it.weekday}|${it.lessonNr}" }.orEmpty(),
            )
        }

        if (lessons in 1..<totalLessons) {
            val since =
                grades.minOfOrNull { it.date }?.takeIf { viewModel.allGradeCollectionsLoaded.value }?.let { date ->
                    viewModel.years.find { date.toString() in it.from..it.to }
                }
            val nextThousand = (totalLessons / 1000 + 1) * 1000
            add(
                Res.array.greeting_school_career,
                4,
                "days" to number(totalDays),
                "lessons" to number(totalLessons),
                "since" to since?.from?.take(4),
                "dayNumber" to number(totalDays).takeIf { totalDays % 100 == 0 && day?.start != null },
                "nonstop" to (totalLessons * 0.75f / 24).roundToInt().from(2)?.let { number(it.toInt()) },
                "yearNumber" to
                    viewModel.years
                        .distinctBy { it.id }
                        .count { since != null && it.from in since.from..year.from }
                        .from(2),
                "attendance" to totalAttendance?.takeIf { it >= 90f }?.let { decimal(it) },
                "toMilestone" to (nextThousand - totalLessons).takeIf { it in 2..500 }?.toString(),
                "milestone" to number(nextThousand),
                "mondays" to number(totalDays / 5),
            )
        }

        if (absentDays != null && days >= 20) {
            add(
                Res.array.greeting_absence,
                1,
                "none" to flag(absentDays == 0),
                "days" to days.toString(),
                "absentDays" to absentDays.takeIf { it in 2..days / 10 }?.toString(),
                "excused" to absentLessons?.from(2)?.takeIf { absentLessons == viewModel.currentLessonStudentCount.value?.notPresentWithAbsenceCount },
            )
        }
    }

fun GreetingContext.abiGreetings(): List<Greeting> =
    buildList {
        if (abi == null || !isSekTwo || !abi.isMeaningful) return@buildList
        val [rules, subjects, result, targets, config] = abi
        val total = result.total
        val tenths = abiTenths(total)!!
        val points = total.toString()
        val grade = decimal(tenths / 10f)
        val next = decimal((tenths - 1) / 10f).takeIf { tenths > 10 }
        val needed = abiThreshold(tenths - 1)
        val missing = needed - total
        val buffer = total - abiThreshold(tenths)
        val courses = subjects.flatMap { subject -> subject.courses.mapIndexedNotNull { slot, course -> course?.let { Triple(subject, slot, it) } } }
        val countedCourses = courses.filter { [subject, slot, _] -> courseKey(subject.id, slot) in result.included }
        val known = courses.filter { it.third.source == PointSource.CALCULATED }
        val open = countedCourses.count { it.third.source == PointSource.ESTIMATED }
        val withPoints = countedCourses.filter { it.third.source == PointSource.CALCULATED }
        val hasOpenExam = result.exams.any { it.estimated }

        fun halfYear(slot: Int) = "${rules.qStartGrade + (slot + rules.qStartHalf) / 2}/${(slot + rules.qStartHalf) % 2 + 1}"

        add(
            Res.array.greeting_abi_forecast,
            5,
            "grade" to grade,
            "points" to points,
            "percent" to (total / 9f).roundToInt().toString(),
            "double" to points.takeIf { total > 600 },
            "smooth" to grade.takeIf { tenths % 10 == 0 },
        )

        val examFactor = 20 / result.exams.size.coerceAtLeast(4)
        val examPoints = (missing + examFactor - 1) / examFactor
        add(
            Res.array.greeting_abi_tenth,
            5,
            "grade" to grade,
            "next" to next,
            "missing" to missing.from(2).takeIf { next != null },
            "needed" to needed.toString().takeIf { next != null },
            "points" to points,
            "close" to missing.takeIf { next != null && it in 2..4 }?.toString(),
            "examPoints" to examPoints.from(2).takeIf { next != null && result.exams.any { it.estimated && it.points + examPoints <= 15 } },
            "previous" to decimal((tenths + 1) / 10f).takeIf { missing < buffer + 1 },
            "buffer" to buffer.from(2),
        )

        val abiHistory = history.abiTotals.mapNotNull { [date, before] -> parseDateOrNull(date)?.takeIf { it < today }?.let { it to before } }.sortedBy { it.first }
        val earlier = abiHistory.find { [date, before] -> date.daysUntil(today) >= 14 && before < total }
        val earlierTenths = earlier?.let { abiTenths(it.second) }?.takeIf { it > tenths }
        val stableSince = abiHistory.takeLastWhile { abiTenths(it.second) == tenths }.firstOrNull()?.first
        val pastHistory = abiHistory.dropLastWhile { abiTenths(it.second) == tenths }
        val beforeGrade =
            abiHistory
                .lastOrNull()
                ?.takeIf { [date, _] -> newGrades.size == 1 && date.daysUntil(today) <= 7 && yearGrades.none { it !in newGrades && it.date > date } }
                ?.second
        add(
            Res.array.greeting_abi_history,
            7,
            "before" to earlierTenths?.let { decimal(it / 10f) },
            "grade" to grade,
            "month" to earlier?.first?.takeIf { it.month != today.month && it.daysUntil(today) < 330 }?.let { month(it) },
            "gain" to earlier?.let { total - it.second }?.from(2),
            "weeks" to earlier?.let { it.first.daysUntil(today) / 7 }?.toString(),
            "best" to grade.takeIf { pastHistory.isNotEmpty() && pastHistory.all { (abiTenths(it.second) ?: 99) > tenths } },
            "twoGone" to grade.takeIf { tenths < 20 && abiHistory.any { abiTenths(it.second) in 20..29 } },
            "stableWeeks" to stableSince?.let { it.daysUntil(today) / 7 }?.from(3),
            "subject" to newGrades.singleOrNull()?.subject,
            "gradeGain" to beforeGrade?.let { total - it }?.from(2),
        )

        val best = known.maxByOrNull { it.third.points }?.takeIf { max -> known.count { it.third.points == max.third.points } == 1 }
        val areExamsChosen = result.warnings.none { it is LocalizedText.Resource && it.resource == Res.string.abitur_warning_exam_subjects_missing }
        val dropped = known.filter { areExamsChosen && courseKey(it.first.id, it.second) !in result.included }.minByOrNull { it.third.points }
        val doubled = subjects.filter { it.id in result.doubled }
        val doubledCourse =
            withPoints
                .filter { [subject, slot, course] -> subject.id == doubled.firstOrNull()?.id && slot < rules.lkDoubledSlots && course.points % 1f == 0f }
                .maxByOrNull { it.third.points }
        val averages = known.groupBy { it.first }.mapValues { [_, courses] -> courses.map { it.third.points }.averageOrNull()!! }
        val strongest = averages.maxByOrNull { it.value }?.takeIf { max -> averages.values.count { it == max.value } == 1 && known.count { it.first == max.key } > 1 }
        val sums =
            withPoints
                .groupBy { it.first }
                .mapValues { [subject, courses] ->
                    courses.map { [_, slot, course] -> course.points * if (subject.id in result.doubled && slot < rules.lkDoubledSlots) 2 else 1 }.sum()
                }
        val mostPoints = sums.maxByOrNull { it.value }?.takeIf { max -> sums.values.count { it == max.value } == 1 }
        val lks = averages.filterKeys { it.isLk }.entries.sortedByDescending { it.value }
        add(
            Res.array.greeting_abi_courses,
            6,
            "counted" to countedCourses.size.toString(),
            "left" to (courses.size - countedCourses.size).from(2).takeIf { areExamsChosen },
            "best" to best?.first?.name,
            "bestHalf" to best?.let { halfYear(it.second) },
            "bestPoints" to best?.let { grade(it.third.points.roundToDecimals(1)) },
            "dropped" to dropped?.first?.name,
            "droppedHalf" to dropped?.let { halfYear(it.second) },
            "doubledA" to doubled.firstOrNull()?.name,
            "doubledB" to doubled.getOrNull(1)?.name,
            "doubledPoints" to
                doubledCourse
                    ?.third
                    ?.points
                    ?.toInt()
                    ?.from(2),
            "doubledHalf" to doubledCourse?.let { halfYear(it.second) },
            "doubledResult" to doubledCourse?.let { it.third.points.toInt() * 2 }?.toString(),
            "withPoints" to withPoints.size.from(2),
            "open" to open.from(2),
            "half" to withPoints.size.from(2).takeIf { withPoints.size * 2 == countedCourses.size },
            "strongest" to strongest?.key?.name,
            "strongestAverage" to strongest?.let { decimal(it.value) },
            "mostPoints" to mostPoints?.key?.name,
            "noneUnderFive" to known.size.from(4).takeIf { known.all { it.third.points >= 5f } },
            "thirteen" to known.count { it.third.points >= 13f }.from(2),
            "betterLk" to
                lks
                    .firstOrNull()
                    ?.key
                    ?.name
                    .takeIf { lks.size == 2 && lks[0].value > lks[1].value },
            "otherLk" to lks.getOrNull(1)?.key?.name,
        )

        val average = known.map { it.third.points }.averageOrNull()
        val safeGoal = targets.filter { [_, needed] -> average != null && needed != null && needed < average }.minByOrNull { it.first }
        val nextGoal = targets.filter { [goal, needed] -> goal < tenths && needed != null }.maxByOrNull { it.first }
        listOfNotNull(safeGoal, nextGoal).distinct().forEach { goal ->
            add(
                Res.array.greeting_abi_goals,
                5,
                "goal" to decimal(goal.first / 10f),
                "needed" to goal.second?.from(2),
                "oneZero" to flag(tenths > 10 && targets.any { it.first == 10 && it.second != null }),
                "average" to average?.takeIf { goal == safeGoal }?.let { decimal(it) },
                id = goal.first.toString(),
            )
        }

        add(
            Res.array.greeting_abi_blocks,
            4,
            "one" to result.blockI.toString(),
            "two" to result.blockII.toString(),
            "oneOver" to result.blockI.takeIf { it > 200 }?.toString(),
            "fiveExams" to flag(result.exams.size == 5 && hasOpenExam),
            "estimated" to flag(hasOpenExam),
        )

        if (tenths <= 25) {
            add(
                Res.array.greeting_dry_abi,
                6,
                "grade" to grade,
                "points" to points,
                "esc" to points.takeIf { total >= 640 },
                "frame" to grade.takeIf { tenths <= 15 },
                "onePointTo" to next?.takeIf { missing == 1 },
                "coursesLeft" to open.from(2),
                "dropped" to dropped?.first?.name,
                "droppedHalf" to dropped?.let { halfYear(it.second) },
                "perfect" to flag(tenths == 10),
                "leadingOne" to flag(tenths < 20),
                "noExam" to
                    flag(
                        open > 0 && (config.examPoints + config.partPoints + config.extraPoints).isEmpty() && config.bellWritten == null && config.bellColloquium == null,
                    ),
            )
        }
    }
