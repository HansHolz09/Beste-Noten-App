package com.hansholz.bestenotenapp.navigation

import androidx.compose.runtime.mutableStateOf

object AppShortcuts {
    val pendingRoute = mutableStateOf<String?>(null)

    fun open(route: String) {
        pendingRoute.value = route
    }
}
