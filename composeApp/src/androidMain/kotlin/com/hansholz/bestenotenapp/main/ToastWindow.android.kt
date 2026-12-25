package com.hansholz.bestenotenapp.main

import android.os.Build
import android.view.WindowManager
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalView
import android.view.WindowInsets as AndroidInsets

@Composable
fun Modifier.toastWindow(): Modifier {
    val bottom = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
    val activityView = LocalView.current.rootView
    return composed {
        val popup = LocalView.current.rootView
        LaunchedEffect(popup) {
            if (popup === activityView) return@LaunchedEffect
            val params = popup.layoutParams as? WindowManager.LayoutParams ?: return@LaunchedEffect
            // Let the toast slide behind the navigation bar while keeping its resting position.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                params.fitInsetsSides = params.fitInsetsSides and AndroidInsets.Side.BOTTOM.inv()
            } else {
                params.flags = params.flags or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            }
            popup.context.getSystemService(WindowManager::class.java).updateViewLayout(popup, params)
        }
        windowInsetsPadding(bottom)
    }
}
