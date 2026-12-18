package com.hansholz.bestenotenapp.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.hansholz.bestenotenapp.theme.FontFamilies
import com.hansholz.bestenotenapp.theme.LocalAnimationsEnabled
import com.hansholz.bestenotenapp.theme.LocalUseCustomColorScheme
import com.hansholz.bestenotenapp.utils.makeImmutable
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.random.Random

sealed class ScatterItem {
    data class IconItem(
        val icon: ImageVector,
    ) : ScatterItem()

    data class TextItem(
        val text: String,
    ) : ScatterItem()
}

data class ScatterConfig(
    val cellSize: Dp = 75.dp,
    val itemSizeFraction: Float = 0.6f,
    val jitterFraction: Float = 0.20f,
    val maxRotationDegrees: Float = 18f,
    val minScale: Float = 0.9f,
    val maxScale: Float = 1.1f,
    val sizeBucketPx: Float = 6f,
)

private data class ScatterSlot(
    val itemIndex: Int,
    val colorIndex: Int,
    val jitterXFraction: Float,
    val jitterYFraction: Float,
    val rotation: Float,
    val scale: Float,
)

private fun splitMix64(seed: Long): Long {
    var z = seed + 0x9E3779B97F4A7C15UL.toLong()
    z = (z xor (z ushr 30)) * 0xBF58476D1CE4E5B9UL.toLong()
    z = (z xor (z ushr 27)) * 0x94D049BB133111EBUL.toLong()
    return z xor (z ushr 31)
}

private fun cellSeed(
    baseSeed: Long,
    col: Int,
    row: Int,
): Long {
    val packed = (col.toLong() shl 32) xor (row.toLong() and 0xFFFFFFFFL)
    return splitMix64(baseSeed xor splitMix64(packed))
}

private data class TextLayoutKey(
    val text: String,
    val sizeBucket: Int,
    val fontFamily: FontFamily,
    val density: Density,
)

private val iconMasks = HashMap<Pair<String, Int>, ImageBitmap>()
private val textLayouts = HashMap<TextLayoutKey, TextLayoutResult>()

internal val LocalScatterColors = compositionLocalOf { emptyList<State<Color>>() }

@Composable
internal fun rememberScatterColors(): List<State<Color>> {
    val cs = MaterialTheme.colorScheme
    val useCustom = LocalUseCustomColorScheme.current.value
    val animationsEnabled = LocalAnimationsEnabled.current.value
    return listOf(
        cs.primary to Color(0xFFFF5C7A),
        cs.secondary to Color(0xFFFAA900),
        cs.tertiary to Color(0xFFFFC94D),
        cs.onPrimaryContainer to Color(0xFFFCDC84),
        cs.onSecondaryContainer to Color(0xFFA2CE4F),
        cs.onTertiaryContainer to Color(0xFF4DD9B5),
        cs.outline to Color(0xFF9A8CFF),
        cs.outlineVariant to Color(0xFF4DB8FF),
    ).map { [custom, fixed] ->
        animateColorAsState(
            targetValue = if (useCustom) custom else fixed,
            animationSpec = tween(if (animationsEnabled) 750 else 0),
        )
    }
}

@Composable
fun Modifier.scatteredIconBackground(
    items: List<ScatterItem>,
    colors: List<State<Color>> = LocalScatterColors.current,
    config: ScatterConfig = ScatterConfig(),
    alpha: Float = 1f,
): Modifier {
    require(items.isNotEmpty()) { "items darf nicht leer sein" }
    require(colors.isNotEmpty()) { "colors darf nicht leer sein" }

    val fontFamily = FontFamilies.Sniglet
    val seed = rememberSaveable { Random.nextLong(1000L) }

    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val slotCache = remember(items.size, colors.size) { HashMap<Long, ScatterSlot>() }

    fun slotFor(
        col: Int,
        row: Int,
    ): ScatterSlot {
        val key = (col.toLong() shl 32) xor (row.toLong() and 0xFFFFFFFFL)
        return slotCache.getOrPut(key) {
            val rnd = Random(cellSeed(seed, col, row))
            ScatterSlot(
                itemIndex = rnd.nextInt(items.size),
                colorIndex = rnd.nextInt(colors.size),
                jitterXFraction = (rnd.nextFloat() - 0.5f) * 2f * config.jitterFraction,
                jitterYFraction = (rnd.nextFloat() - 0.5f) * 2f * config.jitterFraction,
                rotation = (rnd.nextFloat() - 0.5f) * 2f * config.maxRotationDegrees,
                scale = config.minScale + rnd.nextFloat() * (config.maxScale - config.minScale),
            )
        }
    }

    fun bucket(sizePx: Float): Int = (sizePx / config.sizeBucketPx).roundToInt().coerceAtLeast(1)

    fun textLayoutFor(
        text: String,
        sizePx: Float,
    ): TextLayoutResult {
        val sizeBucket = bucket(sizePx)
        return textLayouts.getOrPut(TextLayoutKey(text, sizeBucket, fontFamily, density)) {
            val bucketedSizePx = sizeBucket * config.sizeBucketPx
            val style = TextStyle(color = Color.Black, fontSize = with(density) { bucketedSizePx.toSp() }, fontFamily = fontFamily)
            val maxWidthPx = bucketedSizePx * 1.2f
            val layout = textMeasurer.measure(text, style)
            if (layout.size.width <= maxWidthPx) {
                layout
            } else {
                textMeasurer.measure(text, style.copy(fontSize = style.fontSize * (maxWidthPx / layout.size.width)))
            }
        }
    }

    fun iconMaskFor(
        icon: ImageVector,
        sizePx: Float,
    ): ImageBitmap {
        val bucketedSizePx = (bucket(sizePx) * config.sizeBucketPx).roundToInt().coerceAtLeast(1)
        return iconMasks.getOrPut(icon.name to bucketedSizePx) {
            ImageBitmap(bucketedSizePx, bucketedSizePx)
                .also { bitmap ->
                    val canvas = Canvas(bitmap)
                    canvas.scale(bucketedSizePx / icon.viewportWidth, bucketedSizePx / icon.viewportHeight)
                    icon.root.filterIsInstance<VectorPath>().forEach {
                        canvas.drawPath(it.pathData.toPath().apply { fillType = it.pathFillType }, Paint())
                    }
                }.makeImmutable()
        }
    }

    return this.then(
        Modifier.drawWithCache {
            val cellPx = config.cellSize.toPx()
            val itemSizePxBase = cellPx * config.itemSizeFraction

            val layer = obtainGraphicsLayer()
            val resolvedColors = colors.map { it.value }
            layer.record {
                val canvas = drawContext.canvas
                for (row in -1..ceil(size.height / cellPx).toInt()) {
                    for (col in -1..ceil(size.width / cellPx).toInt()) {
                        val slot = slotFor(col, row)
                        val itemSizePx = itemSizePxBase * slot.scale
                        val centerX = col * cellPx + cellPx / 2f + slot.jitterXFraction * cellPx
                        val centerY = row * cellPx + cellPx / 2f + slot.jitterYFraction * cellPx
                        val color = resolvedColors[slot.colorIndex]
                        val item = items[slot.itemIndex]

                        // Plain save/restore, as ProGuard turns the try/finally of nested translate/rotate blocks into invalid bytecode here
                        canvas.save()
                        canvas.translate(centerX, centerY)
                        canvas.rotate(slot.rotation)
                        when (item) {
                            is ScatterItem.IconItem -> {
                                val sizePx = itemSizePx.roundToInt()
                                drawImage(
                                    image = iconMaskFor(item.icon, itemSizePx),
                                    dstOffset = IntOffset(-sizePx / 2, -sizePx / 2),
                                    dstSize = IntSize(sizePx, sizePx),
                                    alpha = alpha,
                                    colorFilter = ColorFilter.tint(color),
                                )
                            }

                            is ScatterItem.TextItem -> {
                                val layout = textLayoutFor(item.text, itemSizePx)
                                drawText(
                                    textLayoutResult = layout,
                                    color = color,
                                    topLeft = Offset(-layout.size.width / 2f, -layout.size.height / 2f),
                                    alpha = alpha,
                                )
                            }
                        }
                        canvas.restore()
                    }
                }
            }
            onDrawBehind { drawLayer(layer) }
        },
    )
}

@Composable
fun ScatteredIconBackground(
    items: List<ScatterItem>,
    modifier: Modifier = Modifier,
    colors: List<State<Color>> = LocalScatterColors.current,
    config: ScatterConfig = ScatterConfig(),
    alpha: Float = 1f,
) {
    Box(
        modifier.fillMaxSize().scatteredIconBackground(
            items = items,
            colors = colors,
            config = config,
            alpha = alpha,
        ),
    )
}
