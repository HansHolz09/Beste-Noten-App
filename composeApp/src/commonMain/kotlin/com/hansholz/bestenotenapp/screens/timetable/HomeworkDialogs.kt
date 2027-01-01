package com.hansholz.bestenotenapp.screens.timetable

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_apply
import bestenotenapp.composeapp.generated.resources.action_cancel
import bestenotenapp.composeapp.generated.resources.action_continue
import bestenotenapp.composeapp.generated.resources.action_done
import bestenotenapp.composeapp.generated.resources.action_save
import bestenotenapp.composeapp.generated.resources.homework_add_another_reminder
import bestenotenapp.composeapp.generated.resources.homework_add_entry
import bestenotenapp.composeapp.generated.resources.homework_add_reminder
import bestenotenapp.composeapp.generated.resources.homework_add_type
import bestenotenapp.composeapp.generated.resources.homework_date
import bestenotenapp.composeapp.generated.resources.homework_delete_entry
import bestenotenapp.composeapp.generated.resources.homework_delete_type
import bestenotenapp.composeapp.generated.resources.homework_description
import bestenotenapp.composeapp.generated.resources.homework_done
import bestenotenapp.composeapp.generated.resources.homework_edit_entry
import bestenotenapp.composeapp.generated.resources.homework_edit_types
import bestenotenapp.composeapp.generated.resources.homework_mark_done
import bestenotenapp.composeapp.generated.resources.homework_mark_not_done
import bestenotenapp.composeapp.generated.resources.homework_move
import bestenotenapp.composeapp.generated.resources.homework_move_entry
import bestenotenapp.composeapp.generated.resources.homework_move_removes_reminders
import bestenotenapp.composeapp.generated.resources.homework_new_type
import bestenotenapp.composeapp.generated.resources.homework_next_lesson
import bestenotenapp.composeapp.generated.resources.homework_next_lesson_not_found
import bestenotenapp.composeapp.generated.resources.homework_next_lesson_searching
import bestenotenapp.composeapp.generated.resources.homework_next_lesson_unknown_subject
import bestenotenapp.composeapp.generated.resources.homework_reminder
import bestenotenapp.composeapp.generated.resources.homework_reminder_error_past
import bestenotenapp.composeapp.generated.resources.homework_reminder_error_same_day
import bestenotenapp.composeapp.generated.resources.homework_reminder_error_too_early
import bestenotenapp.composeapp.generated.resources.homework_remove_reminder
import bestenotenapp.composeapp.generated.resources.homework_select_date
import bestenotenapp.composeapp.generated.resources.homework_select_time
import bestenotenapp.composeapp.generated.resources.homework_title
import bestenotenapp.composeapp.generated.resources.homework_untitled_note
import bestenotenapp.composeapp.generated.resources.homework_whole_day
import bestenotenapp.composeapp.generated.resources.homework_whole_day_description
import bestenotenapp.composeapp.generated.resources.unknown_subject
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Add
import com.composables.icons.materialsymbols.rounded.Add_task
import com.composables.icons.materialsymbols.rounded.Close
import com.composables.icons.materialsymbols.rounded.Delete
import com.composables.icons.materialsymbols.rounded.Done
import com.composables.icons.materialsymbols.rounded.Drag_indicator
import com.composables.icons.materialsymbols.rounded.Edit_note
import com.composables.icons.materialsymbols.rounded.Event_repeat
import com.composables.icons.materialsymbols.rounded.Move_down
import com.composables.icons.materialsymbols.rounded.News
import com.composables.icons.materialsymbols.rounded.Schedule
import com.composables.icons.materialsymbols.rounded.Task_alt
import com.composables.icons.materialsymbols.rounded.Today
import com.hansholz.bestenotenapp.api.models.JournalLesson
import com.hansholz.bestenotenapp.components.AdaptiveColorPicker
import com.hansholz.bestenotenapp.components.AdaptiveDatePicker
import com.hansholz.bestenotenapp.components.AdaptiveTimePicker
import com.hansholz.bestenotenapp.components.PreferenceItem
import com.hansholz.bestenotenapp.components.PreferencePosition
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedFilterChip
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedTextField
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.scrollableEdgeFade
import com.hansholz.bestenotenapp.homework.HomeworkEntry
import com.hansholz.bestenotenapp.homework.HomeworkPlacement
import com.hansholz.bestenotenapp.homework.HomeworkSource
import com.hansholz.bestenotenapp.homework.HomeworkStatus
import com.hansholz.bestenotenapp.homework.HomeworkType
import com.hansholz.bestenotenapp.homework.MAX_HOMEWORK_REMINDERS
import com.hansholz.bestenotenapp.homework.displayTitle
import com.hansholz.bestenotenapp.homework.hasTypeAsTitle
import com.hansholz.bestenotenapp.homework.newHomeworkId
import com.hansholz.bestenotenapp.homework.reminders
import com.hansholz.bestenotenapp.main.LocalHomeworkGoogleSyncEnabled
import com.hansholz.bestenotenapp.main.LocalHomeworkTypeColors
import com.hansholz.bestenotenapp.main.LocalHomeworkTypes
import com.hansholz.bestenotenapp.main.LocalNativeAlignmentHaptic
import com.hansholz.bestenotenapp.main.LocalPrewarmNativeDateTimePickers
import com.hansholz.bestenotenapp.main.LocalShowOnlyRelevantData
import com.hansholz.bestenotenapp.main.LocalTimetableBlockViewEnabled
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import com.hansholz.bestenotenapp.utils.LocalFormats
import com.hansholz.bestenotenapp.utils.TimetableLessonBlock
import com.hansholz.bestenotenapp.utils.createTimetableLessonBlocks
import com.hansholz.bestenotenapp.utils.currentTimeZone
import com.hansholz.bestenotenapp.utils.formateDate
import com.hansholz.bestenotenapp.utils.resolve
import com.hansholz.bestenotenapp.utils.withRelevantLessons
import com.materialkolor.ktx.contrastRatio
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

fun LazyListScope.homeworkItems(
    homework: List<HomeworkEntry>,
    onEdit: (HomeworkEntry) -> Unit,
    onDone: (HomeworkEntry) -> Unit,
    enabled: Boolean = true,
    loadingId: String? = null,
    followingItems: Int = 0,
) {
    itemsIndexed(homework) { index, entry ->
        val done = entry.status == HomeworkStatus.DONE
        PreferenceItem(
            title = entry.displayTitle.resolve(),
            subtitle =
                listOfNotNull(
                    buildList {
                        if (!entry.hasTypeAsTitle) add(entry.type.label.resolve())
                        if (done) add(stringResource(Res.string.homework_done))
                        entry.reminders.forEach { add(it.formatReminder()) }
                    }.joinToString(" · ").ifEmpty { null },
                    entry.description,
                ).joinToString("\n").ifEmpty { null },
            icon = MaterialSymbols.Rounded.News,
            iconTint = entry.color?.let { Color(it) } ?: colorScheme.error,
            enabled = enabled,
            onClick = { onEdit(entry) },
            modifier = Modifier.alpha(if (done) 0.5f else 1f),
            titleMaxLines = 4,
            position =
                when {
                    homework.size + followingItems <= 1 -> PreferencePosition.Single
                    index == 0 -> PreferencePosition.Top
                    index == homework.size + followingItems - 1 -> PreferencePosition.Bottom
                    else -> PreferencePosition.Middle
                },
            backgroundColor = colorScheme.surfaceContainerLow,
        ) {
            Box(contentAlignment = Alignment.Center) {
                EnhancedIconButton(
                    onClick = { onDone(entry) },
                    enabled = enabled,
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Done,
                        contentDescription = stringResource(if (done) Res.string.homework_mark_not_done else Res.string.homework_mark_done),
                        tint = if (done) colorScheme.primary else colorScheme.onSurfaceVariant,
                    )
                }
                if (loadingId == entry.localId) {
                    CircularWavyProgressIndicator(Modifier.size(32.dp))
                }
            }
        }
    }
}

@Composable
fun HomeworkEditorDialog(
    viewModel: ViewModel,
    visible: MutableState<Boolean>,
    initialEntry: HomeworkEntry?,
    dueDate: LocalDate,
    createEntry: (String, String?, HomeworkType) -> HomeworkEntry,
    onSave: suspend (HomeworkEntry) -> Unit,
    onDelete: (suspend (HomeworkEntry) -> Unit)? = null,
) = kSafeProviderCompose {
    var isUsed by remember { mutableStateOf(false) }
    if (visible.value) isUsed = true
    if (!isUsed) return@kSafeProviderCompose

    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val descriptionFocusRequester = remember { FocusRequester() }
    var titleFocused by remember { mutableStateOf(false) }
    var descriptionFocused by remember { mutableStateOf(false) }

    val openingCounter = remember { intArrayOf(0) }
    val opening = remember(visible.value) { if (visible.value) ++openingCounter[0] else openingCounter[0] }
    val titleState = remember(initialEntry, opening) { TextFieldState(initialEntry?.takeUnless { it.hasTypeAsTitle }?.title.orEmpty()) }
    val descriptionState = remember(initialEntry, opening) { TextFieldState(initialEntry?.description.orEmpty()) }
    val homeworkTypeColorsState = LocalHomeworkTypeColors.current
    val homeworkTypesState = LocalHomeworkTypes.current
    val homeworkTypes = homeworkTypesState.value
    var type by remember(initialEntry, opening) { mutableStateOf(initialEntry?.type ?: homeworkTypes.firstOrNull() ?: HomeworkType.HOMEWORK) }
    val defaultTitle = if (type == HomeworkType.NOTE) stringResource(Res.string.homework_untitled_note) else type.label.resolve()
    val typeColorOf = { option: HomeworkType ->
        homeworkTypeColorsState.value[option.value] ?: initialEntry?.color?.takeIf { initialEntry.type == option }
    }
    var typeEditorVisible by remember(visible.value) { mutableStateOf(false) }
    val reminders =
        remember(initialEntry, opening) {
            mutableStateListOf(*Array(MAX_HOMEWORK_REMINDERS) { initialEntry?.reminders?.getOrNull(it) })
        }
    var selectedReminderIndex by remember(initialEntry, opening) { mutableIntStateOf(0) }
    var selectedReminderDate by remember(initialEntry, opening) { mutableStateOf<LocalDate?>(null) }
    var datePickerVisible by remember(visible.value) { mutableStateOf(false) }
    var timePickerVisible by remember(visible.value) { mutableStateOf(false) }
    val moveDialogVisible = remember(visible.value) { mutableStateOf(false) }
    val prewarmNativeDateTimePickers = LocalPrewarmNativeDateTimePickers.current
    LaunchedEffect(visible.value) {
        if (visible.value) {
            repeat(2) {
                delay(500.milliseconds)
                prewarmNativeDateTimePickers(false)
            }
        }
    }
    var saving by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    val busy = saving || deleting
    val reminderError =
        reminders.filterNotNull().firstNotNullOfOrNull {
            val timeZone = currentTimeZone
            val minutesBefore =
                (
                    LocalDateTime(dueDate, LocalTime(0, 0)).toInstant(timeZone, TransitionHandler.USE_OFFSET_BEFORE) -
                        it.toInstant(timeZone, TransitionHandler.USE_OFFSET_BEFORE)
                ).inWholeMinutes
            when {
                minutesBefore < 0 -> Res.string.homework_reminder_error_same_day
                it !in initialEntry?.reminders.orEmpty() && it <= Clock.System.now().toLocalDateTime(timeZone) -> Res.string.homework_reminder_error_past
                minutesBefore !in 0..40_320L -> Res.string.homework_reminder_error_too_early
                else -> null
            }
        }

    fun editedEntry(): HomeworkEntry {
        val title =
            titleState.text
                .trim()
                .ifEmpty { defaultTitle }
                .toString()
        val description =
            descriptionState.text
                .trim()
                .ifBlank { null }
                ?.toString()
        val savedReminders = reminders.filterNotNull().distinct().sorted()
        return (initialEntry?.copy(title = title, description = description, type = type) ?: createEntry(title, description, type)).copy(
            color = typeColorOf(type),
            reminderAt = savedReminders.firstOrNull(),
            additionalReminders = savedReminders.drop(1),
        )
    }

    EnhancedAlertDialog(
        visible = visible.value,
        onDismissRequest = {
            if (titleFocused || descriptionFocused) {
                focusRequester.requestFocus()
                keyboardController?.hide()
            } else if (!busy) {
                visible.value = false
            }
        },
        icon = { Icon(if (initialEntry == null) MaterialSymbols.Rounded.Add_task else MaterialSymbols.Rounded.Task_alt, null) },
        title = { Text(stringResource(if (initialEntry == null) Res.string.homework_add_entry else Res.string.homework_edit_entry)) },
        text = {
            val editorScrollState = rememberScrollState()
            Column(
                modifier =
                    Modifier
                        .scrollableEdgeFade(editorScrollState)
                        .verticalScroll(editorScrollState)
                        .focusRequester(focusRequester)
                        .focusable(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                EnhancedTextField(
                    state = titleState,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .onFocusChanged { titleFocused = it.isFocused },
                    labelPosition = TextFieldLabelPosition.Cutout(isAlwaysMinimized = true),
                    label = { Text(stringResource(Res.string.homework_title)) },
                    placeholder = { Text(type.label.resolve()) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                    onKeyboardAction = { descriptionFocusRequester.requestFocus() },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    enabled = !busy,
                )
                EnhancedTextField(
                    state = descriptionState,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .focusRequester(descriptionFocusRequester)
                            .onFocusChanged { descriptionFocused = it.isFocused },
                    label = { Text(stringResource(Res.string.homework_description)) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 2),
                    enabled = !busy,
                )
                val typeScrollState = rememberScrollState()
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .scrollableEdgeFade(typeScrollState, Orientation.Horizontal)
                            .horizontalScroll(typeScrollState),
                ) {
                    val displayedTypes = if (type in homeworkTypes) homeworkTypes else listOf(type) + homeworkTypes
                    displayedTypes.forEach { option ->
                        val selected = type == option
                        val typeColor = typeColorOf(option)?.let { Color(it) } ?: colorScheme.error
                        EnhancedFilterChip(
                            selected = selected,
                            onClick = { type = option },
                            label = { Text(option.label.resolve(), Modifier.widthIn(max = 200.dp), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            enabled = !busy,
                            colors =
                                FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = typeColor,
                                    selectedLabelColor = if (typeColor.contrastRatio(Color.White) >= typeColor.contrastRatio(Color.Black)) Color.White else Color.Black,
                                ),
                            border =
                                FilterChipDefaults.filterChipBorder(
                                    enabled = !busy,
                                    selected = selected,
                                    borderColor = typeColor,
                                ),
                        )
                    }
                    EnhancedIconButton(
                        onClick = {
                            focusRequester.requestFocus()
                            keyboardController?.hide()
                            typeEditorVisible = true
                        },
                        enabled = !busy,
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Edit_note,
                            contentDescription = stringResource(Res.string.homework_edit_types),
                        )
                    }
                }
                if (LocalHomeworkGoogleSyncEnabled.current.value) {
                    Column {
                        reminders.forEachIndexed { index, reminder ->
                            EnhancedAnimatedContent(reminder) { reminder ->
                                if (reminder == null) {
                                    Spacer(Modifier.fillMaxWidth())
                                } else {
                                    Row {
                                        EnhancedOutlinedButton(
                                            onClick = {
                                                focusRequester.requestFocus()
                                                keyboardController?.hide()
                                                selectedReminderIndex = index
                                                datePickerVisible = true
                                            },
                                            enabled = !busy,
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text(reminder.formatReminder(), Modifier.padding(start = 8.dp))
                                        }
                                        EnhancedOutlinedButton(
                                            onClick = { reminders[index] = null },
                                            modifier = Modifier.padding(start = 5.dp),
                                            enabled = !busy,
                                        ) {
                                            Icon(
                                                imageVector = MaterialSymbols.Rounded.Close,
                                                contentDescription = stringResource(Res.string.homework_remove_reminder),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        EnhancedAnimatedVisibility(null in reminders) {
                            EnhancedOutlinedButton(
                                onClick = {
                                    focusRequester.requestFocus()
                                    keyboardController?.hide()
                                    selectedReminderIndex = reminders.indexOf(null)
                                    datePickerVisible = true
                                },
                                enabled = !busy && null in reminders,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                EnhancedAnimatedContent(reminders.any { it != null }) {
                                    Text(stringResource(if (it) Res.string.homework_add_another_reminder else Res.string.homework_add_reminder))
                                }
                            }
                        }
                    }
                    EnhancedAnimatedContent(reminderError) { reminderError ->
                        reminderError?.let {
                            Text(stringResource(it), color = colorScheme.error, style = typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Box(contentAlignment = Alignment.Center) {
                EnhancedButton(
                    onClick = {
                        focusRequester.requestFocus()
                        keyboardController?.hide()
                        if (saving || !visible.value) return@EnhancedButton
                        saving = true
                        scope.launch {
                            try {
                                onSave(editedEntry())
                                visible.value = false
                            } finally {
                                saving = false
                            }
                        }
                    },
                    enabled = !busy && reminderError == null,
                ) {
                    Text(stringResource(Res.string.action_save))
                }
                EnhancedAnimatedVisibility(saving) {
                    CircularWavyProgressIndicator(Modifier.size(32.dp))
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (initialEntry != null && onDelete != null) {
                    Box(contentAlignment = Alignment.Center) {
                        EnhancedOutlinedButton(
                            onClick = {
                                focusRequester.requestFocus()
                                keyboardController?.hide()
                                scope.launch {
                                    deleting = true
                                    try {
                                        onDelete(initialEntry)
                                        visible.value = false
                                    } finally {
                                        deleting = false
                                    }
                                }
                            },
                            enabled = !busy,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.error),
                            border = BorderStroke(1.dp, colorScheme.onErrorContainer),
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.Delete,
                                contentDescription = stringResource(Res.string.homework_delete_entry),
                            )
                        }
                        this@Row.EnhancedAnimatedVisibility(deleting) {
                            CircularWavyProgressIndicator(Modifier.size(32.dp))
                        }
                    }
                }
                if (initialEntry != null) {
                    EnhancedOutlinedButton(
                        onClick = {
                            focusRequester.requestFocus()
                            keyboardController?.hide()
                            moveDialogVisible.value = true
                        },
                        enabled = !busy,
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Move_down,
                            contentDescription = stringResource(Res.string.homework_move_entry),
                        )
                    }
                }
                EnhancedOutlinedButton(
                    onClick = {
                        focusRequester.requestFocus()
                        keyboardController?.hide()
                        visible.value = false
                    },
                    enabled = !busy,
                ) {
                    Text(stringResource(Res.string.action_cancel))
                }
            }
        },
    )

    HomeworkDatePickerDialog(
        visible = datePickerVisible,
        initialDate = reminders[selectedReminderIndex]?.date ?: dueDate.minus(DatePeriod(days = 1)),
        confirmText = stringResource(Res.string.action_continue),
        onDismissRequest = { datePickerVisible = false },
        onConfirm = {
            selectedReminderDate = it
            datePickerVisible = false
            timePickerVisible = true
        },
    )

    val initialTime = reminders[selectedReminderIndex]?.time ?: LocalTime(18, 0)
    val timePickerState =
        key(initialTime) {
            rememberTimePickerState(
                initialHour = initialTime.hour,
                initialMinute = initialTime.minute,
                is24Hour = true,
            )
        }
    EnhancedAlertDialog(
        visible = timePickerVisible,
        withBlur = false,
        onDismissRequest = { timePickerVisible = false },
        title = { Text(stringResource(Res.string.homework_select_time)) },
        confirmButton = {
            EnhancedButton(
                onClick = {
                    selectedReminderDate?.let {
                        reminders[selectedReminderIndex] = LocalDateTime(it, LocalTime(timePickerState.hour, timePickerState.minute))
                    }
                    timePickerVisible = false
                },
            ) {
                Text(stringResource(Res.string.action_apply))
            }
        },
        dismissButton = {
            EnhancedOutlinedButton(onClick = { timePickerVisible = false }) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
        text = {
            AdaptiveTimePicker(
                hour = timePickerState.hour,
                minute = timePickerState.minute,
                onTimeChanged = { hour, minute ->
                    timePickerState.hour = hour
                    timePickerState.minute = minute
                },
                modifier = Modifier.requiredHeight(216.dp).widthIn(max = 400.dp).fillMaxWidth(),
            ) {
                TimePicker(state = timePickerState)
            }
        },
    )

    HomeworkTypeEditorDialog(
        visible = typeEditorVisible,
        types = homeworkTypes,
        colors = homeworkTypeColorsState.value,
        onDismissRequest = { typeEditorVisible = false },
        onSave = { updatedTypes, updatedColors ->
            homeworkTypesState.value = updatedTypes
            put("homeworkTypes", updatedTypes.map(HomeworkType::value))
            homeworkTypeColorsState.value = updatedColors
            put("homeworkTypeColors", updatedColors)
            typeEditorVisible = false
        },
    )

    if (initialEntry != null) {
        HomeworkMoveDialog(
            visible = moveDialogVisible,
            editedEntry = ::editedEntry,
            viewModel = viewModel,
            onMoved = { visible.value = false },
        )
    }
}

@Composable
private fun HomeworkDatePickerDialog(
    visible: Boolean,
    initialDate: LocalDate,
    confirmText: String,
    onDismissRequest: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
    isLoading: Boolean = false,
    isSelectableDate: ((Long) -> Boolean)? = null,
) {
    val datePickerState =
        key(initialDate) {
            rememberDatePickerState(
                initialSelectedDateMillis = initialDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
                selectableDates =
                    isSelectableDate?.let {
                        object : SelectableDates {
                            override fun isSelectableDate(utcTimeMillis: Long) = it(utcTimeMillis)
                        }
                    } ?: DatePickerDefaults.AllDates,
            )
        }
    EnhancedAlertDialog(
        visible = visible,
        withBlur = false,
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(Res.string.homework_select_date)) },
        confirmButton = {
            EnhancedButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let {
                        onConfirm(Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC).date)
                    }
                },
                enabled = datePickerState.selectedDateMillis != null,
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            EnhancedOutlinedButton(onClick = onDismissRequest) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
        text = {
            Box(Modifier.verticalScroll(rememberScrollState())) {
                AdaptiveDatePicker(
                    selectedDateMillis = datePickerState.selectedDateMillis,
                    onSelectedDateChanged = { datePickerState.selectedDateMillis = it },
                    modifier = Modifier.requiredHeight(370.dp).widthIn(max = 400.dp).fillMaxWidth(),
                    isSelectableDate = isSelectableDate,
                    isLoading = isLoading,
                ) {
                    DatePicker(
                        state = datePickerState,
                        modifier =
                            Modifier.layout { measurable, constraints ->
                                val placeable = measurable.measure(constraints.copy(maxWidth = minOf(constraints.maxWidth + 48.dp.roundToPx(), 400.dp.roundToPx())))
                                val width = minOf(placeable.width, constraints.maxWidth)
                                layout(width, placeable.height - 24.dp.roundToPx()) { placeable.place((width - placeable.width) / 2, 0) }
                            },
                        title = null,
                    )
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HomeworkMoveDialog(
    visible: MutableState<Boolean>,
    editedEntry: () -> HomeworkEntry,
    viewModel: ViewModel,
    onMoved: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val vibrator = rememberEnhancedVibrator()
    val showOnlyRelevantData by LocalShowOnlyRelevantData.current
    val timetableBlockViewEnabled by LocalTimetableBlockViewEnabled.current
    val openingCounter = remember { intArrayOf(0) }
    val opening = remember(visible.value) { if (visible.value) ++openingCounter[0] else openingCounter[0] }
    val entry = remember(opening) { editedEntry() }
    var selectedDate by remember(opening) { mutableStateOf(entry.dueDate) }
    var lessonBlocks by remember { mutableStateOf<List<TimetableLessonBlock>?>(null) }
    var nextLesson by remember(opening) { mutableStateOf<Pair<LocalDate, JournalLesson>?>(null) }
    var nextLessonLoading by remember(opening) { mutableStateOf(true) }
    var target by remember(opening) { mutableStateOf<Pair<LocalDate, JournalLesson?>?>(null) }
    var datePickerVisible by remember(visible.value) { mutableStateOf(false) }
    var moving by remember { mutableStateOf(false) }

    LaunchedEffect(visible.value, entry, showOnlyRelevantData, timetableBlockViewEnabled) {
        if (!visible.value || entry.placement != HomeworkPlacement.LESSON) return@LaunchedEffect
        nextLesson =
            (1..28).firstNotNullOfOrNull { offset ->
                val date = entry.dueDate.plus(offset, DateTimeUnit.DAY)
                viewModel
                    .lessonBlocksForDate(date, showOnlyRelevantData, timetableBlockViewEnabled)
                    .map { it.lesson }
                    .firstOrNull { it.status != "canceled" && entry.belongsToCurrentLessonSubject(it) }
                    ?.let { date to it }
            }
        if (target == null && selectedDate == entry.dueDate) target = nextLesson
        nextLessonLoading = false
    }

    LaunchedEffect(visible.value, selectedDate, showOnlyRelevantData, timetableBlockViewEnabled) {
        if (!visible.value) return@LaunchedEffect
        lessonBlocks = null
        lessonBlocks = viewModel.lessonBlocksForDate(selectedDate, showOnlyRelevantData, timetableBlockViewEnabled)
    }

    EnhancedAlertDialog(
        visible = visible.value,
        onDismissRequest = { if (!moving) visible.value = false },
        icon = { Icon(MaterialSymbols.Rounded.Move_down, null) },
        title = { Text(stringResource(Res.string.homework_move_entry)) },
        text = {
            val scrollState = rememberScrollState()
            Column(
                modifier =
                    Modifier
                        .scrollableEdgeFade(scrollState)
                        .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (entry.placement == HomeworkPlacement.LESSON) {
                    val next = nextLesson
                    PreferenceItem(
                        title =
                            entry.subjectName?.let { stringResource(Res.string.homework_next_lesson, it) }
                                ?: stringResource(Res.string.homework_next_lesson_unknown_subject),
                        subtitle =
                            when {
                                nextLessonLoading -> stringResource(Res.string.homework_next_lesson_searching)
                                next == null -> stringResource(Res.string.homework_next_lesson_not_found)
                                else -> "${formateDate(next.first.toString())} · ${lessonNumberText(next.second.nr)}"
                            },
                        icon = MaterialSymbols.Rounded.Event_repeat,
                        enabled = next != null && !moving,
                        onClick = {
                            target = next
                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                        },
                        modifier = Modifier.semantics { selected = next != null && target == next },
                        backgroundColor = animateColorAsState(if (next != null && target == next) colorScheme.secondaryContainer else colorScheme.surfaceContainerLow).value,
                    )
                }
                EnhancedOutlinedButton(
                    onClick = {
                        viewModel.loadNoSchoolDates()
                        datePickerVisible = true
                    },
                    enabled = !moving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(Res.string.homework_date, formateDate(selectedDate.toString())))
                }
                EnhancedAnimatedContent(lessonBlocks) { lessonBlocks ->
                    if (lessonBlocks == null) {
                        Box(Modifier.fillMaxWidth().sizeIn(minHeight = 100.dp)) {
                            ContainedLoadingIndicator(Modifier.align(Alignment.Center))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            val options = listOf(null) + lessonBlocks
                            options.forEachIndexed { index, block ->
                                val lesson = block?.lesson
                                val isCurrent =
                                    (entry.sourceDate ?: entry.dueDate) == selectedDate &&
                                        if (block == null) {
                                            entry.placement == HomeworkPlacement.DAY
                                        } else {
                                            entry.placement == HomeworkPlacement.LESSON &&
                                                block.sourceLessons.any { it.homeworkLessonId() == entry.timetableTimeLessonId }
                                        }
                                PreferenceItem(
                                    title =
                                        if (lesson == null) {
                                            stringResource(Res.string.homework_whole_day)
                                        } else {
                                            lesson.subject?.name ?: stringResource(Res.string.unknown_subject)
                                        },
                                    subtitle = if (lesson == null) stringResource(Res.string.homework_whole_day_description) else lessonNumberText(lesson.nr),
                                    icon = if (lesson == null) MaterialSymbols.Rounded.Today else MaterialSymbols.Rounded.Schedule,
                                    enabled = !isCurrent && !moving,
                                    onClick = {
                                        target = selectedDate to lesson
                                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                    },
                                    modifier = Modifier.semantics { selected = target == selectedDate to lesson },
                                    position =
                                        when {
                                            options.size == 1 -> PreferencePosition.Single
                                            index == 0 -> PreferencePosition.Top
                                            index == options.lastIndex -> PreferencePosition.Bottom
                                            else -> PreferencePosition.Middle
                                        },
                                    backgroundColor =
                                        animateColorAsState(
                                            if (target == selectedDate to lesson) colorScheme.secondaryContainer else colorScheme.surfaceContainerLow,
                                        ).value,
                                )
                            }
                        }
                    }
                }
                if (entry.reminderAt != null) {
                    Text(
                        text = stringResource(Res.string.homework_move_removes_reminders),
                        color = colorScheme.onSurfaceVariant,
                        style = typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Box(contentAlignment = Alignment.Center) {
                EnhancedButton(
                    onClick = {
                        target?.let { [date, lesson] ->
                            scope.launch {
                                moving = true
                                try {
                                    viewModel.updateHomework(entry.movedTo(date, lesson, viewModel.currentTimetable.value?.id))
                                    visible.value = false
                                    onMoved()
                                } finally {
                                    moving = false
                                }
                            }
                        }
                    },
                    enabled = target != null && !moving,
                ) {
                    Text(stringResource(Res.string.homework_move))
                }
                EnhancedAnimatedVisibility(moving) {
                    CircularWavyProgressIndicator(Modifier.size(32.dp))
                }
            }
        },
        dismissButton = {
            EnhancedOutlinedButton(
                onClick = { visible.value = false },
                enabled = !moving,
            ) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
    )

    HomeworkDatePickerDialog(
        visible = datePickerVisible,
        initialDate = selectedDate,
        confirmText = stringResource(Res.string.action_apply),
        onDismissRequest = { datePickerVisible = false },
        onConfirm = {
            if (it != selectedDate) target = null
            selectedDate = it
            datePickerVisible = false
        },
        isLoading = viewModel.isNoSchoolDatesLoading.value,
        isSelectableDate = viewModel::isSelectableDate,
    )
}

private suspend fun ViewModel.lessonBlocksForDate(
    date: LocalDate,
    onlyRelevant: Boolean,
    blockViewEnabled: Boolean,
): List<TimetableLessonBlock> {
    val day = getJournalWeek(date)?.days?.find { it.date == date.toString() } ?: return emptyList()
    if (onlyRelevant) loadStudentGroups(day.lessons.orEmpty().mapNotNull { it.group?.yearId })
    return (if (onlyRelevant) day.withRelevantLessons(studentGroupsByYear) else day)
        .lessons
        .orEmpty()
        .filter { it.homeworkLessonId() != null }
        .let { createTimetableLessonBlocks(it, blockViewEnabled) }
}

private fun HomeworkEntry.movedTo(
    date: LocalDate,
    lesson: JournalLesson?,
    timetableId: String?,
): HomeworkEntry =
    if (lesson == null) {
        newDayHomeworkEntry(date, title, description, type)
    } else {
        newLessonHomeworkEntry(date, lesson, timetableId, title, description, type)
    }.copy(localId = localId, studentId = studentId, status = status, createdAt = createdAt, color = color)

@Composable
private fun HomeworkTypeEditorDialog(
    visible: Boolean,
    types: List<HomeworkType>,
    colors: Map<String, Int>,
    onDismissRequest: () -> Unit,
    onSave: (List<HomeworkType>, Map<String, Int>) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val vibrator = rememberEnhancedVibrator()
    val openingCounter = remember { intArrayOf(0) }
    val opening = remember(visible) { if (visible) ++openingCounter[0] else openingCounter[0] }
    val draft = remember(opening) { types.toMutableStateList() }
    var draftColors by remember(opening) { mutableStateOf(colors) }
    val listState = rememberLazyListState()
    val newType = remember(opening) { TextFieldState() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    var draggedType by remember(visible) { mutableStateOf<HomeworkType?>(null) }
    var draggedOffset by remember(visible) { mutableFloatStateOf(0f) }
    var newTypeFocused by remember { mutableStateOf(false) }
    var colorPickerVisible by remember { mutableStateOf(false) }

    val draftLabels = draft.map { it.label.resolve() }

    fun addType() {
        val label = newType.text.trim().toString()
        val type = HomeworkType(label)
        if (label.isBlank() || type in draft || draftLabels.any { it.equals(label, ignoreCase = true) }) return
        draft += type
        newType.clearText()
        scope.launch {
            listState.animateScrollToItem(draft.lastIndex)
        }
    }

    EnhancedAlertDialog(
        visible = visible,
        onDismissRequest = {
            if (newTypeFocused) {
                focusRequester.requestFocus()
                keyboardController?.hide()
            } else if (!colorPickerVisible) {
                onDismissRequest()
            }
        },
        maxWidth = 400.dp,
        icon = { Icon(MaterialSymbols.Rounded.Edit_note, null) },
        title = { Text(stringResource(Res.string.homework_edit_types)) },
        text = {
            val nativeAlignmentHaptic = LocalNativeAlignmentHaptic.current
            Column(
                modifier = Modifier.focusRequester(focusRequester).focusable(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LazyColumn(
                    state = listState,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .weight(1f, false)
                            .scrollableEdgeFade(listState),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(draft, key = HomeworkType::value) { option ->
                        val index = draft.indexOf(option)
                        var itemCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
                        PreferenceItem(
                            title = option.label.resolve(),
                            icon = MaterialSymbols.Rounded.Drag_indicator,
                            leadingContent = {
                                AdaptiveColorPicker(
                                    color = draftColors[option.value]?.let { Color(it) } ?: colorScheme.error,
                                    onColorChanged = { draftColors = draftColors + (option.value to it.toArgb()) },
                                    onVisibilityChanged = { colorPickerVisible = it },
                                )
                            },
                            position =
                                when {
                                    draft.size == 1 -> PreferencePosition.Single
                                    index == 0 -> PreferencePosition.Top
                                    index == draft.lastIndex -> PreferencePosition.Bottom
                                    else -> PreferencePosition.Middle
                                },
                            modifier =
                                Modifier
                                    .then(if (draggedType == option) Modifier else Modifier.animateItem())
                                    .zIndex(if (draggedType == option) 1f else 0f)
                                    .graphicsLayer {
                                        translationY = if (draggedType == option) draggedOffset else 0f
                                    }.onGloballyPositioned { itemCoordinates = it }
                                    .pointerInput(option) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = {
                                                draggedType = option
                                                draggedOffset = 0f
                                                vibrator.enhancedVibrateN(EnhancedVibrations.TICK)
                                            },
                                            onDragEnd = {
                                                draggedType = null
                                                draggedOffset = 0f
                                                vibrator.enhancedVibrateN(EnhancedVibrations.TICK)
                                            },
                                            onDragCancel = {
                                                draggedType = null
                                                draggedOffset = 0f
                                            },
                                        ) { change, dragAmount ->
                                            draggedOffset += dragAmount.y
                                            val currentInfo =
                                                listState.layoutInfo.visibleItemsInfo.firstOrNull {
                                                    it.key == option.value
                                                } ?: return@detectDragGesturesAfterLongPress
                                            val draggedCenter = currentInfo.offset + currentInfo.size / 2 + draggedOffset
                                            val scrollDelta =
                                                when {
                                                    draggedCenter < listState.layoutInfo.viewportStartOffset -> -24f
                                                    draggedCenter > listState.layoutInfo.viewportEndOffset -> 24f
                                                    else -> 0f
                                                }
                                            if (scrollDelta != 0f) {
                                                scope.launch {
                                                    draggedOffset += listState.scrollBy(scrollDelta)
                                                }
                                            }
                                            val targetInfo =
                                                listState.layoutInfo.visibleItemsInfo.firstOrNull {
                                                    draggedCenter.toInt() in it.offset..(it.offset + it.size)
                                                } ?: return@detectDragGesturesAfterLongPress
                                            if (targetInfo.key != option.value) {
                                                val from = draft.indexOf(option)
                                                val target = draft.indexOfFirst { it.value == targetInfo.key }
                                                if (from >= 0 && target >= 0) {
                                                    val hapticPosition = itemCoordinates?.localToRoot(change.position)
                                                    val wasAtAbsoluteTop =
                                                        listState.firstVisibleItemIndex == 0 &&
                                                            listState.firstVisibleItemScrollOffset == 0
                                                    draft.add(target, draft.removeAt(from))
                                                    draggedOffset += currentInfo.offset - targetInfo.offset
                                                    if (wasAtAbsoluteTop) {
                                                        listState.requestScrollToItem(0)
                                                    }
                                                    vibrator.enhancedVibrateN(EnhancedVibrations.LOW_TICK)
                                                    hapticPosition?.let { nativeAlignmentHaptic?.invoke(it) }
                                                }
                                            }
                                        }
                                    },
                            backgroundColor = colorScheme.surfaceContainerLow,
                        ) {
                            IconButton(
                                onClick = {
                                    draft.remove(option)
                                    vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                },
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Delete,
                                    contentDescription = stringResource(Res.string.homework_delete_type, option.label.resolve()),
                                )
                            }
                        }
                    }
                }
                EnhancedTextField(
                    state = newType,
                    modifier = Modifier.fillMaxWidth().onFocusChanged { newTypeFocused = it.isFocused },
                    label = { Text(stringResource(Res.string.homework_new_type)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    onKeyboardAction = { addType() },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                addType()
                                vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                            },
                            enabled =
                                newType.text.isNotBlank() &&
                                    HomeworkType(newType.text.trim().toString()) !in draft &&
                                    draftLabels.none { it.equals(newType.text.trim().toString(), ignoreCase = true) },
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.Add,
                                contentDescription = stringResource(Res.string.homework_add_type),
                            )
                        }
                    },
                )
            }
        },
        confirmButton = {
            EnhancedButton(
                onClick = {
                    addType()
                    onSave(draft.toList(), draftColors.filterKeys { key -> draft.any { it.value == key } })
                },
            ) {
                Text(stringResource(Res.string.action_done))
            }
        },
        dismissButton = {
            EnhancedOutlinedButton(onClick = onDismissRequest) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
    )
}

fun newDayHomeworkEntry(
    date: LocalDate,
    title: String,
    description: String?,
    type: HomeworkType,
): HomeworkEntry {
    val now = Clock.System.now()
    return HomeworkEntry(
        localId = newHomeworkId(),
        title = title,
        description = description,
        type = type,
        status = HomeworkStatus.OPEN,
        placement = HomeworkPlacement.DAY,
        dueDate = date,
        dueDateTime = null,
        subjectId = null,
        subjectName = null,
        teacherId = null,
        roomId = null,
        timetableId = null,
        timetableTimeId = null,
        timetableTimeLessonId = null,
        lessonNumber = null,
        weekday = date.dayOfWeek.ordinal + 1,
        sourceDate = date,
        source = HomeworkSource.USER,
        createdAt = now,
        updatedAt = now,
        deletedAt = null,
    )
}

fun newLessonHomeworkEntry(
    date: LocalDate,
    lesson: JournalLesson,
    timetableId: String?,
    title: String,
    description: String?,
    type: HomeworkType,
): HomeworkEntry {
    val now = Clock.System.now()
    return HomeworkEntry(
        localId = newHomeworkId(),
        title = title,
        description = description,
        type = type,
        status = HomeworkStatus.OPEN,
        placement = HomeworkPlacement.LESSON,
        dueDate = date,
        dueDateTime = null,
        subjectId = lesson.subject?.id?.toString(),
        subjectName = lesson.subject?.name,
        teacherId =
            lesson.teachers
                ?.firstOrNull()
                ?.id
                ?.toString(),
        roomId =
            lesson.rooms
                ?.firstOrNull()
                ?.id
                ?.toString(),
        timetableId = timetableId,
        timetableTimeId = null,
        timetableTimeLessonId = lesson.homeworkLessonId(),
        lessonNumber = lesson.nr.substringBefore('.').toIntOrNull(),
        weekday = date.dayOfWeek.ordinal + 1,
        sourceDate = date,
        source = HomeworkSource.USER,
        createdAt = now,
        updatedAt = now,
        deletedAt = null,
    )
}

@Composable
private fun LocalDateTime.formatReminder(): String =
    stringResource(
        Res.string.homework_reminder,
        day.toString().padStart(2, '0'),
        month.number.toString().padStart(2, '0'),
        year,
        "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}",
        LocalFormats.current.date(date),
    )
