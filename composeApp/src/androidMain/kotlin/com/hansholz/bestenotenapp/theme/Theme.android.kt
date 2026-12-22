package com.hansholz.bestenotenapp.theme

import android.app.Activity
import android.os.Build
import android.os.Build.VERSION_CODES
import android.view.Window
import android.view.WindowInsetsController.APPEARANCE_LIGHT_CAPTION_BARS
import android.view.WindowInsetsController.APPEARANCE_TRANSPARENT_CAPTION_BAR_BACKGROUND
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.app.MultiWindowModeChangedInfo
import androidx.core.app.OnMultiWindowModeChangedProvider
import androidx.core.util.Consumer
import androidx.core.view.WindowInsetsControllerCompat

@Composable
internal actual fun SystemAppearance(
    isDark: Boolean,
    customColorScheme: @Composable (ColorScheme?) -> Unit,
) {
    val view = LocalView.current
    val context = LocalContext.current
    val activity = view.context as Activity

    // A caption bar only exists in a desktop window. In fullscreen the system shows the app handle instead,
    // and since Android 17 the transparent caption bar flag there leaves the handle untouchable (no windowing menu).
    var isInMultiWindowMode by remember(activity) { mutableStateOf(activity.isInMultiWindowMode) }
    DisposableEffect(activity) {
        val provider = activity as? OnMultiWindowModeChangedProvider
        val listener = Consumer<MultiWindowModeChangedInfo> { isInMultiWindowMode = it.isInMultiWindowMode }
        provider?.addOnMultiWindowModeChangedListener(listener)
        onDispose { provider?.removeOnMultiWindowModeChangedListener(listener) }
    }

    LaunchedEffect(isDark, isInMultiWindowMode, LocalConfiguration.current) {
        val window = activity.window

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }

        if (window is Window && Build.VERSION.SDK_INT >= VERSION_CODES.VANILLA_ICE_CREAM) {
            val captionAppearance =
                when {
                    !isInMultiWindowMode -> 0
                    isDark -> APPEARANCE_TRANSPARENT_CAPTION_BAR_BACKGROUND
                    else -> APPEARANCE_TRANSPARENT_CAPTION_BAR_BACKGROUND or APPEARANCE_LIGHT_CAPTION_BARS
                }
            window.insetsController?.setSystemBarsAppearance(
                captionAppearance,
                APPEARANCE_TRANSPARENT_CAPTION_BAR_BACKGROUND or APPEARANCE_LIGHT_CAPTION_BARS,
            )
        }
    }
    if (Build.VERSION.SDK_INT >= VERSION_CODES.S) {
        customColorScheme(
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context),
        )
    }
}
