package com.hansholz.bestenotenapp.components.enhanced

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.context

private val richHapticsSupported by lazy {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
        FileKit.context.getSystemService(Vibrator::class.java)?.areAllPrimitivesSupported(
            VibrationEffect.Composition.PRIMITIVE_CLICK,
            VibrationEffect.Composition.PRIMITIVE_TICK,
        ) == true
}

internal actual val platformHaptics: PlatformHaptics? = null

actual fun hapticsEnabledByDefault(): Boolean = richHapticsSupported

@Suppress("DEPRECATION")
actual fun systemHapticsEnabled(): Boolean =
    (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || isSystemSettingEnabled(Settings.System.VIBRATE_ON)) &&
        (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || isSystemSettingEnabled(Settings.System.HAPTIC_FEEDBACK_ENABLED))

private fun isSystemSettingEnabled(name: String) = runCatching { Settings.System.getInt(FileKit.context.contentResolver, name, 1) != 0 }.getOrDefault(true)
