package com.hansholz.bestenotenapp.components

import androidx.compose.animation.animateBounds
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import kotlin.math.exp
import kotlin.math.roundToInt

@Composable
fun StableAdaptiveMasonry(
    minColumnWidth: androidx.compose.ui.unit.Dp,
    state: StableMasonryState,
    lanePolicy: MasonryLanePolicy,
    modifier: Modifier = Modifier,
    horizontalSpacing: androidx.compose.ui.unit.Dp = 0.dp,
    verticalSpacing: androidx.compose.ui.unit.Dp = 0.dp,
    order: () -> List<String> = { emptyList() },
    scrollState: ScrollState? = null,
    scrollPadding: PaddingValues = PaddingValues(),
    animateItems: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (scrollState != null) {
        val currentAnimateItems by rememberUpdatedState(animateItems)
        LaunchedEffect(state, scrollState) {
            state.animate(scrollState) { currentAnimateItems }
        }
    }
    Layout(
        content = { key(state) { content() } },
        modifier = modifier,
    ) { unsortedMeasurables, constraints ->
        val keyOrder = order()
        val measurables = unsortedMeasurables.sortedBy { keyOrder.indexOf(it.layoutId?.toString()) }
        val horizontalSpacingPx = horizontalSpacing.roundToPx()
        val verticalSpacingPx = verticalSpacing.roundToPx()
        val minColumnWidthPx = minColumnWidth.roundToPx().coerceAtLeast(1)
        val availableWidth = constraints.maxWidth.coerceAtLeast(1)
        val animated = scrollState != null && !isLookingAhead
        val tracksScroll =
            state.draggedKey != null || state.pickupOrder != null || state.offsets.isNotEmpty() || state.pendingScroll != 0f || state.heightFloor != 0f || state.pinNext
        val scroll = (if (tracksScroll) scrollState?.value else Snapshot.withoutReadObservation { scrollState?.value }) ?: 0
        if (animated) {
            if (!state.tracksScroll) state.lastVirtualScroll = scroll.toFloat()
            state.tracksScroll = tracksScroll
        }
        val dropping = state.draggedKey == null && state.pickupOrder != null

        val fittingColumnCount =
            ((availableWidth + horizontalSpacingPx) / (minColumnWidthPx + horizontalSpacingPx))
                .coerceAtLeast(1)
        if (isLookingAhead) state.lookaheadColumnCount = fittingColumnCount
        val gridColumnCount = state.lookaheadColumnCount.takeIf { it > 0 } ?: fittingColumnCount
        val columnCount = if (state.draggedKey != null) 1 else gridColumnCount

        val laneByKey = state.laneByKey
        if (state.columnCount != columnCount) {
            state.columnCount = columnCount
            laneByKey.clear()
            if (dropping) {
                val cachedLaneHeights = IntArray(columnCount)
                for (measurable in measurables) {
                    val key = measurable.layoutId?.toString() ?: continue
                    val height = state.itemHeights[key] ?: continue
                    val lane = cachedLaneHeights.indices.minBy { cachedLaneHeights[it] }
                    laneByKey[key] = lane
                    cachedLaneHeights[lane] += height
                }
            }
        }

        val totalHorizontalSpacing = horizontalSpacingPx * (gridColumnCount - 1)
        val baseColumnWidth = (availableWidth - totalHorizontalSpacing) / gridColumnCount
        val extraPixels = (availableWidth - totalHorizontalSpacing) % gridColumnCount
        val columnWidths = IntArray(columnCount) { index -> baseColumnWidth + if (index < extraPixels) 1 else 0 }
        val columnX = IntArray(columnCount)
        if (state.draggedKey != null) columnX[0] = (availableWidth - columnWidths[0]) / 2
        for (index in 1 until columnCount) {
            columnX[index] = columnX[index - 1] + columnWidths[index - 1] + horizontalSpacingPx
        }

        val laneHeights = IntArray(columnCount)
        val placeables = ArrayList<androidx.compose.ui.layout.Placeable>(measurables.size)
        val xPositions = IntArray(measurables.size)
        val yPositions = FloatArray(measurables.size)
        val lanes = IntArray(measurables.size)
        val keys = ArrayList<String>(measurables.size)

        for (index in measurables.indices) {
            val measurable = measurables[index]
            val key = measurable.layoutId?.toString() ?: "masonry-$index"
            keys += key
            val lane =
                when (lanePolicy) {
                    MasonryLanePolicy.RoundRobin -> {
                        index % columnCount
                    }

                    MasonryLanePolicy.Rebalanced -> {
                        laneHeights.indices.minBy { laneHeights[it] }
                    }

                    MasonryLanePolicy.StableBalanced -> {
                        laneByKey[key]
                            ?.takeIf { it in 0 until columnCount }
                            ?: laneHeights.indices.minBy { laneHeights[it] }.also { laneByKey[key] = it }
                    }
                }

            val placeable =
                measurable.measure(
                    constraints.copy(
                        minWidth = columnWidths[lane],
                        maxWidth = columnWidths[lane],
                        minHeight = 0,
                        maxHeight = androidx.compose.ui.unit.Constraints.Infinity,
                    ),
                )

            placeables += placeable
            lanes[index] = lane
            xPositions[index] = columnX[lane]
            yPositions[index] = laneHeights[lane].toFloat()
            laneHeights[lane] += placeable.height + verticalSpacingPx
        }

        var contentHeight = ((laneHeights.maxOrNull() ?: 0) - verticalSpacingPx).coerceAtLeast(0).toFloat()
        val padding = (scrollPadding.calculateTopPadding() + scrollPadding.calculateBottomPadding()).roundToPx()
        val draggedIndex = keys.indexOf(state.draggedKey)
        val pickupStarted = draggedIndex >= 0 && state.lastStructure.getOrNull(1) != true
        if (draggedIndex >= 0) {
            val pickupOrder =
                state.pickupOrder ?: keys.also {
                    state.pickupOrder = it
                    state.anchorY = state.fingerY + scroll + state.pendingScroll
                    state.contentShift = 0f
                }
            val pickupIndex = pickupOrder.indexOf(state.draggedKey)
            val grab = minOf(state.grabOffset, placeables[draggedIndex].height / 2f)
            val above = keys.indices.filter { pickupOrder.indexOf(keys[it]) in 0 until pickupIndex }.sumOf { placeables[it].height + verticalSpacingPx }
            var listY = state.anchorY - grab - above + state.contentShift
            if (listY < 0f && animated) {
                state.contentShift -= listY
                state.pendingScroll -= listY
                listY = 0f
            }
            for (index in keys.indices) {
                yPositions[index] = if (index == draggedIndex) state.fingerY + scroll + state.pendingScroll - grab else yPositions[index] + listY
            }
            contentHeight += listY
            state.raisedKey = state.draggedKey
        } else if (dropping && animated) {
            val finalLaneHeights = IntArray(columnCount)
            var droppedY = 0
            keys.forEachIndexed { index, key ->
                if (key == state.raisedKey) droppedY = finalLaneHeights[lanes[index]]
                finalLaneHeights[lanes[index]] += state.itemHeights[key] ?: (placeables[index].height + verticalSpacingPx)
            }
            val droppedScreenY = state.raisedKey?.let { (state.lastBases[it]?.y ?: 0f) - state.lastVirtualScroll + (state.offsets[it]?.y ?: 0f) } ?: 0f
            val maxScroll = (finalLaneHeights.max() - verticalSpacingPx + padding - scrollState.viewportSize).coerceAtLeast(0)
            state.pendingScroll = (droppedY - droppedScreenY).coerceIn(0f, maxScroll.toFloat()) - scroll
        }
        if (!isLookingAhead && state.draggedKey == null) state.pickupOrder = null
        if (!isLookingAhead && state.draggedKey == null && !dropping && state.offsets.isEmpty()) {
            val heights = keys.indices.associate { keys[it] to (placeables[it].height + verticalSpacingPx) }
            if (heights != state.itemHeights) state.itemHeights = heights
        }

        if (animated) {
            val virtualScroll = scroll + state.pendingScroll
            val bases = keys.indices.associate { keys[it] to Offset(xPositions[it].toFloat(), yPositions[it]) }
            val structure = listOf(columnCount, draggedIndex >= 0) + keys + lanes.toList()
            if (structure != state.lastStructure || state.pinNext) {
                for ([key, base] in bases) {
                    if (key == state.draggedKey && !pickupStarted) continue
                    val old = state.lastBases[key] ?: continue
                    val shift = Offset(base.x - old.x, base.y - virtualScroll - old.y + state.lastVirtualScroll)
                    if (shift != Offset.Zero) state.offsets[key] = (state.offsets[key] ?: Offset.Zero) - shift
                }
            }
            state.lastStructure = structure
            state.lastBases = bases
            state.lastVirtualScroll = virtualScroll
            state.pinNext = false
            state.itemBounds =
                keys.indices.associate {
                    keys[it] to IntRect(IntOffset(xPositions[it], yPositions[it].roundToInt()), IntSize(placeables[it].width, placeables[it].height))
                }
            val viewportEnd = virtualScroll + scrollState.viewportSize - padding
            if (draggedIndex >= 0 || state.offsets.isNotEmpty() || state.pendingScroll != 0f) {
                contentHeight = maxOf(contentHeight - state.pendingScroll, viewportEnd)
                state.heightFloor = contentHeight
            } else {
                val floor = minOf(state.heightFloor, viewportEnd)
                if (contentHeight >= floor) state.heightFloor = 0f
                contentHeight = maxOf(contentHeight, floor)
            }
        }

        layout(
            width = availableWidth,
            height = contentHeight.roundToInt().coerceAtLeast(constraints.minHeight),
        ) {
            placeables.forEachIndexed { index, placeable ->
                val offset = if (animated) (state.offsets[keys[index]] ?: Offset.Zero) - Offset(0f, state.pendingScroll) else Offset.Zero
                placeable.placeRelative(
                    x = xPositions[index] + offset.x.roundToInt(),
                    y = (yPositions[index] + offset.y).roundToInt(),
                    zIndex = if (keys[index] == state.raisedKey) 1f else 0f,
                )
            }
        }
    }
}

@Composable
fun MasonryItem(
    key: String,
    lookaheadScope: LookaheadScope? = null,
    animationsEnabled: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable MasonryItemScope.() -> Unit,
) {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val itemScope = remember(bringIntoViewRequester) { MasonryItemScope(bringIntoViewRequester) }

    Box(
        modifier =
            Modifier
                .layoutId(key)
                .then(modifier)
                .bringIntoViewRequester(bringIntoViewRequester)
                .then(
                    if (animationsEnabled && lookaheadScope != null) {
                        Modifier.animateBounds(lookaheadScope = lookaheadScope)
                    } else {
                        Modifier
                    },
                ),
    ) {
        itemScope.content()
    }
}

class InsetAwareBringIntoViewSpec(
    private val topInsetPx: Float,
    private val bottomInsetPx: Float,
) : BringIntoViewSpec {
    override fun calculateScrollDistance(
        offset: Float,
        size: Float,
        containerSize: Float,
    ): Float {
        val visibleStart = topInsetPx.coerceIn(0f, containerSize)
        val visibleEnd = (containerSize - bottomInsetPx).coerceIn(visibleStart, containerSize)
        val visibleSize = visibleEnd - visibleStart
        val itemEnd = offset + size

        return when {
            size > visibleSize -> offset - visibleStart
            offset < visibleStart -> offset - visibleStart
            itemEnd > visibleEnd -> itemEnd - visibleEnd
            else -> 0f
        }
    }
}

class MasonryItemScope(
    private val bringIntoViewRequester: BringIntoViewRequester,
) {
    suspend fun bringIntoView() {
        bringIntoViewRequester.bringIntoView()
    }
}

enum class MasonryLanePolicy {
    StableBalanced,
    Rebalanced,
    RoundRobin,
}

class StableMasonryState {
    var columnCount: Int = 0
    internal var lookaheadColumnCount = 0
    var draggedKey by mutableStateOf<String?>(null)
    var fingerY by mutableFloatStateOf(0f)
    var grabOffset = 0f
    var itemBounds = emptyMap<String, IntRect>()
        internal set
    var laneByKey by mutableStateOf(mutableMapOf<String, Int>())
        private set
    internal var itemHeights by mutableStateOf(emptyMap<String, Int>())
    internal val pendingItems = mutableStateMapOf<String, Int>()
    internal var pickupOrder: List<String>? = null
    internal var anchorY = 0f
    internal var contentShift = 0f
    internal var raisedKey: String? = null
    internal val offsets = mutableStateMapOf<String, Offset>()
    internal var pendingScroll by mutableFloatStateOf(0f)
    internal var pinNext = false
    internal var lastBases = emptyMap<String, Offset>()
    internal var lastVirtualScroll = 0f
    internal var tracksScroll = false
    internal var lastStructure = emptyList<Any>()
    internal var heightFloor = 0f

    internal suspend fun animate(
        scrollState: ScrollState,
        animateItems: () -> Boolean,
    ) {
        val velocities = mutableMapOf<String, Offset>()
        while (true) {
            snapshotFlow { offsets.isNotEmpty() || pendingScroll != 0f }.first { it }
            var lastFrame = withFrameNanos { it }
            while (offsets.isNotEmpty() || pendingScroll != 0f) {
                withFrameNanos { frame ->
                    val time = ((frame - lastFrame) / 1_000_000_000f).coerceAtMost(0.05f)
                    lastFrame = frame
                    val decay = exp(-20f * time)
                    for ([key, offset] in offsets.toList()) {
                        val velocity = velocities[key] ?: Offset.Zero
                        val nextOffset = (offset + (velocity + offset * 20f) * time) * decay
                        val nextVelocity = (velocity - (velocity + offset * 20f) * (20f * time)) * decay
                        if (!animateItems() || (nextOffset.getDistance() < 0.5f && nextVelocity.getDistance() < 10f)) {
                            offsets.remove(key)
                            velocities.remove(key)
                        } else {
                            offsets[key] = nextOffset
                            velocities[key] = nextVelocity
                        }
                    }
                    if (pendingScroll != 0f) {
                        pendingScroll -= scrollState.dispatchRawDelta(pendingScroll)
                        if (pendingScroll != 0f) {
                            pendingScroll = 0f
                            pinNext = true
                        }
                    }
                }
            }
        }
    }

    fun deferItems(except: String? = null) {
        draggedKey = null
        pendingItems.clear()
        pendingItems.putAll(itemHeights.filterKeys { it != except })
    }

    suspend fun composePendingItems(order: List<String>) {
        order.filter { it in pendingItems }.forEach {
            withFrameNanos {}
            pendingItems.remove(it)
        }
        pendingItems.clear()
    }

    fun rebalance(
        fixedKeys: Set<String> = emptySet(),
        preferredKeys: Set<String> = emptySet(),
    ) {
        if (columnCount <= 1 || itemHeights.isEmpty()) return

        fun balance(preservedKeys: Set<String>): Pair<MutableMap<String, Int>, Int> {
            val laneHeights = IntArray(columnCount)
            val lanes = mutableMapOf<String, Int>()
            for ([key, height] in itemHeights) {
                val lane =
                    laneByKey[key]
                        ?.takeIf { key in preservedKeys && it in laneHeights.indices }
                        ?: laneHeights.indices.minBy { laneHeights[it] }
                lanes[key] = lane
                laneHeights[lane] += height
            }
            return lanes to laneHeights.max()
        }

        val stable = balance(fixedKeys + preferredKeys)
        val relaxed = if (preferredKeys.isEmpty()) stable else balance(fixedKeys)
        laneByKey = if (stable.second > relaxed.second * 1.2f) relaxed.first else stable.first
    }
}
