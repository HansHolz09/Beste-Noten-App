package com.hansholz.bestenotenapp.screens.timetable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.homework_add_entry
import bestenotenapp.composeapp.generated.resources.homework_entries
import bestenotenapp.composeapp.generated.resources.homework_mark_done
import bestenotenapp.composeapp.generated.resources.homework_mark_not_done
import bestenotenapp.composeapp.generated.resources.homework_no_lesson_entries
import bestenotenapp.composeapp.generated.resources.homework_section_title
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Add
import com.composables.icons.materialsymbols.rounded.Done
import com.hansholz.bestenotenapp.api.models.JournalLesson
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.homework.HomeworkEntry
import com.hansholz.bestenotenapp.homework.HomeworkStatus
import com.hansholz.bestenotenapp.homework.displayTitle
import com.hansholz.bestenotenapp.homework.hasTypeAsTitle
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.utils.resolve
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun LessonHomeworkSection(
    viewModel: ViewModel,
    lesson: JournalLesson,
    sourceLessons: List<JournalLesson> = listOf(lesson),
    selectedDay: LocalDate,
) {
    val scope = rememberCoroutineScope()
    val vibrator = rememberEnhancedVibrator()
    val editorVisible = remember { mutableStateOf(false) }
    val editedHomework = remember { mutableStateOf<HomeworkEntry?>(null) }
    val homework = remember { mutableStateOf(emptyList<HomeworkEntry>()) }
    val busyEntryId = remember { mutableStateOf<String?>(null) }
    val homeworkRevision = viewModel.homeworkRevision.intValue

    LaunchedEffect(sourceLessons, selectedDay, homeworkRevision) {
        homework.value =
            sourceLessons
                .flatMap { sourceLesson ->
                    val lessonId = sourceLesson.homeworkLessonId() ?: return@flatMap emptyList()
                    viewModel.getHomeworkForLesson(lessonId, selectedDay).filter { it.belongsToCurrentLessonSubject(sourceLesson) }
                }.distinctBy { it.localId }
    }

    HorizontalDivider(thickness = 2.dp, color = colorScheme.outline)
    ListItem(
        supportingContent = {
            Text(
                if (homework.value.isEmpty()) {
                    stringResource(Res.string.homework_no_lesson_entries)
                } else {
                    homework.value.size.let { pluralStringResource(Res.plurals.homework_entries, it, it) }
                },
            )
        },
        trailingContent = {
            EnhancedIconButton(
                onClick = {
                    editedHomework.value = null
                    editorVisible.value = true
                },
                enabled = busyEntryId.value == null,
            ) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.Add,
                    contentDescription = stringResource(Res.string.homework_add_entry),
                )
            }
        },
        colors = ListItemDefaults.colors(colorScheme.surfaceContainer.copy(0.5f)),
    ) { Text(stringResource(Res.string.homework_section_title)) }

    homework.value.forEach { entry ->
        val done = entry.status == HomeworkStatus.DONE
        HorizontalDivider(thickness = 2.dp, color = colorScheme.outline)
        ListItem(
            overlineContent = if (entry.hasTypeAsTitle) null else ({ Text(entry.type.label.resolve()) }),
            supportingContent = entry.description?.let { { Text(it) } },
            modifier =
                Modifier
                    .alpha(if (done) 0.5f else 1f)
                    .clickable(enabled = busyEntryId.value == null) {
                        editedHomework.value = entry
                        editorVisible.value = true
                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                    },
            trailingContent = {
                Box(contentAlignment = Alignment.Center) {
                    EnhancedIconButton(
                        enabled = busyEntryId.value == null,
                        onClick = {
                            scope.launch {
                                busyEntryId.value = entry.localId
                                try {
                                    viewModel.markHomeworkDone(entry.localId, entry.status != HomeworkStatus.DONE)
                                } finally {
                                    busyEntryId.value = null
                                }
                            }
                        },
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Done,
                            contentDescription = stringResource(if (done) Res.string.homework_mark_not_done else Res.string.homework_mark_done),
                            tint = if (done) colorScheme.primary else colorScheme.onSurfaceVariant,
                        )
                    }
                    EnhancedAnimatedVisibility(busyEntryId.value == entry.localId) {
                        CircularWavyProgressIndicator(Modifier.size(32.dp))
                    }
                }
            },
            colors = ListItemDefaults.colors(colorScheme.surfaceContainer.copy(0.5f)),
        ) { Text(entry.displayTitle.resolve()) }
    }

    HomeworkEditorDialog(
        viewModel = viewModel,
        visible = editorVisible,
        initialEntry = editedHomework.value,
        dueDate = selectedDay,
        createEntry = { title, description, type ->
            newLessonHomeworkEntry(
                date = selectedDay,
                lesson = lesson,
                timetableId = viewModel.currentTimetable.value?.id,
                title = title,
                description = description,
                type = type,
            )
        },
        onSave = { entry ->
            if (editedHomework.value == null) {
                viewModel.createHomework(entry)
            } else {
                viewModel.updateHomework(entry)
            }
        },
        onDelete = { viewModel.deleteHomework(it.localId) },
    )
}
