package com.hansholz.bestenotenapp.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput

fun Modifier.onSecondaryClick(
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier =
    if (!enabled) {
        this
    } else {
        pointerInput(onClick) {
            awaitEachGesture {
                var event: PointerEvent
                do {
                    event = awaitPointerEvent(PointerEventPass.Initial)
                } while (event.type != PointerEventType.Press)
                if (event.buttons.isSecondaryPressed || (event.buttons.isPrimaryPressed && event.keyboardModifiers.isCtrlPressed)) {
                    event.changes.forEach { it.consume() }
                    onClick()
                    return@awaitEachGesture
                }
                val down = event.changes.first()
                var released = false
                withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                    while (!released) {
                        val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
                        released = change == null || !change.pressed || (change.position - down.position).getDistance() > viewConfiguration.touchSlop
                    }
                }
                if (!released) {
                    onClick()
                    do {
                        event = awaitPointerEvent(PointerEventPass.Initial)
                        event.changes.forEach { it.consume() }
                    } while (event.changes.any { it.pressed })
                }
            }
        }
    }
