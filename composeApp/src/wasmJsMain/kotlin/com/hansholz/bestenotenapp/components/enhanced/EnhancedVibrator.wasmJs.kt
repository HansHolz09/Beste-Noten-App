package com.hansholz.bestenotenapp.components.enhanced

internal actual val platformHaptics: PlatformHaptics? = null

actual fun hapticsEnabledByDefault(): Boolean = false

actual fun systemHapticsEnabled(): Boolean = true
