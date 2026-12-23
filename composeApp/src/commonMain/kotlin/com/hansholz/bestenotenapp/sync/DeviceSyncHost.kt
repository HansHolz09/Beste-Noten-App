package com.hansholz.bestenotenapp.sync

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.viewModelScope
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.settings_device_sync_conflict_device
import bestenotenapp.composeapp.generated.resources.settings_device_sync_conflict_synced
import bestenotenapp.composeapp.generated.resources.settings_device_sync_conflict_text
import bestenotenapp.composeapp.generated.resources.settings_device_sync_conflict_title
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Devices
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

@Composable
fun DeviceSyncHost(viewModel: ViewModel) =
    kSafeProviderCompose(viewModel.kSafe) {
        val deviceSync = viewModel.deviceSync
        val hasUser = viewModel.user.value != null && !viewModel.isDemoAccount.value
        val items = deviceSyncItems(viewModel)
        SideEffect { deviceSync.items = if (hasUser) items else emptyList() }

        LaunchedEffect(Unit) {
            snapshotFlow { deviceSync.items.map { it.read() } }.collect { deviceSync.trackChanges() }
        }
        LaunchedEffect(deviceSync.changes) {
            if (deviceSync.changes == 0) return@LaunchedEffect
            delay(3.seconds)
            viewModel.viewModelScope.launch { viewModel.syncDevices() }
        }
        LaunchedEffect(hasUser, viewModel.studentId.value, items.map { it.available }, deviceSync.state.enabled, deviceSync.state.categories, viewModel.isUsingOfflineCache.value) {
            if (!hasUser || !deviceSync.state.enabled) return@LaunchedEffect
            delay(1.seconds)
            viewModel.viewModelScope.launch { viewModel.syncDevices(ask = true) }
        }

        EnhancedAlertDialog(
            visible = deviceSync.showConflictDialog,
            onDismissRequest = { deviceSync.showConflictDialog = false },
            icon = { Icon(MaterialSymbols.Rounded.Devices, null) },
            title = { Text(stringResource(Res.string.settings_device_sync_conflict_title)) },
            text = {
                Text(stringResource(Res.string.settings_device_sync_conflict_text, deviceSync.conflicts.map { stringResource(it.title) }.joinToString(", ")))
            },
            dismissButton = {
                EnhancedOutlinedButton(
                    onClick = {
                        deviceSync.answerConflict(useDeviceData = true)
                        viewModel.viewModelScope.launch { viewModel.syncDevices(ask = true, showToast = true) }
                    },
                ) {
                    Text(stringResource(Res.string.settings_device_sync_conflict_device))
                }
            },
            confirmButton = {
                EnhancedButton(
                    onClick = {
                        deviceSync.answerConflict(useDeviceData = false)
                        viewModel.viewModelScope.launch { viewModel.syncDevices(ask = true, showToast = true) }
                    },
                ) {
                    Text(stringResource(Res.string.settings_device_sync_conflict_synced))
                }
            },
        )
    }
