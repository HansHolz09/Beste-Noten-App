package com.hansholz.bestenotenapp.navigation

import androidx.compose.runtime.mutableStateOf
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import kotlinx.datetime.LocalDate

object AppShortcuts {
    val pendingRoute = mutableStateOf<String?>(null)
    val pendingTimetableDate = mutableStateOf<LocalDate?>(null)
    val pendingGradesRefresh = mutableStateOf(false)

    fun open(
        route: String,
        date: String? = null,
        fromNotification: Boolean = false,
    ) {
        pendingTimetableDate.value = parseDateOrNull(date)
        pendingGradesRefresh.value = fromNotification && route == Fragment.Grades.route
        pendingRoute.value = route
    }
}
