package com.hansholz.bestenotenapp.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_cancel
import bestenotenapp.composeapp.generated.resources.login_demo_average
import bestenotenapp.composeapp.generated.resources.login_demo_average_summary
import bestenotenapp.composeapp.generated.resources.login_demo_current_semester
import bestenotenapp.composeapp.generated.resources.login_demo_first_semester
import bestenotenapp.composeapp.generated.resources.login_demo_grade
import bestenotenapp.composeapp.generated.resources.login_demo_grade_count
import bestenotenapp.composeapp.generated.resources.login_demo_grade_count_few
import bestenotenapp.composeapp.generated.resources.login_demo_grade_count_many
import bestenotenapp.composeapp.generated.resources.login_demo_grade_count_normal
import bestenotenapp.composeapp.generated.resources.login_demo_grade_level
import bestenotenapp.composeapp.generated.resources.login_demo_grade_lower_secondary
import bestenotenapp.composeapp.generated.resources.login_demo_grade_upper_secondary
import bestenotenapp.composeapp.generated.resources.login_demo_previous_years
import bestenotenapp.composeapp.generated.resources.login_demo_second_semester
import bestenotenapp.composeapp.generated.resources.login_demo_start
import bestenotenapp.composeapp.generated.resources.login_demo_state
import bestenotenapp.composeapp.generated.resources.login_demo_title
import bestenotenapp.composeapp.generated.resources.login_demo_variation
import bestenotenapp.composeapp.generated.resources.login_demo_vocational_gymnasium
import bestenotenapp.composeapp.generated.resources.login_demo_years
import bestenotenapp.composeapp.generated.resources.points
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Tune
import com.hansholz.bestenotenapp.components.PreferenceItem
import com.hansholz.bestenotenapp.components.PreferencePosition
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAlertDialog
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedDropdownMenu
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedSlider
import com.hansholz.bestenotenapp.components.enhanced.EnhancedSwitch
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.scrollableEdgeFade
import com.hansholz.bestenotenapp.data.DemoOptions
import com.hansholz.bestenotenapp.utils.federalStates
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun DemoOptionsDialog(
    visible: Boolean,
    options: DemoOptions,
    onOptionsChange: (DemoOptions) -> Unit,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val vibrator = rememberEnhancedVibrator()
    var stateMenuExpanded by remember(visible) { mutableStateOf(false) }
    val sliderModifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp)

    EnhancedAlertDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        maxWidth = 440.dp,
        icon = { Icon(MaterialSymbols.Rounded.Tune, null) },
        title = { Text(stringResource(Res.string.login_demo_title)) },
        text = {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier.scrollableEdgeFade(scrollState).verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                PreferenceItem(
                    title = stringResource(Res.string.login_demo_grade_level),
                    subtitle =
                        stringResource(
                            if (options.grade >= 11) Res.string.login_demo_grade_upper_secondary else Res.string.login_demo_grade_lower_secondary,
                            options.grade,
                        ),
                    position = PreferencePosition.Top,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        EnhancedSlider(
                            value = options.grade,
                            onValueChange = { onOptionsChange(options.copy(grade = it, previousYears = options.previousYears.coerceAtMost(DemoOptions.maxPreviousYears(it)))) },
                            valueRange = 5..13,
                            contentDescription = stringResource(Res.string.login_demo_grade_level),
                            stateDescription = stringResource(Res.string.login_demo_grade, options.grade),
                            modifier = sliderModifier,
                        )
                    },
                )
                PreferenceItem(
                    title = stringResource(Res.string.login_demo_current_semester),
                    position = PreferencePosition.Middle,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        DemoSegmentedRow(
                            labels = listOf(stringResource(Res.string.login_demo_first_semester), stringResource(Res.string.login_demo_second_semester)),
                            selected = if (options.secondHalf) 1 else 0,
                            modifier = sliderModifier,
                        ) {
                            onOptionsChange(options.copy(secondHalf = it == 1))
                        }
                    },
                )
                PreferenceItem(
                    title = stringResource(Res.string.login_demo_previous_years),
                    subtitle = pluralStringResource(Res.plurals.login_demo_years, options.previousYears, options.previousYears),
                    position = PreferencePosition.Middle,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        EnhancedSlider(
                            value = options.previousYears,
                            onValueChange = { onOptionsChange(options.copy(previousYears = it)) },
                            valueRange = 0..DemoOptions.maxPreviousYears(options.grade),
                            contentDescription = stringResource(Res.string.login_demo_previous_years),
                            stateDescription = options.previousYears.toString(),
                            modifier = sliderModifier,
                        )
                    },
                )
                PreferenceItem(
                    title = stringResource(Res.string.login_demo_average),
                    subtitle =
                        stringResource(
                            Res.string.login_demo_average_summary,
                            pluralStringResource(Res.plurals.points, options.averagePoints, options.averagePoints),
                            ((17 - options.averagePoints) / 3f).roundToInt().coerceIn(1, 6),
                        ),
                    position = PreferencePosition.Middle,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        EnhancedSlider(
                            value = options.averagePoints,
                            onValueChange = { onOptionsChange(options.copy(averagePoints = it)) },
                            valueRange = 0..15,
                            contentDescription = stringResource(Res.string.login_demo_average),
                            stateDescription = pluralStringResource(Res.plurals.points, options.averagePoints, options.averagePoints),
                            modifier = sliderModifier,
                        )
                    },
                )
                PreferenceItem(
                    title = stringResource(Res.string.login_demo_variation),
                    subtitle = "± ${pluralStringResource(Res.plurals.points, options.variation, options.variation)}",
                    position = PreferencePosition.Middle,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        EnhancedSlider(
                            value = options.variation,
                            onValueChange = { onOptionsChange(options.copy(variation = it)) },
                            valueRange = 0..6,
                            contentDescription = stringResource(Res.string.login_demo_variation),
                            stateDescription = pluralStringResource(Res.plurals.points, options.variation, options.variation),
                            modifier = sliderModifier,
                        )
                    },
                )
                PreferenceItem(
                    title = stringResource(Res.string.login_demo_grade_count),
                    position = PreferencePosition.Middle,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        DemoSegmentedRow(
                            labels =
                                listOf(
                                    stringResource(Res.string.login_demo_grade_count_few),
                                    stringResource(Res.string.login_demo_grade_count_normal),
                                    stringResource(Res.string.login_demo_grade_count_many),
                                ),
                            selected = options.gradeAmount,
                            modifier = sliderModifier,
                        ) {
                            onOptionsChange(options.copy(gradeAmount = it))
                        }
                    },
                )
                PreferenceItem(
                    title = stringResource(Res.string.login_demo_state),
                    subtitle = stringResource(federalStates.getValue(options.state)),
                    position = PreferencePosition.Middle,
                    onClick = {
                        if (!stateMenuExpanded) {
                            stateMenuExpanded = true
                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                        }
                    },
                    backgroundColor = colorScheme.surfaceContainerLow,
                    trailingContent = {
                        EnhancedDropdownMenu(
                            expanded = stateMenuExpanded,
                            onDismissRequest = { stateMenuExpanded = false },
                            options = DemoOptions.states.map { stringResource(federalStates.getValue(it)) },
                            selectedIndex = DemoOptions.states.indexOf(options.state),
                            onSelect = { onOptionsChange(options.copy(state = DemoOptions.states[it])) },
                        )
                    },
                )
                PreferenceItem(
                    title = stringResource(Res.string.login_demo_vocational_gymnasium),
                    position = PreferencePosition.Bottom,
                    onClick = {
                        onOptionsChange(options.copy(vocational = !options.vocational))
                        vibrator.enhancedVibrateN(if (options.vocational) EnhancedVibrations.TOGGLE_OFF else EnhancedVibrations.TOGGLE_ON)
                    },
                    backgroundColor = colorScheme.surfaceContainerLow,
                    trailingContent = {
                        EnhancedSwitch(
                            checked = options.vocational,
                            onCheckedChange = { onOptionsChange(options.copy(vocational = it)) },
                            contentDescription = stringResource(Res.string.login_demo_vocational_gymnasium),
                        )
                    },
                )
            }
        },
        dismissButton = {
            EnhancedOutlinedButton(onClick = onDismissRequest) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
        confirmButton = {
            EnhancedButton(onClick = onConfirm) {
                Text(stringResource(Res.string.login_demo_start))
            }
        },
    )
}

@Composable
private fun DemoSegmentedRow(
    labels: List<String>,
    selected: Int,
    modifier: Modifier,
    onSelect: (Int) -> Unit,
) {
    val vibrator = rememberEnhancedVibrator()
    SingleChoiceSegmentedButtonRow(modifier) {
        labels.forEachIndexed { index, label ->
            SegmentedButton(
                selected = index == selected,
                onClick = {
                    onSelect(index)
                    vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                },
                shape = SegmentedButtonDefaults.itemShape(index, labels.size),
            ) {
                Text(label, maxLines = 1)
            }
        }
    }
}
