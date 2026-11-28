package com.hansholz.bestenotenapp.reviews

import com.hansholz.bestenotenapp.security.KSafeProvider
import eu.anifantakis.lib.ksafe.KSafe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

internal class StoreReviewManager(
    kSafe: KSafe,
    private val scope: CoroutineScope,
    private val canRequest: () -> Boolean,
) {
    private val storage = KSafeProvider(kSafe)
    private var pendingRequest: Job? = null
    private var pendingUntil: TimeMark? = null

    fun recordUsage() {
        if (StoreReview.isSupported && storage.get("reviewPromptNextAt", 0L) == 0L) scheduleNext(3.days)
    }

    fun cancelPending() {
        pendingRequest?.cancel()
        pendingRequest = null
    }

    fun completedAction() {
        cancelPending()
        if (!StoreReview.isSupported || !isDue()) return
        pendingUntil = TimeSource.Monotonic.markNow() + 15.seconds
        launchPending()
    }

    fun userInteracted() {
        if (pendingRequest?.isActive != true) return
        if (pendingUntil?.hasPassedNow() != false) cancelPending() else launchPending()
    }

    private fun launchPending() {
        pendingRequest?.cancel()
        pendingRequest =
            scope.launch {
                delay(1500.milliseconds)
                if (canRequest() && isDue()) StoreReview.requestReview { scheduleNext(60.days) }
            }
    }

    private fun scheduleNext(delay: Duration) = storage.put("reviewPromptNextAt", Clock.System.now().toEpochMilliseconds() + delay.inWholeMilliseconds)

    private fun isDue(): Boolean {
        val nextRequestAt = storage.get("reviewPromptNextAt", 0L)
        return nextRequestAt > 0L && Clock.System.now().toEpochMilliseconds() >= nextRequestAt
    }

    fun openReviewPage() {
        cancelPending()
        if (!StoreReview.isSupported) return
        StoreReview.openReviewPage()
        storage.put("reviewPromptNextAt", Long.MAX_VALUE)
    }
}
