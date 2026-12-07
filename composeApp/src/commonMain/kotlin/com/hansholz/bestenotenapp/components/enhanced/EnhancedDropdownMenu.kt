package com.hansholz.bestenotenapp.components.enhanced

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Arrow_drop_down
import com.composables.icons.materialsymbols.rounded.Check
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNativeDropdownIcon
import com.hansholz.bestenotenapp.main.LocalNativeDropdownMenu

@Composable
fun EnhancedDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    options: List<String>,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val vibrator = rememberEnhancedVibrator()
    val nativeDropdownMenu = LocalNativeDropdownMenu.current.takeIf { LocalNativeComponentsEnabled.current.value }
    val nativeIcon = LocalNativeDropdownIcon.current.takeIf { nativeDropdownMenu != null }
    val select: (Int) -> Unit = {
        onSelect(it)
        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
    }
    val rotation by animateFloatAsState(if (expanded && nativeDropdownMenu == null) 180f else 0f)
    var nativeOpen by remember { mutableStateOf(false) }
    LaunchedEffect(expanded) {
        if (expanded) nativeOpen = true
    }
    val nativeShown = expanded || nativeOpen
    val currentExpanded by rememberUpdatedState(expanded)
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    DisposableEffect(Unit) {
        onDispose { if (currentExpanded) currentOnDismissRequest() }
    }

    Box(modifier) {
        if (nativeIcon != null) {
            Icon(nativeIcon, null, Modifier.alpha(if (nativeShown) 0f else 1f))
        } else {
            Icon(MaterialSymbols.Rounded.Arrow_drop_down, null, Modifier.rotate(rotation))
        }
        if (nativeDropdownMenu != null) {
            if (nativeShown) nativeDropdownMenu(expanded, onDismissRequest, { nativeOpen = false }, options, selectedIndex, select, Modifier.matchParentSize())
        } else {
            DropdownMenuPopup(expanded = expanded, onDismissRequest = onDismissRequest) {
                DropdownMenuGroup(MenuDefaults.groupShape(0, 1), Modifier.verticalScroll(rememberScrollState()), contentPadding = PaddingValues(vertical = 4.dp)) {
                    options.forEachIndexed { index, option ->
                        SelectableDropdownMenuItem(
                            selected = index == selectedIndex,
                            onClick = {
                                select(index)
                                onDismissRequest()
                            },
                            text = { Text(option) },
                            shapes = MenuDefaults.itemShape(index, options.size),
                            selectedLeadingIcon = { Icon(MaterialSymbols.Rounded.Check, null) },
                        )
                    }
                }
            }
        }
    }
}
