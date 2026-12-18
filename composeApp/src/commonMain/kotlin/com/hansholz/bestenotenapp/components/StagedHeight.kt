package com.hansholz.bestenotenapp.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout

@Composable
fun Modifier.stagedHeight(stages: Int = 5): Modifier {
    var stage by remember { mutableIntStateOf(1) }
    LaunchedEffect(Unit) {
        while (stage < stages) {
            withFrameNanos {}
            stage++
        }
    }
    return layout { measurable, constraints ->
        val maxHeight = constraints.maxHeight * stage / stages
        val placeable = measurable.measure(constraints.copy(minHeight = minOf(constraints.minHeight, maxHeight), maxHeight = maxHeight))
        layout(placeable.width, if (stage < stages) constraints.maxHeight else placeable.height) { placeable.place(0, 0) }
    }
}
