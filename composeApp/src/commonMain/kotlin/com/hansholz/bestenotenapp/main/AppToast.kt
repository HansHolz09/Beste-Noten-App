package com.hansholz.bestenotenapp.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Check_circle
import com.composables.icons.materialsymbols.rounded.Error
import com.composables.icons.materialsymbols.rounded.Info
import com.composables.icons.materialsymbols.rounded.Warning
import com.dokar.sonner.LocalToastContentColor
import com.dokar.sonner.TextToastAction
import com.dokar.sonner.Toast
import com.dokar.sonner.ToastType
import com.hansholz.bestenotenapp.components.enhanced.EnhancedTextButton
import com.hansholz.bestenotenapp.components.enhanced.enhancedHazeEffect
import com.hansholz.bestenotenapp.utils.LocalizedText
import com.hansholz.bestenotenapp.utils.resolve
import dev.chrisbanes.haze.hazeSource

internal val ToastShape = RoundedCornerShape(24.dp)

@Composable
internal fun AppToast(
    toast: Toast,
    layer: Float,
) {
    val message = toast.message
    val hazeState = LocalAppHazeState.current.value
    val accent =
        when (toast.type) {
            ToastType.Normal -> colorScheme.onSurface
            ToastType.Info -> colorScheme.primary
            else -> LocalToastContentColor.current
        }
    val icon =
        when (toast.type) {
            ToastType.Success -> MaterialSymbols.Rounded.Check_circle
            ToastType.Info -> MaterialSymbols.Rounded.Info
            ToastType.Warning -> MaterialSymbols.Rounded.Warning
            ToastType.Error -> MaterialSymbols.Rounded.Error
            ToastType.Normal -> null
        }
    Box(Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .matchParentSize()
                .hazeSource(hazeState, zIndex = layer, key = toast.id)
                .clip(ToastShape)
                .enhancedHazeEffect(hazeState, colorScheme.surface, glassShape = ToastShape)
                .then(if (LocalNativeComponentsEnabled.current.value) Modifier else Modifier.background(colorScheme.surface.copy(alpha = 0.56f)))
                .background(accent.copy(alpha = if (icon == null) 0.04f else 0.12f))
                .border(1.dp, accent.copy(alpha = 0.24f), ToastShape),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.background(accent.copy(alpha = 0.12f), CircleShape).padding(6.dp).size(22.dp),
                )
            }
            Text(
                text = if (message is LocalizedText) message.resolve() else message.toString(),
                modifier = Modifier.weight(1f),
                style = typography.bodyLarge,
                color = colorScheme.onSurface,
            )
            (toast.action as? TextToastAction)?.let { action ->
                EnhancedTextButton(onClick = { action.onClick(toast) }, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text(action.text, color = colorScheme.onSurface)
                }
            }
        }
    }
}
