package com.hansholz.bestenotenapp.notifications

internal actual object TimetableNotificationNotifier {
    actual val isSupported: Boolean = false

    actual fun isEnabled(): Boolean = false

    actual fun shownIds(tag: String): Set<Int> = emptySet()

    actual fun show(
        tag: String,
        date: String,
        payloads: List<TimetableNotificationPayload>,
        alert: Boolean,
    ): Boolean = false

    actual fun cancel(
        tag: String,
        ids: Set<Int>,
    ) = Unit
}
