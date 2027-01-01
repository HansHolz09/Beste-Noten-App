package com.hansholz.bestenotenapp.screens.grades.abitur

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.abitur_additional_exam
import bestenotenapp.composeapp.generated.resources.abitur_advanced_course
import bestenotenapp.composeapp.generated.resources.abitur_average
import bestenotenapp.composeapp.generated.resources.abitur_bell
import bestenotenapp.composeapp.generated.resources.abitur_bell_colloquium
import bestenotenapp.composeapp.generated.resources.abitur_bell_instead_of_fifth
import bestenotenapp.composeapp.generated.resources.abitur_bell_paper
import bestenotenapp.composeapp.generated.resources.abitur_best_grade_reached
import bestenotenapp.composeapp.generated.resources.abitur_block_one_courses
import bestenotenapp.composeapp.generated.resources.abitur_block_two_exams
import bestenotenapp.composeapp.generated.resources.abitur_check_fulfilled
import bestenotenapp.composeapp.generated.resources.abitur_check_not_fulfilled
import bestenotenapp.composeapp.generated.resources.abitur_check_open
import bestenotenapp.composeapp.generated.resources.abitur_choose_optional_subject
import bestenotenapp.composeapp.generated.resources.abitur_choose_subject
import bestenotenapp.composeapp.generated.resources.abitur_courses
import bestenotenapp.composeapp.generated.resources.abitur_exam
import bestenotenapp.composeapp.generated.resources.abitur_exam_subject_requirements
import bestenotenapp.composeapp.generated.resources.abitur_exam_summary
import bestenotenapp.composeapp.generated.resources.abitur_exam_summary_estimated
import bestenotenapp.composeapp.generated.resources.abitur_exams
import bestenotenapp.composeapp.generated.resources.abitur_explanation
import bestenotenapp.composeapp.generated.resources.abitur_forecast
import bestenotenapp.composeapp.generated.resources.abitur_form_bell
import bestenotenapp.composeapp.generated.resources.abitur_form_oral
import bestenotenapp.composeapp.generated.resources.abitur_form_written
import bestenotenapp.composeapp.generated.resources.abitur_form_written_and_part
import bestenotenapp.composeapp.generated.resources.abitur_intro_text
import bestenotenapp.composeapp.generated.resources.abitur_intro_title
import bestenotenapp.composeapp.generated.resources.abitur_legend_doubled
import bestenotenapp.composeapp.generated.resources.abitur_legend_estimated
import bestenotenapp.composeapp.generated.resources.abitur_legend_included
import bestenotenapp.composeapp.generated.resources.abitur_legend_long_press
import bestenotenapp.composeapp.generated.resources.abitur_legend_mandatory
import bestenotenapp.composeapp.generated.resources.abitur_legend_not_included
import bestenotenapp.composeapp.generated.resources.abitur_legend_planned
import bestenotenapp.composeapp.generated.resources.abitur_legend_tap
import bestenotenapp.composeapp.generated.resources.abitur_not_passed
import bestenotenapp.composeapp.generated.resources.abitur_plan_points
import bestenotenapp.composeapp.generated.resources.abitur_points_to_grade
import bestenotenapp.composeapp.generated.resources.abitur_points_to_pass
import bestenotenapp.composeapp.generated.resources.abitur_simplified_rule_set
import bestenotenapp.composeapp.generated.resources.abitur_state_estimated
import bestenotenapp.composeapp.generated.resources.abitur_state_included
import bestenotenapp.composeapp.generated.resources.abitur_state_mandatory
import bestenotenapp.composeapp.generated.resources.abitur_state_not_included
import bestenotenapp.composeapp.generated.resources.abitur_state_planned
import bestenotenapp.composeapp.generated.resources.abitur_subject
import bestenotenapp.composeapp.generated.resources.abitur_target_grade
import bestenotenapp.composeapp.generated.resources.abitur_target_secured
import bestenotenapp.composeapp.generated.resources.abitur_target_unreachable
import bestenotenapp.composeapp.generated.resources.abitur_targets
import bestenotenapp.composeapp.generated.resources.abitur_targets_text
import bestenotenapp.composeapp.generated.resources.abitur_total_points
import bestenotenapp.composeapp.generated.resources.abitur_warnings
import bestenotenapp.composeapp.generated.resources.abitur_written
import bestenotenapp.composeapp.generated.resources.action_got_it
import bestenotenapp.composeapp.generated.resources.points
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Arrow_drop_down
import com.composables.icons.materialsymbols.rounded.Cancel
import com.composables.icons.materialsymbols.rounded.Check_circle
import com.composables.icons.materialsymbols.rounded.Edit_calendar
import com.composables.icons.materialsymbols.rounded.Gavel
import com.composables.icons.materialsymbols.rounded.Info
import com.composables.icons.materialsymbols.rounded.Lightbulb
import com.composables.icons.materialsymbols.rounded.Radio_button_unchecked
import com.composables.icons.materialsymbols.rounded.Target
import com.composables.icons.materialsymbols.rounded.Warning
import com.composables.icons.materialsymbols.rounded.Workspace_premium
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedSwitch
import com.hansholz.bestenotenapp.components.gradeQualityColor
import com.hansholz.bestenotenapp.components.onSecondaryClick
import com.hansholz.bestenotenapp.theme.FontFamilies
import com.hansholz.bestenotenapp.utils.LocalFormats
import com.hansholz.bestenotenapp.utils.LocalizedText
import com.hansholz.bestenotenapp.utils.resolve
import com.hansholz.bestenotenapp.utils.roundToDecimals
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun AbiIntroCard(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AbiCard(stringResource(Res.string.abitur_intro_title), MaterialSymbols.Rounded.Lightbulb, modifier, color = colorScheme.secondaryContainer.copy(0.7f)) {
        Text(
            text = stringResource(Res.string.abitur_intro_text),
            style = typography.bodyMedium,
        )
        AbiLegend()
        EnhancedButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(Res.string.action_got_it))
        }
    }
}

@Composable
fun AbiSummaryCard(
    rules: AbiRuleSet,
    result: AbiResult,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val formats = LocalFormats.current
    val tenths = result.tenths
    val total by animateIntAsState(result.total)
    AbiCard(stringResource(Res.string.abitur_forecast), MaterialSymbols.Rounded.Workspace_premium, modifier, onInfo) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            EnhancedAnimatedContent(tenths, contentAlignment = Alignment.Center) { tenths ->
                Text(
                    text = tenths?.let { formatTenths(it, formats) } ?: stringResource(Res.string.abitur_not_passed),
                    fontFamily = FontFamilies.Sniglet,
                    fontSize = if (tenths != null) 56.sp else 32.sp,
                    color = colorScheme.primary,
                )
            }
            Text(stringResource(Res.string.abitur_total_points, total), style = typography.titleSmall)
            Text(
                text =
                    when {
                        tenths == null -> {
                            ((200 - result.blockI).coerceAtLeast(0) + (100 - result.blockII).coerceAtLeast(0)).let {
                                pluralStringResource(Res.plurals.abitur_points_to_pass, it, it)
                            }
                        }

                        tenths > 10 -> {
                            (abiThreshold(tenths - 1) - result.total).let {
                                pluralStringResource(Res.plurals.abitur_points_to_grade, it, it, formatTenths(tenths - 1, formats))
                            }
                        }

                        else -> {
                            stringResource(Res.string.abitur_best_grade_reached)
                        }
                    },
                style = typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 4.dp)) {
            AbiBlockProgress(stringResource(Res.string.abitur_block_one_courses), result.blockI, 600, Modifier.weight(1f))
            AbiBlockProgress(stringResource(Res.string.abitur_block_two_exams), result.blockII, 300, Modifier.weight(1f))
        }
        Text(
            text = rules.name.resolve().let { if (rules.exact) it else stringResource(Res.string.abitur_simplified_rule_set, it) },
            style = typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
        )
    }
}

@Composable
private fun AbiBlockProgress(
    label: String,
    value: Int,
    max: Int,
    modifier: Modifier = Modifier,
) {
    val animatedValue by animateIntAsState(value)
    val progress by animateFloatAsState(value / max.toFloat())
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = typography.labelMedium, color = colorScheme.onSurfaceVariant)
        Text("$animatedValue / $max", style = typography.titleSmall)
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun AbiWarningsCard(
    warnings: List<LocalizedText>,
    modifier: Modifier = Modifier,
) {
    AbiCard(stringResource(Res.string.abitur_warnings), MaterialSymbols.Rounded.Warning, modifier, color = colorScheme.errorContainer.copy(0.7f)) {
        warnings.forEach { warning ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(MaterialSymbols.Rounded.Warning, null, Modifier.size(20.dp), tint = colorScheme.onErrorContainer)
                Text(warning.resolve(), style = typography.bodyMedium, color = colorScheme.onErrorContainer)
            }
        }
    }
}

@Composable
fun AbiCoursesCard(
    rules: AbiRuleSet,
    subjects: List<AbiSubject>,
    result: AbiResult,
    onCourseClick: (String) -> Unit,
    onPlan: (String) -> Unit,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val planPoints = stringResource(Res.string.abitur_plan_points)
    val includedState = stringResource(Res.string.abitur_state_included)
    val notIncludedState = stringResource(Res.string.abitur_state_not_included)
    val mandatoryState = stringResource(Res.string.abitur_state_mandatory)
    val estimatedState = stringResource(Res.string.abitur_state_estimated)
    val plannedState = stringResource(Res.string.abitur_state_planned)
    AbiCard(stringResource(Res.string.abitur_courses), MaterialSymbols.Rounded.Edit_calendar, modifier, onInfo) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.abitur_subject), Modifier.weight(1f), style = typography.labelLarge)
            repeat(4) { Text("Q${it + 1}", Modifier.width(44.dp), textAlign = TextAlign.Center, style = typography.labelLarge) }
        }
        subjects.forEach { subject ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(subject.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = stringResource(if (subject.isLk) Res.string.abitur_advanced_course else subject.group.label),
                        style = typography.bodySmall,
                        color = if (subject.isLk) colorScheme.primary else colorScheme.onSurfaceVariant,
                    )
                }
                subject.courses.forEachIndexed { slot, course ->
                    val key = courseKey(subject.id, slot)
                    val included = key in result.included
                    val mandatory = key in result.mandatory
                    val text = course?.points?.let { formatAbiPoints(it) } ?: "-"
                    AbiCell(
                        text = text,
                        included = included,
                        mandatory = mandatory,
                        estimated = course?.source == PointSource.ESTIMATED,
                        planned = course?.source == PointSource.PLANNED,
                        doubled = subject.id in result.doubled && slot < rules.lkDoubledSlots,
                        modifier =
                            Modifier
                                .onSecondaryClick { onPlan(key) }
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { if (course != null) onCourseClick(key) else onPlan(key) }
                                .semantics {
                                    contentDescription = "${subject.name}, Q${slot + 1}: $text"
                                    onLongClick(planPoints) {
                                        onPlan(key)
                                        true
                                    }
                                    stateDescription =
                                        listOfNotNull(
                                            if (included) includedState else notIncludedState,
                                            mandatoryState.takeIf { mandatory },
                                            estimatedState.takeIf { course?.source == PointSource.ESTIMATED },
                                            plannedState.takeIf { course?.source == PointSource.PLANNED },
                                        ).joinToString()
                                },
                    )
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.abitur_average), Modifier.weight(1f), style = typography.labelLarge)
            repeat(4) { slot ->
                val courses = subjects.mapNotNull { it.courses[slot] }
                val average = if (courses.isEmpty()) "-" else formatAbiAverage(courses.map { it.points }.average())
                EnhancedAnimatedContent(average, Modifier.width(44.dp), contentAlignment = Alignment.Center) { average ->
                    Text(
                        text = average,
                        modifier = Modifier.fillMaxWidth().alpha(if (courses.any { it.source == PointSource.ESTIMATED }) 0.5f else 1f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        style = typography.labelLarge,
                        fontFamily = FontFamilies.Sniglet,
                    )
                }
            }
        }
    }
}

@Composable
fun AbiExamsCard(
    rules: AbiRuleSet,
    subjects: List<AbiSubject>,
    result: AbiResult,
    config: AbiConfig,
    onSubjectClick: (Int) -> Unit,
    onPointsClick: (Int, Int) -> Unit,
    onBellChange: (Boolean) -> Unit,
    controlsVisible: () -> Boolean,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val factor = 300 / (result.exams.size * 15)
    AbiCard(stringResource(Res.string.abitur_exams), MaterialSymbols.Rounded.Gavel, modifier, onInfo) {
        val lastExams = remember(rules.examCount) { arrayOfNulls<AbiExam>(rules.examCount) }
        repeat(rules.examCount) { index ->
            val currentExam = result.exams.getOrNull(index)
            if (currentExam != null && index < lastExams.size) lastExams[index] = currentExam
            val isOptional = currentExam == null && index == result.exams.size && !rules.fifthOnlyBell
            EnhancedAnimatedVisibility(currentExam != null) {
                val exam = currentExam ?: lastExams.getOrNull(index) ?: return@EnhancedAnimatedVisibility
                val isBell = rules.usesBell(config) && index == 4
                val examResult by animateIntAsState(exam.result)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(exam.label, Modifier.width(44.dp), style = typography.titleSmall, color = colorScheme.primary)
                        Column(Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(enabled = !isBell) { onSubjectClick(index) },
                            ) {
                                EnhancedAnimatedContent(
                                    targetState = if (isBell) stringResource(Res.string.abitur_bell) else exam.subjectId?.let { id -> subjects.find { it.id == id }?.name },
                                    modifier = Modifier.weight(1f, fill = false),
                                ) { name ->
                                    Text(
                                        text = name ?: stringResource(Res.string.abitur_choose_subject),
                                        color = if (name == null) colorScheme.primary else colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                EnhancedAnimatedVisibility(!isBell) {
                                    Icon(MaterialSymbols.Rounded.Arrow_drop_down, null)
                                }
                            }
                            val form =
                                when {
                                    isBell -> stringResource(Res.string.abitur_form_bell)
                                    exam.part != null -> stringResource(Res.string.abitur_form_written_and_part, stringResource(exam.part.first.inlineLabel))
                                    exam.written -> stringResource(Res.string.abitur_form_written)
                                    else -> stringResource(Res.string.abitur_form_oral)
                                }
                            EnhancedAnimatedContent(form) { form ->
                                Text(
                                    text =
                                        stringResource(
                                            if (exam.estimated) Res.string.abitur_exam_summary_estimated else Res.string.abitur_exam_summary,
                                            form,
                                            formatAbiPoints(exam.points),
                                            factor,
                                        ),
                                    style = typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Text(examResult.toString(), fontFamily = FontFamilies.Sniglet, fontSize = 20.sp, modifier = Modifier.padding(start = 8.dp))
                    }
                    val chips =
                        if (isBell) {
                            listOf(Triple(Res.string.abitur_bell_paper, config.bellWritten, 0), Triple(Res.string.abitur_bell_colloquium, config.bellColloquium, 1))
                        } else {
                            exam.subjectId
                                ?.let { id ->
                                    listOfNotNull(
                                        Triple(if (exam.part != null) Res.string.abitur_written else Res.string.abitur_exam, config.examPoints[id], 0),
                                        exam.part?.let { Triple(it.first.label, config.partPoints[id], 2) },
                                        Triple(Res.string.abitur_additional_exam, config.extraPoints[id], 1).takeIf { exam.written },
                                    )
                                }.orEmpty()
                        }
                    EnhancedAnimatedContent(chips, contentKey = { chips -> chips.map { it.first } }) { chips ->
                        FlowRow(
                            modifier = Modifier.padding(start = 44.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            chips.forEach { [label, points, part] ->
                                AbiValueChip(stringResource(label), points) { onPointsClick(index, part) }
                            }
                        }
                    }
                }
            }
            EnhancedAnimatedVisibility(isOptional) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("P${index + 1}", Modifier.width(44.dp), style = typography.titleSmall, color = colorScheme.primary)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onSubjectClick(index) },
                    ) {
                        Text(stringResource(Res.string.abitur_choose_optional_subject), color = colorScheme.primary)
                        Icon(MaterialSymbols.Rounded.Arrow_drop_down, null)
                    }
                }
            }
        }
        if (rules.examCount == 5 && rules.bellPaperShare != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.abitur_bell_instead_of_fifth), Modifier.weight(1f))
                EnhancedSwitch(
                    checked = config.bell,
                    onCheckedChange = onBellChange,
                    contentDescription = stringResource(Res.string.abitur_bell_instead_of_fifth),
                    nativeFadeIn = true,
                    nativeVisible = controlsVisible,
                )
            }
        }
        Text(stringResource(Res.string.abitur_exam_subject_requirements), style = typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
        val complete = result.exams.none { it.subjectId == null && it.label != "BeLL" }
        result.examChecks.forEach { [label, fulfilled] ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EnhancedAnimatedContent(
                    targetState =
                        when {
                            fulfilled -> 0
                            complete -> 1
                            else -> 2
                        },
                    transitionSpec = { scaleIn() + fadeIn() togetherWith scaleOut() + fadeOut() },
                ) { state ->
                    Icon(
                        imageVector = listOf(MaterialSymbols.Rounded.Check_circle, MaterialSymbols.Rounded.Cancel, MaterialSymbols.Rounded.Radio_button_unchecked)[state],
                        contentDescription = stringResource(listOf(Res.string.abitur_check_fulfilled, Res.string.abitur_check_not_fulfilled, Res.string.abitur_check_open)[state]),
                        modifier = Modifier.size(20.dp),
                        tint = listOf(colorScheme.primary, colorScheme.error, colorScheme.onSurfaceVariant)[state],
                    )
                }
                Text(label.resolve(), style = typography.bodyMedium)
            }
        }
    }
}

@Composable
fun AbiTargetsCard(
    targets: List<Pair<Int, Int?>>,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val formats = LocalFormats.current
    AbiCard(stringResource(Res.string.abitur_targets), MaterialSymbols.Rounded.Target, modifier, onInfo) {
        Text(stringResource(Res.string.abitur_targets_text), style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
        targets.forEach { [tenths, needed] ->
            Row {
                Text(stringResource(Res.string.abitur_target_grade, formatTenths(tenths, formats)), Modifier.weight(1f))
                EnhancedAnimatedContent(needed) { needed ->
                    Text(
                        text =
                            when (needed) {
                                null -> stringResource(Res.string.abitur_target_unreachable)
                                0 -> stringResource(Res.string.abitur_target_secured)
                                else -> pluralStringResource(Res.plurals.points, needed, needed)
                            },
                        color = if (needed == null) colorScheme.error else colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
fun AbiLegend() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            Res.string.abitur_legend_included,
            Res.string.abitur_legend_mandatory,
            Res.string.abitur_legend_not_included,
            Res.string.abitur_legend_estimated,
            Res.string.abitur_legend_planned,
            Res.string.abitur_legend_doubled,
        ).forEachIndexed { index, label ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AbiCell(
                    text = "11",
                    included = index != 2,
                    mandatory = index == 1,
                    estimated = index == 3,
                    planned = index == 4,
                    doubled = index == 5,
                )
                Text(stringResource(label), style = typography.bodyMedium)
            }
        }
        Text(stringResource(Res.string.abitur_legend_tap), style = typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        Text(stringResource(Res.string.abitur_legend_long_press), style = typography.bodyMedium)
    }
}

@Composable
private fun AbiCell(
    text: String,
    included: Boolean,
    mandatory: Boolean,
    estimated: Boolean,
    planned: Boolean,
    doubled: Boolean,
    modifier: Modifier = Modifier,
) {
    val background by animateColorAsState(
        when {
            mandatory && included -> colorScheme.primary
            included -> colorScheme.primaryContainer
            else -> Color.Transparent
        },
    )
    val contentColor by animateColorAsState(
        when {
            mandatory && included -> colorScheme.onPrimary
            included -> colorScheme.onPrimaryContainer
            else -> colorScheme.onSurface
        },
    )
    val borderColor by animateColorAsState(if (planned) colorScheme.tertiary else colorScheme.outlineVariant)
    Box(Modifier.padding(4.dp).size(36.dp)) {
        Box(
            modifier =
                Modifier
                    .size(36.dp)
                    .then(modifier)
                    .clip(RoundedCornerShape(10.dp))
                    .background(background)
                    .border(if (planned) 2.dp else 1.dp, borderColor, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            EnhancedAnimatedContent(text, contentAlignment = Alignment.Center) { text ->
                Text(
                    text = text,
                    modifier = Modifier.alpha(if (estimated) 0.5f else 1f),
                    fontFamily = FontFamilies.Sniglet,
                    color = contentColor,
                )
            }
        }
        if (doubled) {
            Badge(
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 5.dp, y = (-5).dp),
                containerColor = colorScheme.tertiary,
                contentColor = colorScheme.onTertiary,
            ) {
                Text("2×", fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun AbiValueChip(
    label: String,
    value: Int?,
    onClick: () -> Unit,
) {
    val color by animateColorAsState(value?.let { gradeQualityColor(it / 15f) } ?: colorScheme.surfaceContainerHigh)
    val contentColor by animateColorAsState(if (value != null) Color.Black else colorScheme.onSurface)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = color,
        contentColor = contentColor,
        border = if (value == null) BorderStroke(1.dp, colorScheme.outline) else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(label, style = typography.labelLarge)
            EnhancedAnimatedContent(value) { value ->
                Text(value?.toString() ?: "-", fontFamily = FontFamilies.Sniglet)
            }
        }
    }
}

@Composable
private fun AbiCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onInfo: (() -> Unit)? = null,
    color: Color = colorScheme.surfaceContainerHighest.copy(0.7f),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth().padding(6.dp),
        shape = RoundedCornerShape(24.dp),
        color = color,
    ) {
        Column(
            modifier = Modifier.animateContentSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(icon, null, tint = colorScheme.primary)
                Text(title, style = typography.titleMedium, modifier = Modifier.weight(1f))
                if (onInfo != null) {
                    EnhancedIconButton(onClick = onInfo, modifier = Modifier.size(32.dp)) {
                        Icon(MaterialSymbols.Rounded.Info, stringResource(Res.string.abitur_explanation), tint = colorScheme.onSurfaceVariant)
                    }
                }
            }
            content()
        }
    }
}

@Composable
private fun formatAbiPoints(points: Float) = LocalFormats.current.decimal(points.roundToDecimals(1).toString().removeSuffix(".0"))

@Composable
private fun formatAbiAverage(average: Double) = (average * 100).roundToInt().let { LocalFormats.current.decimal("${it / 100}.${(it % 100).toString().padStart(2, '0')}") }
