package com.hansholz.bestenotenapp.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNativeDatePicker
import com.hansholz.bestenotenapp.main.LocalNativeTimePicker

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AdaptiveDatePicker(
    selectedDateMillis: Long?,
    onSelectedDateChanged: (Long) -> Unit,
    modifier: Modifier = Modifier,
    isSelectableDate: ((Long) -> Boolean)? = null,
    isLoading: Boolean = false,
    visible: Boolean = true,
    materialContent: @Composable () -> Unit,
) {
    val nativeComponentsEnabled = LocalNativeComponentsEnabled.current.value
    val nativePicker = LocalNativeDatePicker.current
    if (nativeComponentsEnabled && nativePicker != null) {
        EnhancedAnimatedContent(isLoading) {
            if (it) {
                Box(modifier, contentAlignment = Alignment.Center) {
                    ContainedLoadingIndicator()
                }
            } else if (visible) {
                nativePicker(selectedDateMillis, onSelectedDateChanged, isSelectableDate, modifier)
            } else {
                Box(modifier)
            }
        }
    } else {
        val contentAlpha by animateFloatAsState(if (isLoading) 0f else 1f, tween(220, delayMillis = 90))
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier.graphicsLayer {
                    alpha = contentAlpha
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                },
            ) {
                materialContent()
            }
            EnhancedAnimatedVisibility(
                visible = isLoading,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
            ) {
                ContainedLoadingIndicator()
            }
        }
    }
}

@Composable
fun AdaptiveTimePicker(
    hour: Int,
    minute: Int,
    onTimeChanged: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    materialContent: @Composable () -> Unit,
) {
    val nativeComponentsEnabled = LocalNativeComponentsEnabled.current.value
    val nativePicker = LocalNativeTimePicker.current
    if (nativeComponentsEnabled && nativePicker != null) {
        nativePicker(hour, minute, onTimeChanged, modifier)
    } else {
        materialContent()
    }
}
