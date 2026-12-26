package com.hansholz.bestenotenapp.components.enhanced

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import platform.CoreHaptics.CHHapticEngine
import platform.Foundation.NSArgumentDomain
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSNumber
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UISelectionFeedbackGenerator
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

internal actual val platformHaptics: PlatformHaptics? = IosHaptics

private object IosHaptics : PlatformHaptics {
    override val isSupported by lazy { CHHapticEngine.capabilitiesForHardware().supportsHaptics }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val selection by lazy { UISelectionFeedbackGenerator() }
    private val light by lazy { UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight) }
    private val medium by lazy { UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleMedium) }
    private val heavy by lazy { UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleHeavy) }
    private val soft by lazy { UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleSoft) }
    private val rigid by lazy { UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleRigid) }
    private var pattern: Job? = null

    override fun perform(
        vibration: EnhancedVibrations,
        intensity: Float,
    ) {
        if (!isSupported) return
        when (vibration) {
            CLICK -> light.impact(0.7f * intensity)
            THUD -> Unit
            SPIN -> soft.impact(0.7f * intensity)
            QUICK_RISE -> rigid.impact(0.5f * intensity)
            SLOW_RISE -> medium.impact(0.8f * intensity)
            QUICK_FALL -> soft.impact(0.6f * intensity)
            TICK, LOW_TICK -> selection.tick()
            PAGE_SWIPE -> soft.impact(0.7f * intensity)
            TOGGLE_ON -> rigid.impact(0.7f * intensity)
            TOGGLE_OFF -> light.impact(0.5f * intensity)
            EXPLOSION -> explosion(intensity)
            LOGO_RAIN -> logoRain(intensity)
            WELCOME_LETTER -> light.impact(0.6f * intensity)
            WELCOME_MOTION -> soft.impact(0.4f * intensity)
        }
    }

    private fun explosion(intensity: Float) =
        play {
            heavy.impact(intensity)
            repeat(6) {
                delay(Random.nextInt(40, 90).milliseconds)
                light.impact((0.6f - it * 0.08f) * intensity)
            }
        }

    private fun logoRain(intensity: Float) =
        play {
            repeat(50) {
                light.impact((0.25f + Random.nextFloat() * 0.35f) * intensity)
                delay(Random.nextInt(60, 140).milliseconds)
            }
        }

    private fun play(block: suspend () -> Unit) {
        pattern?.cancel()
        pattern = scope.launch { block() }
    }

    private fun UIImpactFeedbackGenerator.impact(intensity: Float) {
        impactOccurredWithIntensity(intensity.toDouble())
        prepare()
    }

    private fun UISelectionFeedbackGenerator.tick() {
        selectionChanged()
        prepare()
    }
}

actual fun hapticsEnabledByDefault(): Boolean = IosHaptics.isSupported

// The "System Haptics" switch in the sound settings, which UIKit reads without public API
private val soundPreferences by lazy { NSUserDefaults(suiteName = "com.apple.preferences.sounds") }

private var nativeHapticsEnabled = true

actual fun systemHapticsEnabled(): Boolean {
    if (!nativeHapticsEnabled) overrideSystemHaptics(false)
    return ((soundPreferences.objectForKey("effects-haptic") as? NSNumber)?.boolValue ?: true)
        .also { if (!nativeHapticsEnabled) overrideSystemHaptics(true) }
}

internal fun setNativeHapticsEnabled(enabled: Boolean) {
    if (nativeHapticsEnabled == enabled) return
    nativeHapticsEnabled = enabled
    overrideSystemHaptics(!enabled)
}

// UIKit's controls have no API to mute their haptics, but follow the system switch, which the argument domain overrides for this process only
private fun overrideSystemHaptics(disabled: Boolean) {
    val defaults = NSUserDefaults.standardUserDefaults
    val arguments = defaults.volatileDomainForName(NSArgumentDomain) - "effects-haptic"
    defaults.setVolatileDomain(if (disabled) arguments + ("effects-haptic" to false) else arguments, NSArgumentDomain)
    // UIKit caches the switch and doesn't observe this change on real devices, but re-reads it on this notification
    NSNotificationCenter.defaultCenter.postNotificationName("UIAccessibilityForceTouchStatusChangedNotification", `object` = null)
}
