package com.hansholz.bestenotenapp.screens.home

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.hansholz.bestenotenapp.components.MasonryItem
import com.hansholz.bestenotenapp.components.MasonryItemScope
import com.hansholz.bestenotenapp.components.StableMasonryState
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.main.LocalHomeCardOrder
import com.hansholz.bestenotenapp.main.LocalNativeAlignmentHaptic
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal val HomeCardOrder =
    listOf(
        "grades-card",
        "abitur-card",
        "timetable-card",
        "subjects-and-teachers-card",
        "website-card",
        "stats-card",
        "times-card",
        "account-and-school-card",
    )

internal fun resolveHomeCardOrder(saved: List<String>): List<String> =
    saved.filter { it in HomeCardOrder }.distinct().toMutableList().apply {
        HomeCardOrder.forEachIndexed { index, key ->
            if (key !in this) add(if (index == 0) 0 else indexOf(HomeCardOrder[index - 1]) + 1, key)
        }
    }

@Composable
fun HomeCard(
    key: String,
    state: StableMasonryState,
    scrollState: ScrollState,
    contentPadding: PaddingValues,
    content: @Composable MasonryItemScope.() -> Unit,
) = kSafeProviderCompose {
    val scope = rememberCoroutineScope()
    val vibrator = rememberEnhancedVibrator()
    val nativeAlignmentHaptic = LocalNativeAlignmentHaptic.current
    var homeCardOrder by LocalHomeCardOrder.current
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    MasonryItem(
        key = key,
        modifier =
            Modifier
                .onGloballyPositioned { coordinates = it }
                .pointerInput(key) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(PointerEventPass.Initial).changes.forEach {
                                if (state.draggedKey == key && it.changedToUpIgnoreConsumed()) it.consume()
                            }
                        }
                    }
                }.pointerInput(key, contentPadding) {
                    val edge = 64.dp.toPx()
                    val top = contentPadding.calculateTopPadding().toPx()
                    val bottom = contentPadding.calculateBottomPadding().toPx()
                    val toFingerY = { position: Offset ->
                        val y = coordinates?.let { it.parentLayoutCoordinates?.localPositionOf(it, position)?.y } ?: position.y
                        (y - scrollState.value).coerceIn(-top, (scrollState.viewportSize - top).coerceAtLeast(-top))
                    }
                    var dragJob: Job? = null
                    val endDrag = {
                        if (state.draggedKey == key) {
                            state.draggedKey = null
                            vibrator.enhancedVibrateN(EnhancedVibrations.TICK)
                        }
                    }
                    detectDragGesturesAfterLongPress(
                        onDragStart = { startOffset ->
                            state.fingerY = toFingerY(startOffset)
                            state.grabOffset = startOffset.y
                            state.draggedKey = key
                            vibrator.enhancedVibrateN(EnhancedVibrations.TICK)
                            dragJob?.cancel()
                            dragJob =
                                scope.launch {
                                    var swapBounds = emptyMap<String, IntRect>()
                                    while (true) {
                                        withFrameNanos {}
                                        if (state.draggedKey != key) break
                                        val bottomEdge = scrollState.viewportSize - top - bottom - edge
                                        val scrollDelta =
                                            when {
                                                state.fingerY < edge -> state.fingerY - edge
                                                state.fingerY > bottomEdge -> state.fingerY - bottomEdge
                                                else -> 0f
                                            }.coerceIn(-edge, edge) / 8
                                        if (scrollDelta != 0f) scrollState.dispatchRawDelta(scrollDelta)
                                        val bounds = state.itemBounds.takeIf { it !== swapBounds } ?: continue
                                        val draggedCenter = (bounds[key] ?: continue).center.y
                                        val visibleOrder = homeCardOrder.filter { it in bounds }
                                        val index = visibleOrder.indexOf(key)
                                        val target =
                                            visibleOrder.getOrNull(index - 1)?.takeIf { bounds.getValue(it).center.y > draggedCenter }
                                                ?: visibleOrder.getOrNull(index + 1)?.takeIf { bounds.getValue(it).center.y < draggedCenter }
                                                ?: continue
                                        homeCardOrder =
                                            homeCardOrder.toMutableList().apply {
                                                val targetIndex = indexOf(target)
                                                remove(key)
                                                add(targetIndex, key)
                                            }
                                        put("homeCardOrder", homeCardOrder)
                                        swapBounds = bounds
                                        vibrator.enhancedVibrateN(EnhancedVibrations.LOW_TICK)
                                        coordinates?.let { nativeAlignmentHaptic?.invoke(it.localToRoot(Offset(it.size.width / 2f, state.grabOffset))) }
                                    }
                                }
                        },
                        onDragEnd = endDrag,
                        onDragCancel = endDrag,
                    ) { change, _ ->
                        state.fingerY = toFingerY(change.position)
                    }
                },
    ) {
        val pendingHeight = state.pendingItems[key]
        if (pendingHeight != null) {
            Spacer(Modifier.height(with(LocalDensity.current) { pendingHeight.toDp() }))
        } else {
            content()
        }
    }
}
