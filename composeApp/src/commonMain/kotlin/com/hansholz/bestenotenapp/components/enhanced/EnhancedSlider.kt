package com.hansholz.bestenotenapp.components.enhanced

import androidx.compose.material3.Slider
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.hansholz.bestenotenapp.main.LocalNativeAlignmentHaptic
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNativeSlider
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.getPlatform
import kotlin.math.roundToInt

@Composable
fun EnhancedSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    valueRange: IntRange,
    contentDescription: String,
    stateDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val vibrator = rememberEnhancedVibrator()
    val nativeSlider = LocalNativeSlider.current
    val nativeAlignmentHaptic = LocalNativeAlignmentHaptic.current
    val useNativeSlider = LocalNativeComponentsEnabled.current.value && nativeSlider != null
    val change: (Int) -> Unit = {
        if (it != value) {
            onValueChange(it)
            if (!useNativeSlider) vibrator.enhancedVibrateN(EnhancedVibrations.TICK)
            if (getPlatform() == Platform.DESKTOP) nativeAlignmentHaptic?.invoke(Offset.Zero)
        }
    }

    if (useNativeSlider) {
        nativeSlider(
            value - valueRange.first,
            { change(it + valueRange.first) },
            enabled,
            modifier,
            valueRange.last - valueRange.first,
            contentDescription,
            stateDescription,
        )
    } else {
        key(valueRange) {
            Slider(
                state =
                    rememberSliderState(
                        steps = (valueRange.last - valueRange.first - 1).coerceAtLeast(0),
                        trackRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
                    ).apply { this.value = value.toFloat() },
                onValueChange = { change(it.roundToInt()) },
                modifier =
                    modifier.semantics {
                        this.contentDescription = contentDescription
                        this.stateDescription = stateDescription
                    },
                enabled = enabled,
            )
        }
    }
}
