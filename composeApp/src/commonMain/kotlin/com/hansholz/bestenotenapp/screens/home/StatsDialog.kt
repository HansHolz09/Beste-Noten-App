package com.hansholz.bestenotenapp.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock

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
                    viewModel.currentLessonStudentCount.value == null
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
        homeViewModel.isStatsDialogLoading = false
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
                Text("Schließen")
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
                    Icon(MaterialSymbols.Rounded.Refresh, "Statistiken aktualisieren")
                }
            }
        },
        icon = { Icon(MaterialSymbols.Rounded.Insights, null) },
        title = { Text("Jahresinformationen") },
        text = {
            val dayData = viewModel.dayStudentCount.value
            val lessonData = viewModel.lessonStudentCount.value
            val currentDayData = viewModel.currentDayStudentCount.value
            val currentLessonData = viewModel.currentLessonStudentCount.value

            val currentAverage =
                tryRemember(currentLessonData, currentDayData) {
                    val days = currentDayData?.count?.takeIf { it > 0 } ?: return@tryRemember null
                    val lessons = currentLessonData?.count ?: return@tryRemember null
                    (lessons.toFloat() / days).roundToDecimals(2).toString().replace('.', ',')
                }
            val currentPresence =
                tryRemember(currentLessonData, currentDayData) {
                    val lessons = currentDayData?.lessonsCount?.toFloatOrNull()?.takeIf { it.isFinite() && it > 0f } ?: return@tryRemember null
                    val absent = currentLessonData?.notPresentCount ?: return@tryRemember null
                    (100 - absent.toFloat() / lessons * 100)
                        .coerceIn(0f, 100f)
                        .roundToDecimals(1)
                        .toString()
                        .replace('.', ',')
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
                tryRemember(lessonData, dayData) {
                    val days = dayData?.count?.takeIf { it > 0 } ?: return@tryRemember null
                    val lessons = lessonData?.count ?: return@tryRemember null
                    (lessons.toFloat() / days).roundToDecimals(2).toString().replace('.', ',')
                }
            val presence =
                tryRemember(lessonData, dayData) {
                    val lessons = dayData?.lessonsCount?.toFloatOrNull()?.takeIf { it.isFinite() && it > 0f } ?: return@tryRemember null
                    val absent = lessonData?.notPresentCount ?: return@tryRemember null
                    (100 - absent.toFloat() / lessons * 100)
                        .coerceIn(0f, 100f)
                        .roundToDecimals(1)
                        .toString()
                        .replace('.', ',')
                }
            val daysNotPresentWithoutAbsenceCount =
                tryRemember(dayData) {
                    dayData!!.notPresentCount!! - dayData.notPresentWithAbsenceCount!!
                }
            val lessonsNotPresentWithoutAbsenceCount =
                tryRemember(lessonData) {
                    lessonData?.notPresentCount!! - lessonData.notPresentWithAbsenceCount!!
                }
            val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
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
                                            append("Zeiträume:")
                                        }
                                        viewModel.intervals.forEach { interval ->
                                            val daysRemaining = parseDateOrNull(interval.to)?.let { today.daysUntil(it) }
                                            withStyle(ParagraphStyle()) {
                                                append(
                                                    interval.name.let { if (it.regionMatches(2, "HJ", 0, 2)) "${it.take(2)} ${it.substringAfter('.')}" else it } +
                                                        " vom ${formateDate(interval.from)} bis ${formateDate(interval.to)}" +
                                                        (if (interval.to != interval.editableTo) " mit Notenschluss am ${formateDate(interval.editableTo)}" else ""),
                                                )
                                            }
                                            if (daysRemaining != null && daysRemaining > 1) {
                                                withStyle(arrowStyle) { append("➜ noch $daysRemaining Tage") }
                                            }
                                        }
                                        if (year != null) {
                                            yearHolidays.filter { it.name != "Sommerferien" }.takeIf { it.isNotEmpty() }?.let { shownHolidays ->
                                                withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                                    append("\nFerien:")
                                                }
                                                shownHolidays.forEach { holidays ->
                                                    withStyle(bulletStyle) {
                                                        append(
                                                            "• ${holidays.name} vom ${formateDate(holidays.from.toString())} bis ${formateDate(holidays.to.toString())}" +
                                                                if (today < holidays.from) {
                                                                    today.daysUntil(holidays.from).let { " ➜ in $it ${if (it == 1) "Tag" else "Tagen"}" }
                                                                } else if (today <= holidays.to) {
                                                                    (today.daysUntil(holidays.to) + 1).let { " ➜ noch $it ${if (it == 1) "Tag" else "Tage"}" }
                                                                } else {
                                                                    ""
                                                                },
                                                        )
                                                    }
                                                }
                                                noSchoolDates
                                                    .filter { date -> !date.isWeekend() && yearHolidays.none { date in it.from..it.to } }
                                                    .takeIf { it.isNotEmpty() }
                                                    ?.let {
                                                        withStyle(ParagraphStyle()) {
                                                            append(
                                                                "Weitere freie Tage: ${it.joinToString { date ->
                                                                    formateDate(date.toString())
                                                                }}",
                                                            )
                                                        }
                                                    }
                                                withStyle(arrowStyle) {
                                                    append(
                                                        "➜ noch ${
                                                            generateSequence(today) { it.plus(1, DateTimeUnit.DAY) }
                                                                .takeWhile { it.toString() <= year.to }
                                                                .count { isSchoolDay(it, noSchoolDates, listOf(year)) }
                                                        } Schultage bis zum Ende des Schuljahres",
                                                    )
                                                }
                                            }
                                        }
                                        withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                            append("\nDaten zum Schuljahr (${viewModel.user.value?.year?.name}):")
                                        }
                                        listOf(
                                            "Schultage: ${currentDayData?.count}",
                                            "Abwesende Tage: ${currentDayData?.notPresentCount} (davon ${currentDayData?.notPresentWithAbsenceCount} entschuldigt," +
                                                " $currentDaysNotPresentWithoutAbsenceCount nicht)",
                                            "Unterrichtsstunden: ${currentLessonData?.count}",
                                            "Abwesende Stunden: ${currentLessonData?.notPresentCount} (davon ${currentLessonData?.notPresentWithAbsenceCount}" +
                                                " entschuldigt, $currentLessonsNotPresentWithoutAbsenceCount nicht)",
                                        ).forEach { withStyle(bulletStyle) { append("• ${it.replace("null", "–")}") } }
                                        withStyle(arrowStyle) {
                                            append("➜ Durchschnittlich ${currentAverage ?: "–"} Stunden/Tag, ${currentPresence ?: "–"}% Anwesenheit")
                                        }
                                        withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                            append("\nGesamtübersicht:")
                                        }
                                        listOf(
                                            "Schultage: ${dayData?.count}",
                                            "Abwesende Tage: ${dayData?.notPresentCount} (davon ${dayData?.notPresentWithAbsenceCount} entschuldigt," +
                                                " $daysNotPresentWithoutAbsenceCount nicht)",
                                            "Unterrichtsstunden: ${lessonData?.count}",
                                            "Abwesende Stunden: ${lessonData?.notPresentCount} (davon ${lessonData?.notPresentWithAbsenceCount} entschuldigt," +
                                                " $lessonsNotPresentWithoutAbsenceCount nicht)",
                                        ).forEach { withStyle(bulletStyle) { append("• ${it.replace("null", "–")}") } }
                                        withStyle(arrowStyle) {
                                            append("➜ Durchschnittlich ${average ?: "–"} Stunden/Tag, ${presence ?: "–"}% Anwesenheit")
                                        }
                                        if (viewModel.currentLessonStudentBySlot.isNotEmpty()) {
                                            withStyle(SpanStyle(colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                                                append("\nAnwesenheit nach Stunden (${viewModel.user.value?.year?.name}):")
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
                                text = "Anwesenheit nach Stunden (gesamte Zeit):",
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(10.dp))
                            LessonsBySlotView(viewModel.lessonStudentBySlot)
                        }
                        Spacer(Modifier.height(25.dp))
                        val annotatedString =
                            buildAnnotatedString {
                                append("Hinweis: Obwohl diese Daten direkt von ")
                                if (viewModel.isDemoAccount.value) {
                                    pushStringAnnotation(tag = "strikethrough_tag", annotation = "thick_line")
                                    append("beste.schule")
                                    pop()
                                    append(" Demodaten ")
                                } else {
                                    append("beste.schule ")
                                }
                                append("stammen, besteht keine Sicherheit, dass alle Informationen korrekt sind.")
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
    val lastLesson = lessonStudentBySlot.mapNotNull { it.lessonNr?.toIntOrNull() }.maxOrNull() ?: 0
    Row {
        lessonStudentBySlot.groupBy { it.weekday }.forEach { day ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text =
                        when (day.key) {
                            1 -> "Mo"
                            2 -> "Di"
                            3 -> "Mi"
                            4 -> "Do"
                            5 -> "Fr"
                            else -> ""
                        },
                    color = colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                val lessonsByNumber = day.value.associateBy { it.lessonNr?.toIntOrNull() }
                for (lessonNumber in 1..lastLesson) {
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
                        modifier = Modifier.fillMaxWidth().padding(5.dp),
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
                            modifier = Modifier.padding(5.dp).height(20.dp).align(Alignment.CenterHorizontally),
                            fontSize = 12.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
