package com.hansholz.bestenotenapp.components.enhanced

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.theme.LocalBlurEnabled
import com.hansholz.bestenotenapp.theme.LocalSystemAccessibility
import com.hansholz.bestenotenapp.theme.LocalThemeIsDark
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeSourceSelection
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeBlurStyleScope
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizePoint
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.hazeGlass

@Composable
fun Modifier.enhancedHazeEffect(
    hazeState: HazeState? = null,
    color: Color? = null,
    blurRadius: Dp? = null,
    fallbackAlpha: Float = 1f,
    glassShape: RoundedCornerShape? = null,
    block: (HazeBlurStyleScope.() -> Unit)? = null,
): Modifier {
    val backgroundColor = colorScheme.background
    val surface = colorScheme.surfaceContainerHighest
    val isDark = LocalThemeIsDark.current
    val blurEnabled = LocalBlurEnabled.current.value
    val systemAccessibility = LocalSystemAccessibility.current
    val reduceTransparency = systemAccessibility.reduceTransparency
    val increaseContrast = systemAccessibility.increaseContrast
    val glassTintAmount = systemAccessibility.glassTintAmount
    val useLiquidGlass = LocalNativeComponentsEnabled.current.value
    val sourceKey = currentHazeSourceKey()
    val input =
        remember(hazeState, sourceKey) {
            hazeState?.let {
                HazeInput.Sources(
                    state = it,
                    selection =
                        if (sourceKey == null) {
                            HazeSourceSelection.Behind
                        } else {
                            HazeSourceSelection.Behind.where { source -> source.key == null || source.key == sourceKey }
                        },
                )
            }
        }
    return when {
        input != null && useLiquidGlass && block == null && (blurEnabled || reduceTransparency) -> {
            this.hazeGlass(
                input = input,
                style =
                    GlassStyle.regular.then {
                        backgroundColor(backgroundColor)
                        tint(
                            surface.copy(
                                when {
                                    reduceTransparency || increaseContrast -> 0.85f
                                    isDark -> 0.65f
                                    else -> 0.5f
                                },
                            ),
                        )
                        // Flattens the backdrop like the native glass, which lets details through but no strong contrasts
                        if (!increaseContrast) contrast(if (isDark) -0.5f else -0.15f)
                        whitePoint(0.045f)
                        rimHighlight(0.15f, 2.25.dp, 0.15f)
                        shape(glassShape ?: RoundedCornerShape(28.dp))
                        glassTintAmount?.let { tintAmount ->
                            // Small elements follow the Liquid Glass slider like the native glass, which stays equally clear up to the middle
                            val depth = lerp(0.2f, 1f, ((tintAmount - 0.5f) / 0.5f).coerceIn(0f, 1f))
                            optics { copy(depth = OpticalSizeValue.Responsive(OpticalSizePoint(64.dp, depth), OpticalSizePoint(176.dp, 1f))) }
                        }
                    },
                performanceMode = HazePerformanceMode.Performance,
            )
        }

        input != null && blurEnabled -> {
            this.hazeBlur(
                input = input,
                style =
                    HazeBlurStyle {
                        blurRadius(blurRadius ?: 20.dp)
                        color?.let {
                            backgroundColor(it)
                            fallbackColorEffect(HazeColorEffect.tint(it.copy(fallbackAlpha)))
                        }
                        noiseFactor(0f)
                        block?.invoke(this)
                    },
                performanceMode = HazePerformanceMode.Balanced,
            )
        }

        hazeState != null && color != null -> {
            this.background(color.copy(fallbackAlpha))
        }

        hazeState != null -> {
            this
        }

        blurEnabled && (blurRadius ?: 10.dp) > 0.dp -> {
            this.hazeBlur(
                input = HazeInput.Content,
                style =
                    HazeBlurStyle {
                        blurRadius((blurRadius ?: 10.dp) * 2)
                        noiseFactor(0f)
                        blurredEdgeTreatment(BlurredEdgeTreatment.Unbounded)
                    },
                performanceMode = HazePerformanceMode.Performance,
            )
        }

        else -> {
            this
        }
    }
}

@Composable
fun currentHazeSourceKey(): Any? = LocalViewModelStoreOwner.current as? NavBackStackEntry

@Composable
fun enhancedHazeContentColor(onColor: Color): Color {
    val systemAccessibility = LocalSystemAccessibility.current
    val useLiquidGlass = LocalNativeComponentsEnabled.current.value && (LocalBlurEnabled.current.value || systemAccessibility.reduceTransparency)
    return if (useLiquidGlass && systemAccessibility.increaseContrast) colorScheme.onSurface else onColor
}

@Composable
fun EnhancedContentBlur(
    blurRadius: State<Dp>,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.enhancedHazeEffect(blurRadius = blurRadius.value),
        content = content,
    )
}
