package com.hansholz.bestenotenapp.screens.grades.abitur

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.abitur_additional_exam
import bestenotenapp.composeapp.generated.resources.abitur_additional_exam_text
import bestenotenapp.composeapp.generated.resources.abitur_bell_colloquium
import bestenotenapp.composeapp.generated.resources.abitur_bell_paper
import bestenotenapp.composeapp.generated.resources.abitur_exam
import bestenotenapp.composeapp.generated.resources.abitur_exam_courses_required
import bestenotenapp.composeapp.generated.resources.abitur_exam_parts_text
import bestenotenapp.composeapp.generated.resources.abitur_exam_points_title
import bestenotenapp.composeapp.generated.resources.abitur_exam_subject_fulfills
import bestenotenapp.composeapp.generated.resources.abitur_exam_subject_never
import bestenotenapp.composeapp.generated.resources.abitur_exam_subject_not_third
import bestenotenapp.composeapp.generated.resources.abitur_exam_subject_open_checks
import bestenotenapp.composeapp.generated.resources.abitur_exam_subject_title
import bestenotenapp.composeapp.generated.resources.abitur_exam_subject_used
import bestenotenapp.composeapp.generated.resources.abitur_no_courses
import bestenotenapp.composeapp.generated.resources.abitur_open_settings
import bestenotenapp.composeapp.generated.resources.abitur_plan_dialog_text
import bestenotenapp.composeapp.generated.resources.abitur_remove
import bestenotenapp.composeapp.generated.resources.abitur_written
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Edit_calendar
import com.composables.icons.materialsymbols.rounded.Gavel
import com.composables.icons.materialsymbols.rounded.School
import com.composables.icons.materialsymbols.rounded.Settings
import com.dokar.sonner.Toast
import com.dokar.sonner.ToastType
import com.hansholz.bestenotenapp.components.EmptyStateMessage
import com.hansholz.bestenotenapp.components.ListDialog
import com.hansholz.bestenotenapp.components.ListDialogOption
import com.hansholz.bestenotenapp.components.MasonryItem
import com.hansholz.bestenotenapp.components.MasonryLanePolicy
import com.hansholz.bestenotenapp.components.StableAdaptiveMasonry
import com.hansholz.bestenotenapp.components.StableMasonryState
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.main.LocalAbiConfig
import com.hansholz.bestenotenapp.main.LocalGradeWeightings
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import com.hansholz.bestenotenapp.theme.LocalAnimationsEnabled
import com.hansholz.bestenotenapp.utils.joinToText
import com.hansholz.bestenotenapp.utils.localizedText
import com.hansholz.bestenotenapp.utils.resolve
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AbiturPage(
    viewModel: ViewModel,
    scrollState: ScrollState,
    contentPadding: PaddingValues,
    userScrollEnabled: Boolean,
    active: Boolean,
    visible: Boolean,
    controlsVisible: () -> Boolean,
    onOpenSettings: () -> Unit,
) = kSafeProviderCompose(viewModel.kSafe) {
    val abiturViewModel = viewModel { AbiturViewModel() }
    val vibrator = rememberEnhancedVibrator()
    var abiConfig by LocalAbiConfig.current
    val gradeWeightings by LocalGradeWeightings.current
    val animationsEnabled by LocalAnimationsEnabled.current
    val masonryState = remember { StableMasonryState() }

    val update: (AbiConfig) -> Unit = {
        abiConfig = it
        if (!viewModel.isDemoAccount.value) put("abiConfig_${viewModel.studentId.value}", it)
    }

    LaunchedEffect(active) {
        if (active && (abiturViewModel.isLoading || !abiConfig.setupDone)) abiturViewModel.loadData(viewModel, abiConfig)
    }
    val calculationConfig = remember(abiConfig) { abiConfig.copy(introSeen = false) }
    LaunchedEffect(abiturViewModel.isLoading, calculationConfig, gradeWeightings) {
        if (abiturViewModel.isLoading) return@LaunchedEffect
        snapshotFlow { viewModel.gradeCollections.toList() to viewModel.currentTimetable.value }.collectLatest {
            abiturViewModel.evaluation = evaluateAbi(viewModel, calculationConfig, gradeWeightings)
        }
    }

    val evaluation = abiturViewModel.evaluation
    EnhancedAnimatedContent(
        targetState =
            when {
                evaluation == null -> 0
                evaluation.subjects.isEmpty() -> 1
                else -> 2
            },
    ) { state ->
        when (state) {
            0 -> {
                Box(Modifier.padding(contentPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (visible) ContainedLoadingIndicator()
                }
            }

            1 -> {
                EmptyStateMessage(
                    title = stringResource(Res.string.abitur_no_courses),
                    icon = MaterialSymbols.Rounded.School,
                    modifier = Modifier.padding(contentPadding),
                )
            }

            else -> {
                val (rules, subjects, result, targets) = evaluation ?: return@EnhancedAnimatedContent
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(scrollState, userScrollEnabled)
                            .padding(contentPadding)
                            .padding(horizontal = 6.dp),
                ) {
                    EnhancedAnimatedVisibility(!abiConfig.introSeen) {
                        AbiIntroCard(onDismiss = { update(abiConfig.copy(introSeen = true)) })
                    }
                    LookaheadScope {
                        val masonryLookaheadScope = this
                        StableAdaptiveMasonry(
                            minColumnWidth = 380.dp,
                            state = masonryState,
                            lanePolicy = MasonryLanePolicy.StableBalanced,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            MasonryItem("summary", masonryLookaheadScope, animationsEnabled && active) {
                                AbiSummaryCard(
                                    rules = rules,
                                    result = result,
                                    onInfo = {
                                        abiturViewModel.infoIndex = 0
                                        abiturViewModel.showInfoDialog = true
                                    },
                                )
                            }
                            if (result.warnings.isNotEmpty()) {
                                MasonryItem("warnings", masonryLookaheadScope, animationsEnabled && active) {
                                    AbiWarningsCard(result.warnings)
                                }
                            }
                            MasonryItem("courses", masonryLookaheadScope, animationsEnabled && active) {
                                AbiCoursesCard(
                                    rules = rules,
                                    subjects = subjects,
                                    result = result,
                                    onCourseClick = { key ->
                                        val currentResult = abiturViewModel.evaluation?.result ?: return@AbiCoursesCard
                                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                        when (key) {
                                            in currentResult.mandatory -> {
                                                viewModel.toaster.show(Toast(message = localizedText(Res.string.abitur_exam_courses_required), type = ToastType.Info))
                                            }

                                            in abiConfig.included -> {
                                                update(abiConfig.copy(included = abiConfig.included - key))
                                            }

                                            in abiConfig.excluded -> {
                                                update(abiConfig.copy(excluded = abiConfig.excluded - key))
                                            }

                                            in currentResult.included -> {
                                                update(abiConfig.copy(excluded = abiConfig.excluded + key))
                                            }

                                            else -> {
                                                update(abiConfig.copy(included = abiConfig.included + key))
                                            }
                                        }
                                    },
                                    onPlan = { key ->
                                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                        abiturViewModel.planKey = key
                                        abiturViewModel.showPlanDialog = true
                                    },
                                    onInfo = {
                                        abiturViewModel.infoIndex = 1
                                        abiturViewModel.showInfoDialog = true
                                    },
                                )
                            }
                            MasonryItem("exams", masonryLookaheadScope, animationsEnabled && active) {
                                AbiExamsCard(
                                    rules = rules,
                                    subjects = subjects,
                                    result = result,
                                    config = abiConfig,
                                    onSubjectClick = { index ->
                                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                        abiturViewModel.examIndex = index
                                        if (index < rules.lkCount) {
                                            abiturViewModel.suggestedLeistungskurse = abiConfig.leistungskurse.orEmpty()
                                            abiturViewModel.showLeistungskursDialog = true
                                        } else {
                                            abiturViewModel.showExamSubjectDialog = true
                                        }
                                    },
                                    onPointsClick = { index, part ->
                                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                        abiturViewModel.examIndex = index
                                        abiturViewModel.examPart = part
                                        abiturViewModel.showExamPointsDialog = true
                                    },
                                    onBellChange = { update(abiConfig.copy(bell = it, examSubjects = if (it) abiConfig.examSubjects - 4 else abiConfig.examSubjects)) },
                                    controlsVisible = controlsVisible,
                                    onInfo = {
                                        abiturViewModel.infoIndex = 2
                                        abiturViewModel.showInfoDialog = true
                                    },
                                )
                            }
                            if (targets.isNotEmpty()) {
                                MasonryItem("targets", masonryLookaheadScope, animationsEnabled && active) {
                                    AbiTargetsCard(targets, onInfo = {
                                        abiturViewModel.infoIndex = 3
                                        abiturViewModel.showInfoDialog = true
                                    })
                                }
                            }
                        }
                    }
                    Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        EnhancedOutlinedButton(onClick = onOpenSettings) {
                            Icon(MaterialSymbols.Rounded.Settings, null, Modifier.padding(end = 8.dp).size(18.dp))
                            Text(stringResource(Res.string.abitur_open_settings))
                        }
                    }
                }
            }
        }
    }

    evaluation?.let { AbiturDialogs(abiturViewModel, it, abiConfig, update) }
}

@Composable
private fun AbiturDialogs(
    abiturViewModel: AbiturViewModel,
    evaluation: AbiEvaluation,
    config: AbiConfig,
    update: (AbiConfig) -> Unit,
) {
    val (rules, subjects, result) = evaluation
    val planKey = abiturViewModel.planKey
    val examIndex = abiturViewModel.examIndex

    AbiPointsDialog(
        visible = abiturViewModel.showPlanDialog,
        title = "${subjects.find { it.id == planKey.substringBefore("|").toInt() }?.name.orEmpty()} · Q${planKey.substringAfter("|").toInt() + 1}",
        icon = MaterialSymbols.Rounded.Edit_calendar,
        value = config.planned[planKey],
        onSelect = {
            update(config.copy(planned = if (it == null) config.planned - planKey else config.planned + (planKey to it)))
            abiturViewModel.showPlanDialog = false
        },
        onDismissRequest = { abiturViewModel.showPlanDialog = false },
        text = stringResource(Res.string.abitur_plan_dialog_text),
    )

    val isBell = config.bell && examIndex == 4 && abiturViewModel.examPart < 2
    val examPart = abiturViewModel.examPart
    val exam = result.exams.getOrNull(examIndex)
    AbiPointsDialog(
        visible = abiturViewModel.showExamPointsDialog,
        title =
            stringResource(
                Res.string.abitur_exam_points_title,
                when {
                    isBell -> stringResource(listOf(Res.string.abitur_bell_paper, Res.string.abitur_bell_colloquium)[examPart])
                    examPart == 2 -> exam?.part?.let { stringResource(it.first.label) }.orEmpty()
                    examPart == 1 -> stringResource(Res.string.abitur_additional_exam)
                    exam?.part != null -> stringResource(Res.string.abitur_written)
                    else -> stringResource(Res.string.abitur_exam)
                },
                exam?.label.orEmpty(),
            ),
        icon = MaterialSymbols.Rounded.Gavel,
        value =
            when {
                isBell -> if (examPart == 0) config.bellWritten else config.bellColloquium
                examPart == 0 -> exam?.subjectId?.let(config.examPoints::get)
                examPart == 1 -> exam?.subjectId?.let(config.extraPoints::get)
                else -> exam?.subjectId?.let(config.partPoints::get)
            },
        onSelect = { points ->
            val id = exam?.subjectId
            update(
                when {
                    isBell && examPart == 0 -> config.copy(bellWritten = points)
                    isBell -> config.copy(bellColloquium = points)
                    id == null -> config
                    examPart == 0 -> config.copy(examPoints = if (points == null) config.examPoints - id else config.examPoints + (id to points))
                    examPart == 1 -> config.copy(extraPoints = if (points == null) config.extraPoints - id else config.extraPoints + (id to points))
                    else -> config.copy(partPoints = if (points == null) config.partPoints - id else config.partPoints + (id to points))
                },
            )
            abiturViewModel.showExamPointsDialog = false
        },
        onDismissRequest = { abiturViewModel.showExamPointsDialog = false },
        text =
            when {
                isBell -> {
                    null
                }

                examPart == 1 -> {
                    stringResource(Res.string.abitur_additional_exam_text)
                }

                exam?.part != null -> {
                    val [part, weight] = exam.part
                    stringResource(
                        Res.string.abitur_exam_parts_text,
                        100 - (weight * 100).roundToInt(),
                        stringResource(part.inlineLabel),
                        (weight * 100).roundToInt(),
                    )
                }

                else -> {
                    null
                }
            },
    )

    val otherExamSubjects =
        (rules.lkCount until rules.examCount)
            .filter { it != examIndex && !(config.bell && it == 4) }
            .mapNotNull { index -> config.examSubjects[index]?.let { index to it } }
            .toMap()
    val groupsWithout = (subjects.filter { it.isLk } + otherExamSubjects.values.mapNotNull { id -> subjects.find { it.id == id } }).map { it.group }
    val openChecks = abiExamChecks(rules, groupsWithout).filter { !it.second }.map { it.first }
    val examOptions =
        subjects
            .filter { !it.isLk }
            .map { subject ->
                val usedAt = otherExamSubjects.entries.find { it.value == subject.id }?.key
                val allowedAsP3 = examIndex != 2 || rules.p3Groups?.contains(subject.group) != false
                val allowed = rules.sportExam || subject.group != SubjectGroup.SPORT
                val fulfills = abiExamChecks(rules, groupsWithout + subject.group).filter { it.second && it.first in openChecks }.map { it.first }
                subject to
                    ListDialogOption(
                        title = subject.name,
                        subtitle =
                            when {
                                usedAt != null -> stringResource(Res.string.abitur_exam_subject_used, usedAt + 1)
                                !allowed -> stringResource(Res.string.abitur_exam_subject_never)
                                !allowedAsP3 -> stringResource(Res.string.abitur_exam_subject_not_third)
                                fulfills.isNotEmpty() -> localizedText(Res.string.abitur_exam_subject_fulfills, subject.group.label, fulfills.joinToText()).resolve()
                                else -> stringResource(subject.group.label)
                            },
                        enabled = usedAt == null && allowed && allowedAsP3,
                    )
            }.sortedBy { !it.second.enabled }
    ListDialog(
        visible = abiturViewModel.showExamSubjectDialog,
        title = stringResource(Res.string.abitur_exam_subject_title, examIndex + 1),
        icon = MaterialSymbols.Rounded.Gavel,
        options = examOptions.map { it.second },
        selected = setOf(examOptions.indexOfFirst { it.first.id == config.examSubjects[examIndex] }),
        onSelect = {
            update(config.copy(examSubjects = config.examSubjects + (examIndex to examOptions[it].first.id)))
            abiturViewModel.showExamSubjectDialog = false
        },
        onDismissRequest = { abiturViewModel.showExamSubjectDialog = false },
        text = if (openChecks.isNotEmpty()) stringResource(Res.string.abitur_exam_subject_open_checks, openChecks.joinToText().resolve()) else null,
        dismissText = if (config.examSubjects[examIndex] != null) stringResource(Res.string.abitur_remove) else null,
        onDismissClick = {
            update(config.copy(examSubjects = config.examSubjects - examIndex))
            abiturViewModel.showExamSubjectDialog = false
        },
    )

    AbiLeistungskursDialog(
        visible = abiturViewModel.showLeistungskursDialog,
        subjects = subjects,
        lkCount = rules.lkCount,
        initialSelection = abiturViewModel.suggestedLeistungskurse,
        required = !config.setupDone,
        onConfirm = {
            update(config.copy(leistungskurse = it, setupDone = true))
            abiturViewModel.showLeistungskursDialog = false
        },
        onDismissRequest = { abiturViewModel.showLeistungskursDialog = false },
    )

    val infoIndex = abiturViewModel.infoIndex
    AbiInfoDialog(
        visible = abiturViewModel.showInfoDialog,
        title = stringResource(abiInfoTitles[infoIndex]),
        sections = abiInfoSections(infoIndex, rules, result.exams),
        onDismissRequest = { abiturViewModel.showInfoDialog = false },
        header = if (infoIndex == 1) ({ AbiLegend() }) else null,
    )
}
