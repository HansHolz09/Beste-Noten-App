package com.hansholz.bestenotenapp.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import com.composables.icons.materialsymbols.rounded.Done
import com.hansholz.bestenotenapp.components.enhanced.EnhancedSwitch
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

fun LazyListScope.settingsToggleItem(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: StringResource,
    icon: ImageVector? = null,
    onIconClick: (() -> Unit)? = null,
    iconContentDescription: StringResource? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    textModifier: Modifier = Modifier,
    position: PreferencePosition = PreferencePosition.Single,
    checkedIcon: ImageVector = MaterialSymbols.Rounded.Done,
    uncheckedIcon: ImageVector = MaterialSymbols.Rounded.Close,
    hapticsEnabled: Boolean = true,
    controlVisible: Boolean = true,
    nativeControlFadeIn: Boolean = false,
    subtitle: String? = null,
    bottomContent: @Composable (() -> Unit)? = null,
) {
    item {
        val vibrator = rememberEnhancedVibrator()
        PreferenceItem(
            modifier = modifier.padding(horizontal = 16.dp),
            textModifier = textModifier,
            title = stringResource(text),
            subtitle = subtitle,
            icon = icon,
            iconContentDescription = iconContentDescription?.let { stringResource(it) },
            onIconClick =
                if (onIconClick != null) {
                    {
                        onIconClick()
                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                    }
                } else {
                    null
                },
            enabled = enabled,
            position = position,
            bottomContent = bottomContent,
        ) {
            if (controlVisible) {
                EnhancedSwitch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    contentDescription = stringResource(text),
                    enabled = enabled,
                    checkedIcon = checkedIcon,
                    uncheckedIcon = uncheckedIcon,
                    hapticsEnabled = hapticsEnabled,
                    nativeFadeIn = nativeControlFadeIn,
                )
            } else {
                Spacer(Modifier.size(width = 64.dp, height = 44.dp))
            }
        }
    }
}
