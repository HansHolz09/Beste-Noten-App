package com.hansholz.bestenotenapp.screens.settings

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewModelScope
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_apply
import bestenotenapp.composeapp.generated.resources.action_cancel
import bestenotenapp.composeapp.generated.resources.action_continue
import bestenotenapp.composeapp.generated.resources.settings_device_sync_categories
import bestenotenapp.composeapp.generated.resources.settings_device_sync_delete
import bestenotenapp.composeapp.generated.resources.settings_device_sync_delete_confirm
import bestenotenapp.composeapp.generated.resources.settings_device_sync_delete_text
import bestenotenapp.composeapp.generated.resources.settings_import_weighting_mode_percent
import bestenotenapp.composeapp.generated.resources.settings_import_weighting_mode_text
import bestenotenapp.composeapp.generated.resources.settings_import_weighting_mode_title
import bestenotenapp.composeapp.generated.resources.settings_import_weighting_mode_weightings
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Balance
import com.composables.icons.materialsymbols.rounded.Delete
import com.composables.icons.materialsymbols.rounded.Devices
import com.hansholz.bestenotenapp.components.ListDialog
import com.hansholz.bestenotenapp.components.ListDialogOption
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.scrollableEdgeFade
import com.hansholz.bestenotenapp.main.LocalGradeWeightings
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.screens.grades.GradeAverageCalculator
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import com.hansholz.bestenotenapp.sync.SyncCategory
import com.hansholz.bestenotenapp.sync.title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun BackupDialogs(
    settingsViewModel: SettingsViewModel,
    viewModel: ViewModel,
) = kSafeProviderCompose(viewModel.kSafe) {
    val deviceSync = viewModel.deviceSync
    var gradeWeightings by LocalGradeWeightings.current
    var categories by remember(settingsViewModel.showDeviceSyncCategoriesDialog) { mutableStateOf(deviceSync.state.categories) }

    val importGradeWeights: (Boolean) -> Unit = { useWeighting ->
        settingsViewModel.importedGradeWeights?.let {
            gradeWeightings = it.copy(useWeighting = useWeighting)
            GradeAverageCalculator().saveStore(kSafe, gradeWeightings)
        }
        settingsViewModel.importedGradeWeights = null
    }

    ListDialog(
        visible = settingsViewModel.showDeviceSyncCategoriesDialog,
        title = stringResource(Res.string.settings_device_sync_categories),
        icon = MaterialSymbols.Rounded.Devices,
        options = SyncCategory.entries.map { ListDialogOption(stringResource(it.title)) },
        selected = categories.map { it.ordinal }.toSet(),
        onSelect = {
            val category = SyncCategory.entries[it]
            categories = if (category in categories) categories - category else categories + category
        },
        onDismissRequest = { settingsViewModel.showDeviceSyncCategoriesDialog = false },
        multiSelect = true,
        confirmText = stringResource(if (deviceSync.state.enabled) Res.string.action_apply else Res.string.action_continue),
        confirmEnabled = categories.isNotEmpty(),
        onConfirm = {
            settingsViewModel.showDeviceSyncCategoriesDialog = false
            deviceSync.setCategories(categories)
            if (!deviceSync.state.enabled) viewModel.viewModelScope.launch { viewModel.connectDeviceSync() }
        },
        dismissText = stringResource(Res.string.action_cancel),
    )

    EnhancedAlertDialog(
        visible = settingsViewModel.showDeviceSyncDeleteDialog,
        onDismissRequest = { settingsViewModel.showDeviceSyncDeleteDialog = false },
        icon = { Icon(MaterialSymbols.Rounded.Delete, null) },
        title = { Text(stringResource(Res.string.settings_device_sync_delete)) },
        text = {
            val scrollState = rememberScrollState()
            Text(stringResource(Res.string.settings_device_sync_delete_text), Modifier.scrollableEdgeFade(scrollState).verticalScroll(scrollState))
        },
        dismissButton = {
            EnhancedOutlinedButton(onClick = { settingsViewModel.showDeviceSyncDeleteDialog = false }) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
        confirmButton = {
            EnhancedButton(
                onClick = {
                    settingsViewModel.showDeviceSyncDeleteDialog = false
                    viewModel.viewModelScope.launch {
                        settingsViewModel.deviceSyncInProgress = true
                        viewModel.deleteSyncedData()
                        settingsViewModel.deviceSyncInProgress = false
                    }
                },
            ) {
                Text(stringResource(Res.string.settings_device_sync_delete_confirm))
            }
        },
    )

    EnhancedAlertDialog(
        visible = settingsViewModel.importedGradeWeights != null,
        onDismissRequest = { settingsViewModel.importedGradeWeights = null },
        icon = { Icon(MaterialSymbols.Rounded.Balance, null) },
        title = { Text(stringResource(Res.string.settings_import_weighting_mode_title)) },
        text = { Text(stringResource(Res.string.settings_import_weighting_mode_text)) },
        dismissButton = {
            EnhancedOutlinedButton(onClick = { importGradeWeights(false) }) {
                Text(stringResource(Res.string.settings_import_weighting_mode_percent))
            }
        },
        confirmButton = {
            EnhancedButton(onClick = { importGradeWeights(true) }) {
                Text(stringResource(Res.string.settings_import_weighting_mode_weightings))
            }
        },
    )
}
