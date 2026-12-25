package com.hansholz.bestenotenapp.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedTextButton
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNativeTopBarAction
import com.hansholz.bestenotenapp.theme.FontFamilies

@Composable
fun AdaptiveTopBarAction(
    text: String?,
    description: String,
    onClick: () -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope,
) {
    val nativeComponentsEnabled = LocalNativeComponentsEnabled.current.value
    val nativeTopBarAction = LocalNativeTopBarAction.current
    if (nativeComponentsEnabled && nativeTopBarAction != null) {
        nativeTopBarAction(text?.takeIf { animatedVisibilityScope.transition.targetState == EnterExitState.Visible }, description, onClick)
    } else {
        EnhancedAnimatedContent(text) { currentText ->
            if (currentText != null) {
                EnhancedTextButton(
                    onClick = onClick,
                    modifier = Modifier.semantics { contentDescription = "$description: $currentText" },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Text(
                        text = currentText,
                        modifier = Modifier.clearAndSetSemantics {},
                        color = colorScheme.onSurface,
                        style = typography.titleMedium,
                        fontFamily = FontFamilies.Sniglet,
                    )
                }
            }
        }
    }
}
