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
        title = { Text("Demo-Account anpassen") },
        text = {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier.scrollableEdgeFade(scrollState).verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                PreferenceItem(
                    title = "Klassenstufe",
                    subtitle = "Klasse ${options.grade} · ${if (options.grade >= 11) "Sek. 2" else "Sek. 1"}",
                    position = PreferencePosition.Top,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        EnhancedSlider(
                            value = options.grade,
                            onValueChange = { onOptionsChange(options.copy(grade = it, previousYears = options.previousYears.coerceAtMost(DemoOptions.maxPreviousYears(it)))) },
                            valueRange = 5..13,
                            contentDescription = "Klassenstufe",
                            stateDescription = "Klasse ${options.grade}",
                            modifier = sliderModifier,
                        )
                    },
                )
                PreferenceItem(
                    title = "Aktuelles Halbjahr",
                    position = PreferencePosition.Middle,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        DemoSegmentedRow(listOf("1. Halbjahr", "2. Halbjahr"), if (options.secondHalf) 1 else 0, sliderModifier) {
                            onOptionsChange(options.copy(secondHalf = it == 1))
                        }
                    },
                )
                PreferenceItem(
                    title = "Vorjahre mit Noten",
                    subtitle = if (options.previousYears == 1) "1 Jahr" else "${options.previousYears} Jahre",
                    position = PreferencePosition.Middle,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        EnhancedSlider(
                            value = options.previousYears,
                            onValueChange = { onOptionsChange(options.copy(previousYears = it)) },
                            valueRange = 0..DemoOptions.maxPreviousYears(options.grade),
                            contentDescription = "Vorjahre mit Noten",
                            stateDescription = options.previousYears.toString(),
                            modifier = sliderModifier,
                        )
                    },
                )
                PreferenceItem(
                    title = "Durchschnittliche Leistung",
                    subtitle =
                        "Ø ${options.averagePoints} ${if (options.averagePoints == 1) "Punkt" else "Punkte"}" +
                            " · etwa Note ${((17 - options.averagePoints) / 3f).roundToInt().coerceIn(1, 6)}",
                    position = PreferencePosition.Middle,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        EnhancedSlider(
                            value = options.averagePoints,
                            onValueChange = { onOptionsChange(options.copy(averagePoints = it)) },
                            valueRange = 0..15,
                            contentDescription = "Durchschnittliche Leistung",
                            stateDescription = "${options.averagePoints} ${if (options.averagePoints == 1) "Punkt" else "Punkte"}",
                            modifier = sliderModifier,
                        )
                    },
                )
                PreferenceItem(
                    title = "Schwankung der Noten",
                    subtitle = "± ${options.variation} ${if (options.variation == 1) "Punkt" else "Punkte"}",
                    position = PreferencePosition.Middle,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        EnhancedSlider(
                            value = options.variation,
                            onValueChange = { onOptionsChange(options.copy(variation = it)) },
                            valueRange = 0..6,
                            contentDescription = "Schwankung der Noten",
                            stateDescription = "${options.variation} ${if (options.variation == 1) "Punkt" else "Punkte"}",
                            modifier = sliderModifier,
                        )
                    },
                )
                PreferenceItem(
                    title = "Anzahl der Noten",
                    position = PreferencePosition.Middle,
                    backgroundColor = colorScheme.surfaceContainerLow,
                    bottomContent = {
                        DemoSegmentedRow(listOf("Wenige", "Normal", "Viele"), options.gradeAmount, sliderModifier) {
                            onOptionsChange(options.copy(gradeAmount = it))
                        }
                    },
                )
                PreferenceItem(
                    title = "Bundesland",
                    subtitle = options.state,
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
                            options = DemoOptions.states,
                            selectedIndex = DemoOptions.states.indexOf(options.state),
                            onSelect = { onOptionsChange(options.copy(state = DemoOptions.states[it])) },
                        )
                    },
                )
                PreferenceItem(
                    title = "Berufliches Gymnasium",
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
                            contentDescription = "Berufliches Gymnasium",
                        )
                    },
                )
            }
        },
        dismissButton = {
            EnhancedOutlinedButton(onClick = onDismissRequest) {
                Text("Abbrechen")
            }
        },
        confirmButton = {
            EnhancedButton(onClick = onConfirm) {
                Text("Starten")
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
