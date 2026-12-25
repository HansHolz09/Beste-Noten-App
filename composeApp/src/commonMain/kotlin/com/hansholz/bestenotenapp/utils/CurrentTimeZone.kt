package com.hansholz.bestenotenapp.utils

import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeSource

private var cachedTimeZone: Pair<TimeZone, TimeSource.Monotonic.ValueTimeMark>? = null

// TimeZone.currentSystemDefault() reads the time zone database on every call on iOS
val currentTimeZone: TimeZone
    get() =
        cachedTimeZone?.takeIf { it.second.elapsedNow() < 1.minutes }?.first
            ?: TimeZoneContext.System.currentTimeZone().also { cachedTimeZone = it to TimeSource.Monotonic.markNow() }
