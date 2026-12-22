package com.hansholz.bestenotenapp.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.uikit.LocalUIViewController
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hansholz.bestenotenapp.components.enhanced.EnhancedNativeTextInputProvider
import com.hansholz.bestenotenapp.main.LocalNativeAlignmentHaptic

@OptIn(ExperimentalComposeUiApi::class)
@Composable
actual fun FullscreenDialog(
    onDismiss: () -> Unit,
    placeAboveAll: Boolean,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties =
            DialogProperties(
                usePlatformDefaultWidth = false,
                usePlatformInsets = false,
                useSoftwareKeyboardInset = false,
                scrimColor = Color.Transparent,
                animateTransition = false,
            ),
    ) {
        // Compose can keep the window size of an unfinished iPad window resize for dialogs until their view is laid out again
        val controller = LocalUIViewController.current
        LaunchedEffect(controller) { controller.view.setNeedsLayout() }
        CompositionLocalProvider(
            LocalNativeAlignmentHaptic provides rememberNativeAlignmentHaptic(),
        ) {
            EnhancedNativeTextInputProvider(content)
        }
    }
}
