package com.hansholz.bestenotenapp.components

import androidx.compose.runtime.snapshots.SnapshotStateObserver
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.toIntSize
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.getPlatform
import com.hansholz.bestenotenapp.main.getPlatformVersion
import com.hansholz.bestenotenapp.utils.makeImmutable
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

fun Modifier.cacheAsBitmap(
    vararg keys: Any?,
    scale: Float = 1f,
): Modifier = if (bitmapCacheSupported) this then CacheAsBitmapElement(keys.toList(), scale) else this

private val bitmapCacheSupported = getPlatform() != Platform.ANDROID || (getPlatformVersion()?.toIntOrNull() ?: 0) >= 28

private data class CacheAsBitmapElement(
    val keys: List<Any?>,
    val scale: Float,
) : ModifierNodeElement<CacheAsBitmapNode>() {
    override fun create() = CacheAsBitmapNode(scale)

    override fun update(node: CacheAsBitmapNode) {
        node.scale = scale
        node.invalidateCache()
    }
}

private class CacheAsBitmapNode(
    var scale: Float,
) : Modifier.Node(),
    DrawModifierNode {
    private val observer = SnapshotStateObserver { coroutineScope.launch { it() } }
    private var layer: GraphicsLayer? = null
    private var bitmap: ImageBitmap? = null
    private var bitmapSize = IntSize.Zero
    private var dirty = true
    private var captureJob: Job? = null

    override fun onAttach() {
        observer.start()
        layer = requireGraphicsContext().createGraphicsLayer()
    }

    override fun onDetach() {
        observer.stop()
        observer.clear()
        captureJob = null
        bitmap = null
        dirty = true
        layer?.let { requireGraphicsContext().releaseGraphicsLayer(it) }
        layer = null
    }

    fun invalidateCache() {
        dirty = true
        invalidateDraw()
    }

    override fun ContentDrawScope.draw() {
        val layer = layer ?: return drawContent()
        val bitmap = bitmap
        if (!dirty && bitmap != null && bitmapSize == size.toIntSize()) {
            drawImage(bitmap, dstSize = bitmapSize)
            return
        }
        observer.observeReads(this@CacheAsBitmapNode, onContentChanged) { layer.record { this@draw.drawContent() } }
        dirty = false
        this@CacheAsBitmapNode.bitmap = null
        drawLayer(layer)
        captureJob?.cancel()
        captureJob =
            coroutineScope.launch {
                repeat(2) { withFrameNanos {} }
                val size = layer.size
                val newBitmap = if (scale < 1f && getPlatform() != Platform.ANDROID) layer.toScaledImageBitmap(scale) else layer.toImageBitmap()
                if (!dirty) {
                    this@CacheAsBitmapNode.bitmap = newBitmap.makeImmutable()
                    bitmapSize = size
                }
                invalidateDraw()
            }
    }
}

private val onContentChanged: (CacheAsBitmapNode) -> Unit = { it.invalidateCache() }

// The capture is rendered on the CPU in the main thread, so blurred content is worth capturing at a lower resolution
private fun GraphicsLayer.toScaledImageBitmap(scale: Float): ImageBitmap {
    val bitmap = ImageBitmap((size.width * scale).roundToInt().coerceAtLeast(1), (size.height * scale).roundToInt().coerceAtLeast(1))
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), Size(bitmap.width.toFloat(), bitmap.height.toFloat())) {
        scale(scale, Offset.Zero) { drawLayer(this@toScaledImageBitmap) }
    }
    return bitmap
}
