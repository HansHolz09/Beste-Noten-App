package com.hansholz.bestenotenapp.screens.grades.abitur

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.abitur_advanced_courses
import bestenotenapp.composeapp.generated.resources.abitur_advanced_courses_text
import bestenotenapp.composeapp.generated.resources.abitur_assign_subjects
import bestenotenapp.composeapp.generated.resources.abitur_assign_subjects_text
import bestenotenapp.composeapp.generated.resources.abitur_detect_group
import bestenotenapp.composeapp.generated.resources.abitur_group_detected
import bestenotenapp.composeapp.generated.resources.abitur_remove
import bestenotenapp.composeapp.generated.resources.action_apply
import bestenotenapp.composeapp.generated.resources.action_cancel
import bestenotenapp.composeapp.generated.resources.action_close
import bestenotenapp.composeapp.generated.resources.action_got_it
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Info
import com.composables.icons.materialsymbols.rounded.Workspace_premium
import com.composables.icons.materialsymbols.rounded.Workspaces
import com.hansholz.bestenotenapp.components.ListDialog
import com.hansholz.bestenotenapp.components.ListDialogOption
import com.hansholz.bestenotenapp.components.PreferenceItem
import com.hansholz.bestenotenapp.components.PreferencePosition
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedDropdownMenu
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.gradeQualityColor
import com.hansholz.bestenotenapp.components.preferenceShape
import com.hansholz.bestenotenapp.components.scrollableEdgeFade
import com.hansholz.bestenotenapp.theme.FontFamilies
import org.jetbrains.compose.resources.stringResource

@Composable
fun AbiLeistungskursDialog(
    visible: Boolean,
    subjects: List<AbiSubject>,
    lkCount: Int,
    initialSelection: List<Int>,
    required: Boolean,
    onConfirm: (List<Int>) -> Unit,
    onDismissRequest: () -> Unit,
    isLoading: Boolean = false,
) {
    val openingCounter = remember { intArrayOf(0) }
    val opening = remember(visible) { if (visible) ++openingCounter[0] else openingCounter[0] }
    var selection by remember(opening, initialSelection, lkCount, isLoading) { mutableStateOf(initialSelection.filter { id -> subjects.any { it.id == id } }.take(lkCount)) }
    ListDialog(
        visible = visible,
        title = stringResource(Res.string.abitur_advanced_courses),
        icon = MaterialSymbols.Rounded.Workspace_premium,
        options = subjects.map { ListDialogOption(it.name, stringResource(it.group.label), enabled = it.id in selection || selection.size < lkCount) },
        selected = subjects.indices.filter { subjects[it].id in selection }.toSet(),
        onSelect = { index ->
            val id = subjects[index].id
            selection = if (id in selection) selection - id else selection + id
        },
        onDismissRequest = onDismissRequest,
        multiSelect = true,
        text = stringResource(Res.string.abitur_advanced_courses_text, selection.size, lkCount),
        dismissible = !required,
        confirmText = stringResource(Res.string.action_apply),
        confirmEnabled = selection.isNotEmpty(),
        onConfirm = { onConfirm(selection) },
        dismissText = if (required) null else stringResource(Res.string.action_cancel),
        isLoading = isLoading,
    )
}

private val pointGrades = listOf("6", "5-", "5", "5+", "4-", "4", "4+", "3-", "3", "3+", "2-", "2", "2+", "1-", "1", "1+")

@Composable
fun AbiPointsDialog(
    visible: Boolean,
    title: String,
    icon: ImageVector,
    value: Int?,
    onSelect: (Int?) -> Unit,
    onDismissRequest: () -> Unit,
    text: String? = null,
) {
    val vibrator = rememberEnhancedVibrator()
    EnhancedAlertDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        icon = { Icon(icon, null) },
        title = { Text(title, Modifier.widthIn(max = 248.dp), textAlign = TextAlign.Center) },
        text = {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier.scrollableEdgeFade(scrollState).verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                text?.let { Text(it, Modifier.width(248.dp).padding(bottom = 4.dp), colorScheme.onSurface.copy(alpha = 0.9f), textAlign = TextAlign.Center) }
                (15 downTo 0).chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { points ->
                            val borderColor by animateColorAsState(if (points == value) colorScheme.onSurface else Color.Transparent)
                            Column(
                                modifier =
                                    Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(gradeQualityColor(points / 15f))
                                        .border(3.dp, borderColor, RoundedCornerShape(16.dp))
                                        .semantics { selected = points == value }
                                        .clickable {
                                            onSelect(points)
                                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                        },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(points.toString(), color = Color.Black, fontSize = 22.sp, fontFamily = FontFamilies.Sniglet)
                                Text(pointGrades[points], color = Color.Black.copy(0.7f), style = typography.labelSmall)
                            }
                        }
                    }
                }
            }
        },
        dismissButton =
            if (value != null) {
                {
                    EnhancedOutlinedButton(onClick = { onSelect(null) }) {
                        Text(stringResource(Res.string.abitur_remove))
                    }
                }
            } else {
                null
            },
        confirmButton = {
            EnhancedButton(onClick = onDismissRequest) {
                Text(stringResource(Res.string.action_close))
            }
        },
    )
}

@Composable
fun AbiInfoDialog(
    visible: Boolean,
    title: String,
    sections: List<Pair<String, String>>,
    onDismissRequest: () -> Unit,
    header: (@Composable () -> Unit)? = null,
) {
    EnhancedAlertDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        maxWidth = 480.dp,
        icon = { Icon(MaterialSymbols.Rounded.Info, null) },
        title = { Text(title, textAlign = TextAlign.Center) },
        text = {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier.scrollableEdgeFade(scrollState).verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                header?.let {
                    Box(Modifier.fillMaxWidth().padding(bottom = 12.dp), contentAlignment = Alignment.Center) { it() }
                }
                sections.forEachIndexed { index, [heading, body] ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape =
                            when {
                                sections.lastIndex == 0 -> PreferencePosition.Single
                                index == 0 -> PreferencePosition.Top
                                index == sections.lastIndex -> PreferencePosition.Bottom
                                else -> PreferencePosition.Middle
                            }.preferenceShape(),
                        color = colorScheme.surfaceContainerLow,
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(heading, style = typography.titleSmall, color = colorScheme.primary)
                            Text(body, style = typography.bodyMedium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            EnhancedButton(onClick = onDismissRequest) {
                Text(stringResource(Res.string.action_got_it))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AbiSubjectGroupDialog(
    visible: Boolean,
    subjects: List<AbiSubject>,
    overrides: Map<Int, SubjectGroup>,
    onAssign: (Int, SubjectGroup?) -> Unit,
    onDismissRequest: () -> Unit,
    isLoading: Boolean = false,
) {
    val vibrator = rememberEnhancedVibrator()
    var expandedSubject by remember(visible) { mutableStateOf<Int?>(null) }
    val order = remember(visible, isLoading) { subjects.map { it.id } }
    val orderedSubjects = subjects.sortedBy { order.indexOf(it.id).takeIf { index -> index >= 0 } ?: Int.MAX_VALUE }
    EnhancedAlertDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        maxWidth = 420.dp,
        icon = { Icon(MaterialSymbols.Rounded.Workspaces, null) },
        title = { Text(stringResource(Res.string.abitur_assign_subjects)) },
        text = {
            EnhancedAnimatedContent(isLoading) { isLoading ->
                if (isLoading) {
                    Box(Modifier.fillMaxWidth().sizeIn(minHeight = 100.dp)) {
                        ContainedLoadingIndicator(Modifier.align(Alignment.Center))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            stringResource(Res.string.abitur_assign_subjects_text),
                            Modifier.fillMaxWidth(),
                            colorScheme.onSurface.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center,
                        )
                        val listState = rememberLazyListState()
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.scrollableEdgeFade(listState),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            itemsIndexed(orderedSubjects, key = { _, subject -> subject.id }) { index, subject ->
                                PreferenceItem(
                                    title = subject.name,
                                    subtitle =
                                        stringResource(subject.group.label).let { if (subject.id in overrides) it else stringResource(Res.string.abitur_group_detected, it) },
                                    position =
                                        when {
                                            orderedSubjects.lastIndex == 0 -> PreferencePosition.Single
                                            index == 0 -> PreferencePosition.Top
                                            index == orderedSubjects.lastIndex -> PreferencePosition.Bottom
                                            else -> PreferencePosition.Middle
                                        },
                                    onClick = {
                                        if (expandedSubject == null) {
                                            expandedSubject = subject.id
                                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                        }
                                    },
                                    trailingContent = {
                                        EnhancedDropdownMenu(
                                            expanded = expandedSubject == subject.id,
                                            onDismissRequest = { expandedSubject = null },
                                            options = listOf(stringResource(Res.string.abitur_detect_group)) + SubjectGroup.entries.map { stringResource(it.label) },
                                            selectedIndex = overrides[subject.id]?.let { it.ordinal + 1 } ?: 0,
                                            onSelect = { onAssign(subject.id, SubjectGroup.entries.getOrNull(it - 1)) },
                                        )
                                    },
                                    backgroundColor = colorScheme.surfaceContainerLow,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            EnhancedButton(onClick = onDismissRequest) {
                Text(stringResource(Res.string.action_close))
            }
        },
    )
}
