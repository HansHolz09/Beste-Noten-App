package com.hansholz.bestenotenapp.screens.settings

import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_cancel
import bestenotenapp.composeapp.generated.resources.action_save
import bestenotenapp.composeapp.generated.resources.settings_export
import bestenotenapp.composeapp.generated.resources.settings_export_abitur_calculator
import bestenotenapp.composeapp.generated.resources.settings_export_app_settings
import bestenotenapp.composeapp.generated.resources.settings_export_entry_types
import bestenotenapp.composeapp.generated.resources.settings_export_grade_weightings
import bestenotenapp.composeapp.generated.resources.settings_export_grades_from_years
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Archive
import com.hansholz.bestenotenapp.api.models.Year
import com.hansholz.bestenotenapp.components.PreferenceItem
import com.hansholz.bestenotenapp.components.PreferencePosition
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedCheckbox
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.scrollableEdgeFade
import com.hansholz.bestenotenapp.main.LocalAbiConfig
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.screens.grades.abitur.hasSecondaryTwo
import com.hansholz.bestenotenapp.utils.formateDate
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExportConfigDialog(
    settingsViewModel: SettingsViewModel,
    viewModel: ViewModel,
) {
    val vibrator = rememberEnhancedVibrator()

    var appSettings by retain { mutableStateOf(true) }
    var gradeWeights by retain { mutableStateOf(true) }
    var homeworkTypes by retain { mutableStateOf(true) }
    val showAbiConfig = hasSecondaryTwo(viewModel)
    var abiConfig by retain { mutableStateOf(showAbiConfig) }
    val currentAbiConfig by LocalAbiConfig.current
    val gradeYears = retain { mutableStateListOf<Year>() }

    var yearsLoading by remember { mutableStateOf(false) }

    LaunchedEffect(settingsViewModel.showExportConfigDialog) {
        if (settingsViewModel.showExportConfigDialog) {
            if (viewModel.years.isEmpty()) {
                yearsLoading = true
                viewModel.loadYears()
                yearsLoading = false
            }
        }
    }

    EnhancedAlertDialog(
        visible = settingsViewModel.showExportConfigDialog,
        onDismissRequest = { settingsViewModel.showExportConfigDialog = false },
        confirmButton = {
            EnhancedButton(
                onClick = {
                    settingsViewModel.viewModelScope.launch {
                        settingsViewModel.isExporting = true
                        settingsViewModel.exportAsJson(
                            viewModel = viewModel,
                            appSettings = appSettings,
                            gradeWeights = gradeWeights,
                            homeworkTypes = homeworkTypes,
                            abiConfig = currentAbiConfig.takeIf { abiConfig && showAbiConfig },
                            gradeYears = gradeYears.sortedBy { it.id },
                        )
                        settingsViewModel.isExporting = false
                        settingsViewModel.showExportConfigDialog = false
                    }
                },
                enabled =
                    !settingsViewModel.isExporting &&
                        (appSettings || gradeWeights || homeworkTypes || (abiConfig && showAbiConfig) || gradeYears.isNotEmpty()),
            ) {
                Text(stringResource(Res.string.action_save))
            }
        },
        dismissButton = {
            EnhancedOutlinedButton(
                onClick = {
                    settingsViewModel.showExportConfigDialog = false
                },
            ) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
        icon = { Icon(MaterialSymbols.Rounded.Archive, null) },
        title = { Text(stringResource(Res.string.settings_export)) },
        text = {
            EnhancedAnimatedContent(settingsViewModel.isExporting) { isExporting ->
                if (isExporting) {
                    Box(Modifier.fillMaxWidth().padding(40.dp)) {
                        ContainedLoadingIndicator(Modifier.align(Alignment.Center))
                    }
                } else {
                    val listState = rememberLazyListState()
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.scrollableEdgeFade(listState),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        item {
                            val title = stringResource(Res.string.settings_export_app_settings)
                            PreferenceItem(
                                title = title,
                                position = PreferencePosition.Top,
                                onClick = {
                                    appSettings = !appSettings
                                    vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                },
                                trailingContent = {
                                    EnhancedCheckbox(
                                        checked = appSettings,
                                        onCheckedChange = { appSettings = it },
                                        modifier = Modifier.size(24.dp).semantics { contentDescription = title },
                                    )
                                },
                                backgroundColor = colorScheme.surfaceContainerLow,
                            )
                        }
                        item {
                            val title = stringResource(Res.string.settings_export_grade_weightings)
                            PreferenceItem(
                                title = title,
                                position = PreferencePosition.Middle,
                                onClick = {
                                    gradeWeights = !gradeWeights
                                    vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                },
                                trailingContent = {
                                    EnhancedCheckbox(
                                        checked = gradeWeights,
                                        onCheckedChange = { gradeWeights = it },
                                        modifier = Modifier.size(24.dp).semantics { contentDescription = title },
                                    )
                                },
                                backgroundColor = colorScheme.surfaceContainerLow,
                            )
                        }
                        item {
                            val title = stringResource(Res.string.settings_export_entry_types)
                            PreferenceItem(
                                title = title,
                                position = if (showAbiConfig) PreferencePosition.Middle else PreferencePosition.Bottom,
                                onClick = {
                                    homeworkTypes = !homeworkTypes
                                    vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                },
                                trailingContent = {
                                    EnhancedCheckbox(
                                        checked = homeworkTypes,
                                        onCheckedChange = { homeworkTypes = it },
                                        modifier = Modifier.size(24.dp).semantics { contentDescription = title },
                                    )
                                },
                                backgroundColor = colorScheme.surfaceContainerLow,
                            )
                        }
                        if (showAbiConfig) {
                            item {
                                val title = stringResource(Res.string.settings_export_abitur_calculator)
                                PreferenceItem(
                                    title = title,
                                    position = PreferencePosition.Bottom,
                                    onClick = {
                                        abiConfig = !abiConfig
                                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                    },
                                    trailingContent = {
                                        EnhancedCheckbox(
                                            checked = abiConfig,
                                            onCheckedChange = { abiConfig = it },
                                            modifier = Modifier.size(24.dp).semantics { contentDescription = title },
                                        )
                                    },
                                    backgroundColor = colorScheme.surfaceContainerLow,
                                )
                            }
                        }
                        item {
                            Text(
                                text = stringResource(Res.string.settings_export_grades_from_years),
                                style = typography.titleMedium,
                                modifier = Modifier.padding(top = 24.dp, bottom = 16.dp),
                            )
                        }
                        item {
                            EnhancedAnimatedVisibility(
                                visible = yearsLoading,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                Box(Modifier.fillMaxWidth().padding(16.dp)) {
                                    ContainedLoadingIndicator(Modifier.align(Alignment.Center))
                                }
                            }
                        }
                        item {
                            EnhancedAnimatedVisibility(
                                visible = !yearsLoading && viewModel.years.isNotEmpty(),
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    viewModel.years.forEachIndexed { index, year ->
                                        val title = "${year.name} (${formateDate(year.from)} - ${formateDate(year.to)})"
                                        PreferenceItem(
                                            title = title,
                                            position =
                                                when {
                                                    viewModel.years.size == 1 -> PreferencePosition.Single
                                                    index == 0 -> PreferencePosition.Top
                                                    index == viewModel.years.lastIndex -> PreferencePosition.Bottom
                                                    else -> PreferencePosition.Middle
                                                },
                                            onClick = {
                                                if (gradeYears.contains(year)) gradeYears.remove(year) else gradeYears.add(year)
                                                vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                            },
                                            trailingContent = {
                                                EnhancedCheckbox(
                                                    checked = gradeYears.contains(year),
                                                    onCheckedChange = { if (it) gradeYears.add(year) else gradeYears.remove(year) },
                                                    modifier = Modifier.size(24.dp).semantics { contentDescription = title },
                                                )
                                            },
                                            backgroundColor = colorScheme.surfaceContainerLow,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
    )
}
