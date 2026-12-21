package com.hansholz.bestenotenapp.notifications

internal data class TimetableNotificationPayload(
    val id: Int,
    val title: String,
    val body: String,
    val bigText: String? = null,
    val summary: Boolean = false,
)

internal expect object TimetableNotificationNotifier {
    val isSupported: Boolean

    fun isEnabled(): Boolean

    fun shownIds(tag: String): Set<Int>

    fun show(
        tag: String,
        date: String,
        payloads: List<TimetableNotificationPayload>,
        alert: Boolean,
    ): Boolean

    fun cancel(
        tag: String,
        ids: Set<Int>,
    )
}
