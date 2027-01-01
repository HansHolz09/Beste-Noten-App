package com.hansholz.bestenotenapp.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_close
import bestenotenapp.composeapp.generated.resources.home_holidays_summer
import bestenotenapp.composeapp.generated.resources.home_stats_absent_days
import bestenotenapp.composeapp.generated.resources.home_stats_absent_lessons
import bestenotenapp.composeapp.generated.resources.home_stats_attendance_by_lesson
import bestenotenapp.composeapp.generated.resources.home_stats_attendance_by_lesson_total
import bestenotenapp.composeapp.generated.resources.home_stats_average
import bestenotenapp.composeapp.generated.resources.home_stats_days_left
import bestenotenapp.composeapp.generated.resources.home_stats_holidays
import bestenotenapp.composeapp.generated.resources.home_stats_holidays_period
import bestenotenapp.composeapp.generated.resources.home_stats_interval
import bestenotenapp.composeapp.generated.resources.home_stats_interval_with_deadline
import bestenotenapp.composeapp.generated.resources.home_stats_intervals
import bestenotenapp.composeapp.generated.resources.home_stats_lessons
import bestenotenapp.composeapp.generated.resources.home_stats_notice
import bestenotenapp.composeapp.generated.resources.home_stats_notice_demo
import bestenotenapp.composeapp.generated.resources.home_stats_other_free_days
import bestenotenapp.composeapp.generated.resources.home_stats_refresh
import bestenotenapp.composeapp.generated.resources.home_stats_school_days
import bestenotenapp.composeapp.generated.resources.home_stats_school_days_left
import bestenotenapp.composeapp.generated.resources.home_stats_semester
import bestenotenapp.composeapp.generated.resources.home_stats_starts_in_days
import bestenotenapp.composeapp.generated.resources.home_stats_title
import bestenotenapp.composeapp.generated.resources.home_stats_total_data
import bestenotenapp.composeapp.generated.resources.home_stats_year_data
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Insights
import com.composables.icons.materialsymbols.rounded.Refresh
import com.hansholz.bestenotenapp.api.models.JournalLessonStudentBySlot
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.scrollableEdgeFade
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.utils.LocalFormats
import com.hansholz.bestenotenapp.utils.formateDate
import com.hansholz.bestenotenapp.utils.holidays
import com.hansholz.bestenotenapp.utils.isSchoolDay
import com.hansholz.bestenotenapp.utils.isWeekend
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.roundToDecimals
import com.hansholz.bestenotenapp.utils.tryRemember
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

private val semesterRegex = Regex("""(.)\. ?HJ(.*)""")

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StatsDialog(
    viewModel: ViewModel,
    homeViewModel: HomeViewModel,
) {
    LaunchedEffect(homeViewModel.isStatsDialogShown) {
        if (
            homeViewModel.isStatsDialogShown &&
            (
                viewModel.intervals.isEmpty() ||
                    viewModel.noSchoolDates.value == null ||
                    viewModel.dayStudentCount.value == null ||
                    viewModel.lessonStudentCount.value == null ||
                    viewModel.lessonStudentBySlot.isEmpty() ||
                    viewModel.currentDayStudentCount.value == null ||
                    viewModel.currentLessonStudentCount.value == null ||
                    viewModel.currentLessonStudentBySlot.isEmpty()
            )
        ) {
            homeViewModel.isStatsDialogLoading = true
            coroutineScope {
                launch { viewModel.loadIntervals() }
                viewModel.loadYears()
                if (viewModel.noSchoolDates.value == null) {
                    launch { viewModel.getNoSchoolDates()?.let { viewModel.noSchoolDates.value = it } }
                }
                if (viewModel.dayStudentCount.value == null) {
                    launch { viewModel.getDayStudentCount()?.let { viewModel.dayStudentCount.value = it } }
                }
                if (viewModel.lessonStudentCount.value == null) {
                    launch { viewModel.getLessonStudentCount()?.let { viewModel.lessonStudentCount.value = it } }
                }
                if (viewModel.lessonStudentBySlot.isEmpty()) {
                    launch { viewModel.getLessonStudentBySlot()?.let { viewModel.lessonStudentBySlot.addAll(it) } }
                }
                if (viewModel.currentDayStudentCount.value == null) {
                    launch { viewModel.getDayStudentCount(viewModel.user.value?.year)?.let { viewModel.currentDayStudentCount.value = it } }
                }
                if (viewModel.currentLessonStudentCount.value == null) {
                    launch { viewModel.getLessonStudentCount(viewModel.user.value?.year)?.let { viewModel.currentLessonStudentCount.value = it } }
                }
                if (viewModel.currentLessonStudentBySlot.isEmpty()) {
                    launch { viewModel.getLessonStudentBySlot(viewModel.user.value?.year)?.let { viewModel.currentLessonStudentBySlot.addAll(it) } }
                }
            }
        }
        if (homeViewModel.isStatsDialogShown) homeViewModel.isStatsDialogLoading = false
    }

    EnhancedAlertDialog(
        visible = homeViewModel.isStatsDialogShown,
        onDismissRequest = { homeViewModel.isStatsDialogShown = false },
        confirmButton = {
            EnhancedButton(
                onClick = {
                    homeViewModel.isStatsDialogShown = false
                },
            ) {
                Text(stringResource(Res.string.action_close))
            }
        },
        dismissButton = {
            EnhancedAnimatedVisibility(!homeViewModel.isStatsDialogLoading) {
                EnhancedOutlinedButton(
                    onClick = {
                        viewModel.viewModelScope.launch {
                            homeViewModel.isStatsDialogLoading = true
                            coroutineScope {
                                launch { viewModel.loadIntervals(refresh = true) }
                                viewModel.loadYears(refresh = true)
                                launch { viewModel.getNoSchoolDates()?.let { viewModel.noSchoolDates.value = it } }
                                launch { viewModel.getDayStudentCount()?.let { viewModel.dayStudentCount.value = it } }
                                launch { viewModel.getLessonStudentCount()?.let { viewModel.lessonStudentCount.value = it } }
                                launch {
                                    viewModel.getLessonStudentBySlot()?.let {
                                        viewModel.lessonStudentBySlot.clear()
                                        viewModel.lessonStudentBySlot.addAll(it)
                                    }
                                }
                                launch { viewModel.getDayStudentCount(viewModel.user.value?.year)?.let { viewModel.currentDayStudentCount.value = it } }
                                launch { viewModel.getLessonStudentCount(viewModel.user.value?.year)?.let { viewModel.currentLessonStudentCount.value = it } }
                                launch {
                                    viewModel.getLessonStudentBySlot(viewModel.user.value?.year)?.let {
                                        viewModel.currentLessonStudentBySlot.clear()
                                        viewModel.currentLessonStudentBySlot.addAll(it)
                                    }
                                }
                            }
                            homeViewModel.isStatsDialogLoading = false
                        }
                    },
                ) {
                    Icon(MaterialSymbols.Rounded.Refresh, stringResource(Res.string.home_stats_refresh))
                }
            }
        },
        icon = { Icon(MaterialSymbols.Rounded.Insights, null) },
        title = { Text(stringResource(Res.string.home_stats_title)) },
        text = {
            val formats = LocalFormats.current
            val dayData = viewModel.dayStudentCount.value
            val lessonData = viewModel.lessonStudentCount.value
            val currentDayData = viewModel.currentDayStudentCount.value
            val currentLessonData = viewModel.currentLessonStudentCount.value

            val currentAverage =
                tryRemember(currentLessonData, currentDayData, formats) {
                    val days = currentDayData?.count?.takeIf { it > 0 } ?: return@tryRemember null
                    val lessons = currentLessonData?.count ?: return@tryRemember null
                    (lessons.toFloat() / days).roundToDecimals(2).let(formats::decimal)
                }
            val currentPresence =
                tryRemember(currentLessonData, currentDayData, formats) {
                    val lessons = currentDayData?.lessonsCount?.toFloatOrNull()?.takeIf { it.isFinite() && it > 0f } ?: return@tryRemember null
                    val absent = currentLessonData?.notPresentCount ?: return@tryRemember null
                    (100 - absent.toFloat() / lessons * 100)
                        .coerceIn(0f, 100f)
                        .roundToDecimals(1)
                        .let(formats::decimal)
                }
            val currentDaysNotPresentWithoutAbsenceCount =
                tryRemember(currentDayData) {
                    currentDayData!!.notPresentCount!! - currentDayData.notPresentWithAbsenceCount!!
                }
            val currentLessonsNotPresentWithoutAbsenceCount =
                tryRemember(currentLessonData) {
                    currentLessonData?.notPresentCount!! - currentLessonData.notPresentWithAbsenceCount!!
                }
            val average =
                tryRemember(lessonData, dayData, formats) {
                    val days = dayData?.count?.takeIf { it > 0 } ?: return@tryRemember null
                    val lessons = lessonData?.count ?: return@tryRemember null
                    (lessons.toFloat() / days).roundToDecimals(2).let(formats::decimal)
                }
            val presence =
                tryRemember(lessonData, dayData, formats) {
                    val lessons = dayData?.lessonsCount?.toFloatOrNull()?.takeIf { it.isFinite() && it > 0f } ?: return@tryRemember null
                    val absent = lessonData?.notPresentCount ?: return@tryRemember null
                    (100 - absent.toFloat() / lessons * 100)
                        .coerceIn(0f, 100f)
                        .roundToDecimals(1)
                        .let(formats::decimal)
                }
            val daysNotPresentWithoutAbsenceCount =
                tryRemember(dayData) {
                    dayData!!.notPresentCount!! - dayData.notPresentWithAbsenceCount!!
                }
            val lessonsNotPresentWithoutAbsenceCount =
                tryRemember(lessonData) {
                    lessonData?.notPresentCount!! - lessonData.notPresentWithAbsenceCount!!
                }
            val today = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone())
            val year = viewModel.user.value?.year
            val noSchoolDates =
                viewModel.noSchoolDates.value
                    .orEmpty()
                    .filter { year != null && it.toString() in year.from..year.to }
            val yearHolidays = remember(noSchoolDates) { holidays(noSchoolDates) }
            EnhancedAnimatedContent(homeViewModel.isStatsDialogLoading) { isLoading ->
                if (isLoading) {
                    ContainedLoadingIndicator(Modifier.padding(100.dp))
                } else {
                    val scrollState = rememberScrollState()
                    Column(Modifier.scrollableEdgeFade(scrollState).verticalScroll(scrollState)) {
                        SelectionContainer {
                            Text(
                                text =
                                    buildAnnotatedString {
                                        val bulletStyle = ParagraphStyle(textIndent = TextIndent(restLine = 0.47.em))
                                        val arrowStyle = ParagraphStyle(textIndent = TextIndent(restLine = 1.14.em))
                                        withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                            append(stringResource(Res.string.home_stats_intervals))
                                        }
                                        viewModel.intervals.forEach { interval ->
                                            val daysRemaining = parseDateOrNull(interval.to)?.let { today.daysUntil(it) }
                                            val name =
                                                semesterRegex.matchEntire(interval.name)?.destructured?.let { [number, yearName] ->
                                                    stringResource(Res.string.home_stats_semester, number, yearName, yearName.replace(" ", ", "))
                                                } ?: interval.name
                                            val from = formateDate(interval.from)
                                            val to = formateDate(interval.to)
                                            val text =
                                                if (interval.to != interval.editableTo) {
                                                    stringResource(Res.string.home_stats_interval_with_deadline, name, from, to, formateDate(interval.editableTo))
                                                } else {
                                                    stringResource(Res.string.home_stats_interval, name, from, to)
                                                }
                                            withStyle(ParagraphStyle()) { append(text) }
                                            if (daysRemaining != null && daysRemaining > 0) {
                                                val daysLeft = pluralStringResource(Res.plurals.home_stats_days_left, daysRemaining, daysRemaining)
                                                withStyle(arrowStyle) { append("➜ $daysLeft") }
                                            }
                                        }
                                        if (year != null) {
                                            yearHolidays.filter { it.name != Res.string.home_holidays_summer }.takeIf { it.isNotEmpty() }?.let { shownHolidays ->
                                                withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                                    append("\n" + stringResource(Res.string.home_stats_holidays))
                                                }
                                                shownHolidays.forEach { holidays ->
                                                    val period =
                                                        stringResource(
                                                            Res.string.home_stats_holidays_period,
                                                            stringResource(holidays.name),
                                                            formats.date(holidays.from),
                                                            formats.date(holidays.to),
                                                        )
                                                    val daysText =
                                                        if (today < holidays.from) {
                                                            today.daysUntil(holidays.from).let { " ➜ " + pluralStringResource(Res.plurals.home_stats_starts_in_days, it, it) }
                                                        } else if (today <= holidays.to) {
                                                            (today.daysUntil(holidays.to) + 1).let { " ➜ " + pluralStringResource(Res.plurals.home_stats_days_left, it, it) }
                                                        } else {
                                                            ""
                                                        }
                                                    withStyle(bulletStyle) { append("• $period$daysText") }
                                                }
                                                noSchoolDates
                                                    .filter { date -> !date.isWeekend() && yearHolidays.none { date in it.from..it.to } }
                                                    .takeIf { it.isNotEmpty() }
                                                    ?.let {
                                                        val freeDays = stringResource(Res.string.home_stats_other_free_days, it.joinToString { date -> formats.date(date) })
                                                        withStyle(ParagraphStyle()) { append(freeDays) }
                                                    }
                                                val schoolDays =
                                                    generateSequence(today) { it.plus(1, DateTimeUnit.DAY) }
                                                        .takeWhile { it.toString() <= year.to }
                                                        .count { isSchoolDay(it, noSchoolDates, listOf(year)) }
                                                val schoolDaysLeft = pluralStringResource(Res.plurals.home_stats_school_days_left, schoolDays, schoolDays)
                                                withStyle(arrowStyle) { append("➜ $schoolDaysLeft") }
                                            }
                                        }
                                        withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                            append("\n" + stringResource(Res.string.home_stats_year_data, "${viewModel.user.value?.year?.name}"))
                                        }
                                        listOf(
                                            stringResource(Res.string.home_stats_school_days, "${currentDayData?.count}"),
                                            stringResource(
                                                Res.string.home_stats_absent_days,
                                                "${currentDayData?.notPresentCount}",
                                                "${currentDayData?.notPresentWithAbsenceCount}",
                                                "$currentDaysNotPresentWithoutAbsenceCount",
                                            ),
                                            stringResource(Res.string.home_stats_lessons, "${currentLessonData?.count}"),
                                            stringResource(
                                                Res.string.home_stats_absent_lessons,
                                                "${currentLessonData?.notPresentCount}",
                                                "${currentLessonData?.notPresentWithAbsenceCount}",
                                                "$currentLessonsNotPresentWithoutAbsenceCount",
                                            ),
                                        ).forEach { withStyle(bulletStyle) { append("• ${it.replace("null", "-")}") } }
                                        val currentAverageText = stringResource(Res.string.home_stats_average, currentAverage ?: "-", currentPresence ?: "-")
                                        withStyle(arrowStyle) {
                                            append("➜ $currentAverageText")
                                        }
                                        withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                            append("\n" + stringResource(Res.string.home_stats_total_data))
                                        }
                                        listOf(
                                            stringResource(Res.string.home_stats_school_days, "${dayData?.count}"),
                                            stringResource(
                                                Res.string.home_stats_absent_days,
                                                "${dayData?.notPresentCount}",
                                                "${dayData?.notPresentWithAbsenceCount}",
                                                "$daysNotPresentWithoutAbsenceCount",
                                            ),
                                            stringResource(Res.string.home_stats_lessons, "${lessonData?.count}"),
                                            stringResource(
                                                Res.string.home_stats_absent_lessons,
                                                "${lessonData?.notPresentCount}",
                                                "${lessonData?.notPresentWithAbsenceCount}",
                                                "$lessonsNotPresentWithoutAbsenceCount",
                                            ),
                                        ).forEach { withStyle(bulletStyle) { append("• ${it.replace("null", "-")}") } }
                                        val averageText = stringResource(Res.string.home_stats_average, average ?: "-", presence ?: "-")
                                        withStyle(arrowStyle) {
                                            append("➜ $averageText")
                                        }
                                        if (viewModel.currentLessonStudentBySlot.isNotEmpty()) {
                                            withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                                append("\n" + stringResource(Res.string.home_stats_attendance_by_lesson, "${viewModel.user.value?.year?.name}"))
                                            }
                                        }
                                    },
                                color = colorScheme.onSurface.copy(0.8f),
                            )
                        }
                        if (viewModel.currentLessonStudentBySlot.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            LessonsBySlotView(viewModel.currentLessonStudentBySlot)
                        }
                        if (viewModel.lessonStudentBySlot.isNotEmpty()) {
                            Spacer(Modifier.height(20.dp))
                            Text(
                                text = stringResource(Res.string.home_stats_attendance_by_lesson_total),
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(10.dp))
                            LessonsBySlotView(viewModel.lessonStudentBySlot)
                        }
                        Spacer(Modifier.height(25.dp))
                        val isDemoAccount = viewModel.isDemoAccount.value
                        val notice = stringResource(if (isDemoAccount) Res.string.home_stats_notice_demo else Res.string.home_stats_notice)
                        val annotatedString =
                            buildAnnotatedString {
                                append(notice)
                                val start = notice.indexOf("beste.schule")
                                if (isDemoAccount && start >= 0) {
                                    addStringAnnotation(tag = "strikethrough_tag", annotation = "thick_line", start = start, end = start + "beste.schule".length)
                                }
                            }
                        var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
                        val strikeThroughColor = colorScheme.onSurfaceVariant
                        Text(
                            text = annotatedString,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .drawBehind {
                                        textLayoutResult?.let { layout ->
                                            annotatedString
                                                .getStringAnnotations("strikethrough_tag", 0, annotatedString.length)
                                                .forEach { annotation ->
                                                    val path = layout.getPathForRange(annotation.start, annotation.end)
                                                    val rect = path.getBounds()
                                                    drawLine(
                                                        color = strikeThroughColor,
                                                        start = Offset(rect.left + 5, rect.center.y),
                                                        end = Offset(rect.right, rect.center.y),
                                                        strokeWidth = 1.5.dp.toPx(),
                                                        cap = StrokeCap.Round,
                                                    )
                                                }
                                        }
                                    },
                            onTextLayout = { textLayoutResult = it },
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        },
    )
}

@Composable
fun LessonsBySlotView(lessonStudentBySlot: List<JournalLessonStudentBySlot>) {
    val formats = LocalFormats.current
    val firstLesson = lessonStudentBySlot.mapNotNull { it.lessonNr?.toIntOrNull() }.minOrNull()?.coerceAtMost(1) ?: 1
    val lastLesson = lessonStudentBySlot.mapNotNull { it.lessonNr?.toIntOrNull() }.maxOrNull() ?: 0
    Row {
        lessonStudentBySlot.groupBy { it.weekday }.forEach { day ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text =
                        day.key
                            ?.takeIf { it in 1..5 }
                            ?.let { formats.shortWeekday(DayOfWeek(it)) }
                            .orEmpty(),
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                val lessonsByNumber = day.value.associateBy { it.lessonNr?.toIntOrNull() }
                for (lessonNumber in firstLesson..lastLesson) {
                    val lesson = lessonsByNumber[lessonNumber]
                    if (lesson == null) {
                        Spacer(Modifier.height(40.dp))
                        continue
                    }
                    val absenceRate =
                        lesson.count?.takeIf { it > 0 }?.let { count ->
                            lesson.presentCount?.let { (1f - it.toFloat() / count).coerceIn(0f, 1f) }
                        } ?: 0f
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 5.dp),
                        colors =
                            CardDefaults.outlinedCardColors(
                                containerColor =
                                    Color.Red.copy(alpha = absenceRate),
                            ),
                        border =
                            BorderStroke(
                                width = 2.dp,
                                color = colorScheme.outline,
                            ),
                    ) {
                        Text(
                            text = "${lesson.presentCount}/${lesson.count}",
                            modifier =
                                Modifier
                                    .padding(horizontal = 2.dp, vertical = 5.dp)
                                    .height(20.dp)
                                    .wrapContentHeight()
                                    .align(Alignment.CenterHorizontally),
                            autoSize = TextAutoSize.StepBased(5.sp, 12.sp),
                            lineHeight = 1.em,
                            softWrap = false,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
