package com.hansholz.bestenotenapp.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.hansholz.bestenotenapp.components.enhanced.EnhancedDropdownMenu
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

fun <T> LazyListScope.settingsDropdownItem(
    selected: T,
    options: List<T>,
    onSelect: (T) -> Unit,
    optionLabel: @Composable (T) -> String,
    text: StringResource,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    position: PreferencePosition = PreferencePosition.Single,
    subtitle: String? = null,
) {
    item {
        val vibrator = rememberEnhancedVibrator()
        var expanded by remember { mutableStateOf(false) }
        PreferenceItem(
            modifier = modifier.padding(horizontal = 16.dp),
            title = stringResource(text),
            subtitle = listOfNotNull(optionLabel(selected), subtitle).joinToString(" "),
            icon = icon,
            enabled = enabled,
            onClick = {
                if (enabled && !expanded) {
                    expanded = true
                    vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                }
            },
            position = position,
            trailingContent = {
                EnhancedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    options = options.map { optionLabel(it) },
                    selectedIndex = options.indexOf(selected).takeIf { it >= 0 },
                    onSelect = { onSelect(options[it]) },
                )
            },
        )
    }
}
