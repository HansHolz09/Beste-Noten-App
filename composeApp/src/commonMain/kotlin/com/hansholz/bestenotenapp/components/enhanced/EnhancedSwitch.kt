package com.hansholz.bestenotenapp.components.enhanced

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import com.composables.icons.materialsymbols.rounded.Done
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNativeSwitch

@Composable
fun EnhancedSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedIcon: ImageVector = MaterialSymbols.Rounded.Done,
    uncheckedIcon: ImageVector = MaterialSymbols.Rounded.Close,
    hapticsEnabled: Boolean = true,
    nativeFadeIn: Boolean = false,
    nativeVisible: () -> Boolean = { true },
) {
    val vibrator = rememberEnhancedVibrator()
    val nativeSwitch = LocalNativeSwitch.current
    val useNativeSwitch = LocalNativeComponentsEnabled.current.value && nativeSwitch != null
    val change: (Boolean) -> Unit = {
        onCheckedChange(it)
        if (hapticsEnabled && !useNativeSwitch) vibrator.enhancedVibrateN(if (it) EnhancedVibrations.TOGGLE_ON else EnhancedVibrations.TOGGLE_OFF)
    }

    if (useNativeSwitch) {
        nativeSwitch(checked, change, enabled, modifier, nativeFadeIn, nativeVisible(), contentDescription)
    } else {
        Switch(
            checked = checked,
            onCheckedChange = change,
            modifier = modifier.semantics { this.contentDescription = contentDescription },
            thumbContent = {
                Icon(
                    imageVector = if (checked) checkedIcon else uncheckedIcon,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                )
            },
            enabled = enabled,
        )
    }
}
