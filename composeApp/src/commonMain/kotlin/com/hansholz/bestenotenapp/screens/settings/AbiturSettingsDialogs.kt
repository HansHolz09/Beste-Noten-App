package com.hansholz.bestenotenapp.screens.settings

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.abitur_reset_text
import bestenotenapp.composeapp.generated.resources.abitur_reset_title
import bestenotenapp.composeapp.generated.resources.abitur_rule_set
import bestenotenapp.composeapp.generated.resources.abitur_rule_set_automatic
import bestenotenapp.composeapp.generated.resources.abitur_rule_set_automatic_text
import bestenotenapp.composeapp.generated.resources.abitur_rule_set_exact
import bestenotenapp.composeapp.generated.resources.abitur_rule_set_simplified
import bestenotenapp.composeapp.generated.resources.action_cancel
import bestenotenapp.composeapp.generated.resources.action_reset
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Gavel
import com.composables.icons.materialsymbols.rounded.Restart_alt
import com.hansholz.bestenotenapp.components.ListDialog
import com.hansholz.bestenotenapp.components.ListDialogOption
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.main.LocalAbiConfig
import com.hansholz.bestenotenapp.main.LocalGradeAverageUseWeighting
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiConfig
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiEvaluation
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiLeistungskursDialog
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiSubjectGroupDialog
import com.hansholz.bestenotenapp.screens.grades.abitur.abiRuleSet
import com.hansholz.bestenotenapp.screens.grades.abitur.abiRuleSetIds
import com.hansholz.bestenotenapp.screens.grades.abitur.defaultAbiRuleSetId
import com.hansholz.bestenotenapp.screens.grades.abitur.evaluateAbi
import com.hansholz.bestenotenapp.screens.grades.abitur.loadAbiData
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import com.hansholz.bestenotenapp.utils.resolve
import org.jetbrains.compose.resources.stringResource

@Composable
fun AbiturSettingsDialogs(
    settingsViewModel: SettingsViewModel,
    viewModel: ViewModel,
) = kSafeProviderCompose(viewModel.kSafe) {
    var abiConfig by LocalAbiConfig.current
    val gradeAverageUseWeighting by LocalGradeAverageUseWeighting.current

    val update: (AbiConfig) -> Unit = {
        abiConfig = it
        if (!viewModel.isDemoAccount.value) put("abiConfig_${viewModel.studentId.value}", it)
    }

    val subjectsNeeded = settingsViewModel.showAbiLeistungskursDialog || settingsViewModel.showAbiSubjectGroupDialog
    val evaluation by produceState<AbiEvaluation?>(null, subjectsNeeded, abiConfig) {
        if (!subjectsNeeded) return@produceState
        loadAbiData(viewModel)
        value = evaluateAbi(viewModel, abiConfig, gradeAverageUseWeighting, withTargets = false)
    }

    ListDialog(
        visible = settingsViewModel.showAbiRuleSetDialog,
        title = stringResource(Res.string.abitur_rule_set),
        icon = MaterialSymbols.Rounded.Gavel,
        options =
            listOf(
                ListDialogOption(
                    title = stringResource(Res.string.abitur_rule_set_automatic),
                    subtitle = stringResource(Res.string.abitur_rule_set_automatic_text, abiRuleSet(defaultAbiRuleSetId(viewModel.user.value?.school), 0).name.resolve()),
                ),
            ) +
                abiRuleSetIds.map { id ->
                    abiRuleSet(id, 0).let {
                        ListDialogOption(it.name.resolve(), stringResource(if (it.exact) Res.string.abitur_rule_set_exact else Res.string.abitur_rule_set_simplified))
                    }
                },
        selected = setOf(abiConfig.ruleSetId?.let { abiRuleSetIds.indexOf(it) + 1 } ?: 0),
        onSelect = {
            update(abiConfig.copy(ruleSetId = abiRuleSetIds.getOrNull(it - 1)))
            settingsViewModel.showAbiRuleSetDialog = false
        },
        onDismissRequest = { settingsViewModel.showAbiRuleSetDialog = false },
    )

    AbiLeistungskursDialog(
        visible = settingsViewModel.showAbiLeistungskursDialog,
        subjects = evaluation?.subjects.orEmpty(),
        lkCount = evaluation?.rules?.lkCount ?: 2,
        initialSelection = abiConfig.leistungskurse.orEmpty(),
        required = false,
        onConfirm = {
            update(abiConfig.copy(leistungskurse = it, setupDone = true))
            settingsViewModel.showAbiLeistungskursDialog = false
        },
        onDismissRequest = { settingsViewModel.showAbiLeistungskursDialog = false },
        isLoading = evaluation == null,
    )

    AbiSubjectGroupDialog(
        visible = settingsViewModel.showAbiSubjectGroupDialog,
        subjects = evaluation?.subjects.orEmpty(),
        overrides = abiConfig.subjectGroups,
        onAssign = { id, group ->
            update(abiConfig.copy(subjectGroups = if (group == null) abiConfig.subjectGroups - id else abiConfig.subjectGroups + (id to group)))
        },
        onDismissRequest = { settingsViewModel.showAbiSubjectGroupDialog = false },
        isLoading = evaluation == null,
    )

    EnhancedAlertDialog(
        visible = settingsViewModel.showAbiResetDialog,
        onDismissRequest = { settingsViewModel.showAbiResetDialog = false },
        icon = { Icon(MaterialSymbols.Rounded.Restart_alt, null) },
        title = { Text(stringResource(Res.string.abitur_reset_title)) },
        text = { Text(stringResource(Res.string.abitur_reset_text)) },
        dismissButton = {
            EnhancedOutlinedButton(onClick = { settingsViewModel.showAbiResetDialog = false }) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
        confirmButton = {
            EnhancedButton(
                onClick = {
                    update(AbiConfig())
                    settingsViewModel.showAbiResetDialog = false
                },
            ) {
                Text(stringResource(Res.string.action_reset))
            }
        },
    )
}
