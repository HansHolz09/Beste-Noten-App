package com.hansholz.bestenotenapp.screens.timetable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.PredictiveBackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_close
import bestenotenapp.composeapp.generated.resources.timetable_absent_due_to
import bestenotenapp.composeapp.generated.resources.timetable_empty_note
import bestenotenapp.composeapp.generated.resources.timetable_group
import bestenotenapp.composeapp.generated.resources.timetable_rooms
import bestenotenapp.composeapp.generated.resources.timetable_status_canceled
import bestenotenapp.composeapp.generated.resources.timetable_status_held
import bestenotenapp.composeapp.generated.resources.timetable_status_open
import bestenotenapp.composeapp.generated.resources.timetable_status_planned
import bestenotenapp.composeapp.generated.resources.timetable_status_unknown
import bestenotenapp.composeapp.generated.resources.timetable_substitution_plan
import bestenotenapp.composeapp.generated.resources.timetable_teachers
import bestenotenapp.composeapp.generated.resources.timetable_unknown
import bestenotenapp.composeapp.generated.resources.timetable_untitled_note
import bestenotenapp.composeapp.generated.resources.unknown_subject
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import com.hansholz.bestenotenapp.api.models.Absence
import com.hansholz.bestenotenapp.api.models.JournalLesson
import com.hansholz.bestenotenapp.api.models.JournalWeek
import com.hansholz.bestenotenapp.components.enhanced.EnhancedContentBlur
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedSharedBounds
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.homework.HomeworkEntry
import com.hansholz.bestenotenapp.homework.HomeworkPlacement
import com.hansholz.bestenotenapp.homework.HomeworkStatus
import com.hansholz.bestenotenapp.main.LocalHomeworkEnabled
import com.hansholz.bestenotenapp.main.LocalShowTeachersWithFirstname
import com.hansholz.bestenotenapp.main.LocalTimetableBlockViewEnabled
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.theme.LocalBlurEnabled
import com.hansholz.bestenotenapp.theme.LocalThemeIsDark
import com.hansholz.bestenotenapp.utils.LocalFormats
import com.hansholz.bestenotenapp.utils.SimpleTime
import com.hansholz.bestenotenapp.utils.TimetableLessonBlock
import com.hansholz.bestenotenapp.utils.createTimetableLessonBlocks
import com.hansholz.bestenotenapp.utils.currentTimeZone
import com.hansholz.bestenotenapp.utils.formateDate
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.parseMarkdown
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun WeekScheduleView(
    viewModel: ViewModel,
    week: JournalWeek?,
    absences: List<Absence>,
    lessonPopupShown: MutableState<Boolean>,
    isCurrentPage: Boolean,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    captureOnly: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val vibrator = rememberEnhancedVibrator()
    val isDark = LocalThemeIsDark.current
    val blurEnabled = LocalBlurEnabled.current
    val showTeachersWithFirstname by LocalShowTeachersWithFirstname.current
    val homeworkEnabled by LocalHomeworkEnabled.current
    val timetableBlockViewEnabled by LocalTimetableBlockViewEnabled.current
    val homeworkRevision = viewModel.homeworkRevision.intValue

    val days = week?.days ?: return

    val preparedDays =
        remember(days, timetableBlockViewEnabled) {
            days.mapIndexedNotNull { dayIndex, day ->
                val date = parseDateOrNull(day.date) ?: return@mapIndexedNotNull null
                val normalizedLessons =
                    day.lessons
                        ?.mapIndexed { lessonIndex, lesson ->
                            val fallbackStart = SimpleTime.parse("07:30").plus(50 * lessonIndex)
                            if (lesson.time?.from == null || lesson.time.to == null) {
                                lesson.copy(
                                    time =
                                        lesson.time?.copy(
                                            from = fallbackStart.toString(),
                                            to = fallbackStart.plus(45).toString(),
                                        ),
                                )
                            } else {
                                lesson
                            }
                        }.orEmpty()

                if (normalizedLessons.isEmpty()) {
                    null
                } else {
                    PreparedScheduleDay(
                        sourceIndex = dayIndex,
                        date = date,
                        lessonBlocks =
                            createTimetableLessonBlocks(
                                normalizedLessons,
                                timetableBlockViewEnabled,
                            ),
                    )
                }
            }
        }

    val allLessons =
        remember(preparedDays) {
            preparedDays.flatMap { day ->
                day.lessonBlocks.flatMap(TimetableLessonBlock::sourceLessons)
            }
        }
    if (allLessons.isEmpty()) return

    val minTimeHour = remember(allLessons) { allLessons.minOf { SimpleTime.parse(it.time?.from ?: "23:59") } }
    val latestLessonEnd = remember(allLessons) { allLessons.maxOf { SimpleTime.parse(it.time?.to ?: "00:00") } }

    var selectedLesson by remember { mutableStateOf<JournalLesson?>(null) }
    var selectedLessonSources by remember { mutableStateOf(emptyList<JournalLesson>()) }
    var selectedDay by remember {
        mutableStateOf(
            Clock.System
                .now()
                .toLocalDateTime(currentTimeZone)
                .date,
        )
    }

    val popupVisible = lessonPopupShown.value && selectedLesson != null
    val popupVisibilityState =
        remember {
            SeekableTransitionState(false)
        }
    val popupTransition = rememberTransition(popupVisibilityState, label = "TimetableLessonPopup")
    var isBackInProgress by remember { mutableStateOf(false) }
    var backProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(popupVisible, isBackInProgress) {
        if (!isBackInProgress) {
            popupVisibilityState.animateTo(popupVisible)
        }
    }
    val animatedScheduleScale =
        animateFloatAsState(
            targetValue = if (popupVisible) 0.985f else 1f,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            label = "TimetablePopupContentScale",
        )

    @Suppress("DEPRECATION")
    PredictiveBackHandler(enabled = isCurrentPage && popupVisible) { progressFlow ->
        var receivedProgress = false
        try {
            popupVisibilityState.snapTo(true)
            progressFlow.collect { event ->
                if (!receivedProgress) {
                    receivedProgress = true
                    isBackInProgress = true
                    backProgress = 0f
                    popupVisibilityState.seekTo(0f, false)
                }
                backProgress = event.progress.coerceIn(0f, 1f) * 0.2f
                popupVisibilityState.seekTo(backProgress, false)
            }

            if (receivedProgress) {
                backProgress = 1f
                lessonPopupShown.value = false
                popupVisibilityState.animateTo(false)
            } else {
                lessonPopupShown.value = false
            }
            isBackInProgress = false
            backProgress = 0f
        } catch (_: CancellationException) {
            withContext(NonCancellable) {
                val initialBackProgress = backProgress
                val rollbackDurationNanos = 160_000_000L
                var startTimeNanos: Long? = null
                do {
                    val frameTimeNanos = withFrameNanos { it }
                    val startTime = startTimeNanos ?: frameTimeNanos.also { startTimeNanos = it }
                    val fraction = ((frameTimeNanos - startTime).toFloat() / rollbackDurationNanos).coerceIn(0f, 1f)
                    val easedFraction = 1f - ((1f - fraction) * (1f - fraction))
                    val rollbackProgress = initialBackProgress * (1f - easedFraction)
                    backProgress = rollbackProgress
                    popupVisibilityState.seekTo(rollbackProgress, false)
                } while (fraction < 1f)
                popupVisibilityState.snapTo(true)
            }
            isBackInProgress = false
            backProgress = 0f
        }
    }

    val animatedBlurRadius =
        animateDpAsState(
            targetValue = if (popupVisible) 10.dp else 0.dp,
            animationSpec = tween(if (popupVisible) 180 else 140),
            label = "TimetablePopupBlurRadius",
        )

    var composedDays by remember { mutableIntStateOf(if (captureOnly) Int.MAX_VALUE else 1) }
    LaunchedEffect(preparedDays.size) {
        while (composedDays < preparedDays.size) {
            withFrameNanos {}
            composedDays++
        }
    }

    SharedTransitionLayout(
        modifier = modifier,
    ) {
        Box(Modifier.fillMaxSize()) {
            EnhancedContentBlur(
                blurRadius = animatedBlurRadius,
                modifier = Modifier.fillMaxHeight(),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .graphicsLayer {
                                val scheduleScale =
                                    if (isBackInProgress) {
                                        0.985f + ((1f - 0.985f) * backProgress)
                                    } else {
                                        animatedScheduleScale.value
                                    }
                                scaleX = scheduleScale
                                scaleY = scheduleScale
                                if (!blurEnabled.value) alpha = 30 * scheduleScale - 29
                            }.verticalScroll(rememberScrollState())
                            .layout { measurable, constraints ->
                                val minHeight =
                                    contentPadding.calculateTopPadding() + contentPadding.calculateBottomPadding() + 74.dp +
                                        0.65.dp * minTimeHour.minutesUntil(latestLessonEnd).toInt()
                                val height = maxOf(constraints.minHeight, minHeight.roundToPx())
                                val placeable = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
                                layout(placeable.width, height) { placeable.place(0, 0) }
                            }.padding(contentPadding)
                            .padding(bottom = 10.dp),
                ) {
                    preparedDays.take(composedDays).forEach { day ->
                        key(day.date) {
                            val currentDate = day.date
                            var homeworkBlockKeys by remember(currentDate, homeworkEnabled) { mutableStateOf(emptySet<String>()) }
                            var homeworkBlockColors by remember(currentDate, homeworkEnabled) { mutableStateOf(emptyMap<String, List<Pair<Int?, Boolean>>>()) }
                            var doneHomeworkBlockKeys by remember(currentDate, homeworkEnabled) { mutableStateOf(emptySet<String>()) }
                            LaunchedEffect(currentDate, homeworkEnabled, day.lessonBlocks, homeworkRevision) {
                                val blockKeys = mutableSetOf<String>()
                                val doneBlockKeys = mutableSetOf<String>()
                                val blockColors = mutableMapOf<String, List<Pair<Int?, Boolean>>>()
                                if (homeworkEnabled) {
                                    day.lessonBlocks.forEach { block ->
                                        val entries =
                                            block.sourceLessons.flatMap { lesson ->
                                                val lessonId = lesson.homeworkLessonId() ?: return@flatMap emptyList()
                                                viewModel
                                                    .getHomeworkForLesson(lessonId, currentDate)
                                                    .filter { it.belongsToCurrentLessonSubject(lesson) }
                                            }
                                        if (entries.isNotEmpty()) {
                                            blockKeys += block.stableKey
                                            blockColors[block.stableKey] = entries.distinctBy { it.localId }.map { it.color to (it.status == HomeworkStatus.DONE) }
                                            if (entries.all { it.status == HomeworkStatus.DONE }) doneBlockKeys += block.stableKey
                                        }
                                    }
                                }
                                homeworkBlockColors = blockColors
                                homeworkBlockKeys = blockKeys
                                doneHomeworkBlockKeys = doneBlockKeys
                            }
                            Column(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                DayHeader(
                                    date = currentDate,
                                    viewModel = viewModel,
                                    notes = remember(days, day) { days[day.sourceIndex].notes?.filter { it.description != null } },
                                    captureOnly = captureOnly,
                                )
                                DailyScheduleLayout(
                                    lessonBlocks = day.lessonBlocks,
                                    absences = absences,
                                    date = currentDate,
                                    modifier = Modifier.fillMaxHeight(),
                                    captureOnly = captureOnly,
                                    minTime = minTimeHour,
                                    maxTime = latestLessonEnd,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    selectedLesson = selectedLesson,
                                    popupTransition = popupTransition,
                                    homeworkBlockKeys = homeworkBlockKeys,
                                    homeworkBlockColors = homeworkBlockColors,
                                    doneHomeworkBlockKeys = doneHomeworkBlockKeys,
                                ) { block ->
                                    if (enabled) {
                                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                        selectedLesson = block.lesson
                                        selectedLessonSources = block.sourceLessons
                                        selectedDay = currentDate
                                        scope.launch {
                                            withFrameNanos {}
                                            lessonPopupShown.value = true
                                        }
                                    }
                                }
                            }
                        }
                    }
                    repeat(preparedDays.size - composedDays) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            popupTransition.AnimatedVisibility(
                visible = { it },
                modifier =
                    Modifier
                        .fillMaxSize()
                        .then(
                            if (lessonPopupShown.value) {
                                Modifier.clickable(null, null) {
                                    lessonPopupShown.value = false
                                    vibrator.enhancedVibrateN(EnhancedVibrations.QUICK_FALL)
                                }
                            } else {
                                Modifier
                            },
                        ),
                enter = fadeIn(animationSpec = tween(120)),
                exit = fadeOut(animationSpec = tween(100)),
            ) {
                val lessonAbsences =
                    absences.filter { absence ->
                        val from = parseDateOrNull(absence.from) ?: return@filter false
                        val to = parseDateOrNull(absence.to) ?: return@filter false
                        selectedDay in from..to &&
                            selectedLessonSources.any {
                                (from < selectedDay || SimpleTime.parse(absence.from.takeLast(8)) <= SimpleTime.parse(it.time?.from ?: "00:00")) &&
                                    (to > selectedDay || SimpleTime.parse(absence.to.takeLast(8)) >= SimpleTime.parse(it.time?.to ?: "23:59"))
                            }
                    }
                Box(
                    Modifier.fillMaxSize(),
                ) {
                    OutlinedCard(
                        modifier =
                            Modifier
                                .animateContentSize()
                                .verticalScroll(rememberScrollState())
                                .widthIn(max = 350.dp)
                                .align(Alignment.Center)
                                .padding(contentPadding)
                                .padding(10.dp)
                                .enhancedSharedBounds(
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    sharedContentState = rememberSharedContentState(selectedLesson ?: ""),
                                    animatedVisibilityScope = this@AnimatedVisibility,
                                    boundsTransform = { _, _ ->
                                        spring(0.65f, Spring.StiffnessMediumLow)
                                    },
                                    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit),
                                ).clickable(null, null) {},
                        shape = RoundedCornerShape(24.dp),
                        colors =
                            CardDefaults.outlinedCardColors(
                                containerColor =
                                    when (selectedLesson?.status) {
                                        "hold" -> if (isDark) Color(48, 99, 57) else Color(226, 251, 232)
                                        "canceled" -> colorScheme.errorContainer
                                        "initial" -> if (isDark) Color.DarkGray else Color.LightGray
                                        "planned" -> if (isDark) Color(38, 63, 168) else Color(160, 182, 238)
                                        else -> colorScheme.surface
                                    }.copy(if (blurEnabled.value) 0.9f else 1f),
                            ),
                        border = BorderStroke(2.dp, colorScheme.outline),
                    ) {
                        Box(Modifier.fillMaxWidth()) {
                            EnhancedIconButton(
                                onClick = {
                                    lessonPopupShown.value = false
                                },
                                modifier = Modifier.padding(start = 2.dp, top = 2.dp),
                                isExpressive = false,
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Close,
                                    contentDescription = stringResource(Res.string.action_close),
                                )
                            }
                            Text(
                                text = selectedLesson?.subject?.localId ?: "?",
                                modifier = Modifier.align(Alignment.Center).skipToLookaheadSize(),
                                color =
                                    if (lessonAbsences.isNotEmpty()) {
                                        colorScheme.error
                                    } else {
                                        Color.Unspecified
                                    },
                                style = typography.headlineLarge,
                            )
                        }
                        HorizontalDivider(thickness = 2.dp, color = colorScheme.outline)
                        val unknownText = stringResource(Res.string.timetable_unknown)
                        ListItem(
                            overlineContent = {
                                Text(
                                    text =
                                        "${LocalFormats.current.weekday(selectedDay.dayOfWeek)}, ${formateDate(selectedDay.toString())}\n" +
                                            lessonNumberText(selectedLesson?.nr ?: "?") +
                                            if (selectedLesson?.time?.from != null) {
                                                " (${selectedLesson?.time?.from} - ${selectedLesson?.time?.to})"
                                            } else {
                                                ""
                                            },
                                )
                            },
                            supportingContent = {
                                Text(
                                    stringResource(
                                        when (selectedLesson?.status) {
                                            "hold" -> Res.string.timetable_status_held
                                            "canceled" -> Res.string.timetable_status_canceled
                                            "initial" -> Res.string.timetable_status_open
                                            "planned" -> Res.string.timetable_status_planned
                                            else -> Res.string.timetable_status_unknown
                                        },
                                    ),
                                )
                            },
                            modifier = Modifier.skipToLookaheadSize(),
                            colors = ListItemDefaults.colors(colorScheme.surfaceContainer.copy(0.5f)),
                        ) {
                            Text(
                                text = selectedLesson?.subject?.name ?: stringResource(Res.string.unknown_subject),
                                style = typography.headlineSmall,
                            )
                        }
                        HorizontalDivider(thickness = 2.dp, color = colorScheme.outline)
                        ListItem(
                            overlineContent = { Text(stringResource(Res.string.timetable_group)) },
                            modifier = Modifier.skipToLookaheadSize(),
                            colors = ListItemDefaults.colors(colorScheme.surfaceContainer.copy(0.5f)),
                        ) { Text(selectedLesson?.group?.name?.ifEmpty { unknownText } ?: unknownText) }
                        HorizontalDivider(thickness = 2.dp, color = colorScheme.outline)
                        ListItem(
                            overlineContent = { Text(stringResource(Res.string.timetable_teachers)) },
                            modifier = Modifier.skipToLookaheadSize(),
                            colors = ListItemDefaults.colors(colorScheme.surfaceContainer.copy(0.5f)),
                        ) {
                            Text(
                                selectedLesson
                                    ?.teachers
                                    ?.joinToString {
                                        listOfNotNull(if (showTeachersWithFirstname) it.forename else it.forename?.take(1)?.plus("."), it.name).joinToString(" ")
                                    }?.ifEmpty { unknownText }
                                    ?: unknownText,
                            )
                        }
                        HorizontalDivider(thickness = 2.dp, color = colorScheme.outline)
                        ListItem(
                            overlineContent = { Text(stringResource(Res.string.timetable_rooms)) },
                            modifier = Modifier.skipToLookaheadSize(),
                            colors = ListItemDefaults.colors(colorScheme.surfaceContainer.copy(0.5f)),
                        ) { Text(selectedLesson?.rooms?.joinToString { it.localId }?.ifEmpty { unknownText } ?: unknownText) }
                        selectedLesson?.notes?.forEach { note ->
                            HorizontalDivider(thickness = 2.dp, color = colorScheme.outline)
                            ListItem(
                                overlineContent = {
                                    Text(
                                        note.type?.name?.replace("Substitution Plan", stringResource(Res.string.timetable_substitution_plan))
                                            ?: stringResource(Res.string.timetable_untitled_note),
                                    )
                                },
                                trailingContent = {
                                    note.type?.color?.let {
                                        Box(
                                            Modifier.size(15.dp).clip(CircleShape).background(
                                                Color(
                                                    it.removePrefix("#").toLong(16) or 0x00000000FF000000,
                                                ),
                                            ),
                                        )
                                    }
                                },
                                modifier = Modifier.skipToLookaheadSize(),
                                colors = ListItemDefaults.colors(colorScheme.surfaceContainer.copy(0.5f)),
                            ) { Text(note.description?.parseMarkdown() ?: AnnotatedString(stringResource(Res.string.timetable_empty_note))) }
                        }
                        if (homeworkEnabled) {
                            selectedLesson?.let { lesson ->
                                LessonHomeworkSection(
                                    viewModel = viewModel,
                                    lesson = lesson,
                                    sourceLessons = selectedLessonSources,
                                    selectedDay = selectedDay,
                                )
                            }
                        }
                        lessonAbsences.forEach { absence ->
                            val dialogShown = remember { mutableStateOf(false) }
                            HorizontalDivider(thickness = 2.dp, color = colorScheme.outline)
                            ListItem(
                                overlineContent = { Text(stringResource(Res.string.timetable_absent_due_to)) },
                                modifier =
                                    Modifier
                                        .clickable(viewModel.isAbsenceInfoAvailable.value) {
                                            dialogShown.value = true
                                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                        }.skipToLookaheadSize(),
                                colors = ListItemDefaults.colors(colorScheme.surfaceContainer.copy(0.5f)),
                            ) { Text(absence.type.name, color = colorScheme.error) }
                            AbsenceInfoDialog(dialogShown, absence)
                        }
                    }
                }
            }
        }
    }
}

private data class PreparedScheduleDay(
    val sourceIndex: Int,
    val date: LocalDate,
    val lessonBlocks: List<TimetableLessonBlock>,
)

fun HomeworkEntry.belongsToCurrentLessonSubject(lesson: JournalLesson): Boolean {
    if (placement != HomeworkPlacement.LESSON) return false
    val currentSubjectId = lesson.subject?.id?.toString()
    val currentSubjectName = lesson.subject?.name
    if (subjectId != null && currentSubjectId != null) {
        return subjectId == currentSubjectId
    }
    if (subjectName != null && currentSubjectName != null) {
        return subjectName == currentSubjectName
    }
    return true
}
