@file:OptIn(ExperimentalComposeUiApi::class, ExperimentalForeignApi::class)

package com.hansholz.bestenotenapp

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeUIViewController
import com.hansholz.bestenotenapp.components.KeepMotionDurationScale
import com.hansholz.bestenotenapp.components.NativeAppearanceSelector
import com.hansholz.bestenotenapp.components.NativeCalendarDatePicker
import com.hansholz.bestenotenapp.components.NativeColorPicker
import com.hansholz.bestenotenapp.components.NativeDatePicker
import com.hansholz.bestenotenapp.components.NativeDialogBackdrop
import com.hansholz.bestenotenapp.components.NativeDropdownMenu
import com.hansholz.bestenotenapp.components.NativePrimaryTabRow
import com.hansholz.bestenotenapp.components.NativeSlider
import com.hansholz.bestenotenapp.components.NativeSwitch
import com.hansholz.bestenotenapp.components.NativeTimePicker
import com.hansholz.bestenotenapp.components.enhanced.EnhancedNativeTextInputProvider
import com.hansholz.bestenotenapp.components.enhanced.setNativeHapticsEnabled
import com.hansholz.bestenotenapp.components.hideNativeSwitches
import com.hansholz.bestenotenapp.components.hideVisibleNativeDateTimePickers
import com.hansholz.bestenotenapp.components.nativeDropdownIcon
import com.hansholz.bestenotenapp.components.prewarmNativeDateTimePickers
import com.hansholz.bestenotenapp.components.rememberNativeAlignmentHaptic
import com.hansholz.bestenotenapp.components.rememberTrackpadBackController
import com.hansholz.bestenotenapp.components.trackpadBackContent
import com.hansholz.bestenotenapp.main.App
import com.hansholz.bestenotenapp.main.LocalBiometricAuthenticationAvailable
import com.hansholz.bestenotenapp.main.LocalGlobalEasterEgg
import com.hansholz.bestenotenapp.main.LocalHideNativeDateTimePickers
import com.hansholz.bestenotenapp.main.LocalHideNativeInterop
import com.hansholz.bestenotenapp.main.LocalNativeAlignmentHaptic
import com.hansholz.bestenotenapp.main.LocalNativeAppearanceSelector
import com.hansholz.bestenotenapp.main.LocalNativeBottomBarPadding
import com.hansholz.bestenotenapp.main.LocalNativeColorPicker
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNativeContentTopPadding
import com.hansholz.bestenotenapp.main.LocalNativeDatePicker
import com.hansholz.bestenotenapp.main.LocalNativeDialogBackdrop
import com.hansholz.bestenotenapp.main.LocalNativeDropdownIcon
import com.hansholz.bestenotenapp.main.LocalNativeDropdownMenu
import com.hansholz.bestenotenapp.main.LocalNativeInfoPopover
import com.hansholz.bestenotenapp.main.LocalNativePrimaryTabRow
import com.hansholz.bestenotenapp.main.LocalNativeSlider
import com.hansholz.bestenotenapp.main.LocalNativeSwitch
import com.hansholz.bestenotenapp.main.LocalNativeTimePicker
import com.hansholz.bestenotenapp.main.LocalNativeToastLift
import com.hansholz.bestenotenapp.main.LocalNativeTopBarAction
import com.hansholz.bestenotenapp.main.LocalNavigationDrawerTopPadding
import com.hansholz.bestenotenapp.main.LocalPrewarmNativeDateTimePickers
import com.hansholz.bestenotenapp.main.LocalVerticalBarInsetReduction
import com.hansholz.bestenotenapp.screens.website.BesteSchuleWebsite
import com.hansholz.bestenotenapp.theme.LocalNativeSystemIsDark
import com.hansholz.bestenotenapp.theme.LocalSystemAccessibility
import com.hansholz.bestenotenapp.theme.rememberSystemAccessibility
import com.hansholz.bestenotenapp.utils.isInWindowMode
import eu.anifantakis.lib.ksafe.biometrics.KSafeBiometrics
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.Graphics
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSFileManager
import platform.Foundation.NSValue
import platform.UIKit.UIColor
import platform.UIKit.UIViewController
import platform.UIKit.valueWithCGRect

fun mainViewController(nativeBridge: NativeComponentBridge? = null): UIViewController {
    Graphics.fontCacheLimit = 16 shl 20 // Skia's 2 MB default is too small for retina glyphs, so animated text keeps getting re-rasterized
    Graphics.fontCacheCountLimit = 8192
    val controller =
        ComposeUIViewController(configure = {
            opaque = nativeBridge == null
            onFocusBehavior = OnFocusBehavior.DoNothing
            // iDroid's Metal emulation doesn't synchronize IOSurface contents implicitly, so native views drift from the Compose content there unless it renders on the main thread
            parallelRendering = !NSFileManager.defaultManager.fileExistsAtPath("/System/Library/Extensions/reims-graphics.bundle")
        }) {
            KeepMotionDurationScale()
            val nativeComponentsEnabled = nativeBridge?.enabledState ?: remember { mutableStateOf(false) }
            val biometricAuthenticationAvailable = remember { runBlocking { KSafeBiometrics.biometricsAvailable() } }
            val trackpadBack =
                nativeBridge?.let { bridge ->
                    rememberTrackpadBackController().also { backController ->
                        DisposableEffect(backController) {
                            bridge.trackpadBack = backController
                            onDispose { bridge.trackpadBack = null }
                        }
                    }
                }
            val density = LocalDensity.current.density.toDouble()
            CompositionLocalProvider(
                LocalNavigationDrawerTopPadding provides if (isInWindowMode()) 50.dp else null,
                LocalBiometricAuthenticationAvailable provides biometricAuthenticationAvailable,
                LocalNativeComponentsEnabled provides nativeComponentsEnabled,
                LocalNativeAlignmentHaptic provides rememberNativeAlignmentHaptic(),
                LocalNativeSystemIsDark provides nativeBridge?.systemIsDarkState?.value,
                LocalSystemAccessibility provides rememberSystemAccessibility(),
                LocalNativeContentTopPadding provides nativeBridge?.contentTopInsetState?.value?.dp,
                LocalNativeToastLift provides (nativeBridge?.toastLiftState?.value ?: 0.0).dp,
                LocalNativeBottomBarPadding provides nativeBridge?.contentBottomBarInsetState?.value?.dp,
                LocalVerticalBarInsetReduction provides nativeBridge?.verticalBarInsetReductionState?.value,
                LocalNativeDialogBackdrop provides { modifier, glassFrames ->
                    NativeDialogBackdrop(modifier, glassFrames)
                },
                LocalNativeColorPicker provides { color, anchorBounds, onColorChanged, onDismiss ->
                    NativeColorPicker(color, anchorBounds, onColorChanged, onDismiss)
                },
                LocalNativeDatePicker provides { selected, onSelected, isSelectableDate, modifier ->
                    if (isSelectableDate != null) {
                        NativeCalendarDatePicker(selected, onSelected, isSelectableDate, modifier)
                    } else {
                        NativeDatePicker(selected, onSelected, modifier)
                    }
                },
                LocalNativeTimePicker provides { hour, minute, onTimeChanged, modifier ->
                    NativeTimePicker(hour, minute, onTimeChanged, modifier)
                },
                LocalHideNativeDateTimePickers provides { hideVisibleNativeDateTimePickers() },
                LocalPrewarmNativeDateTimePickers provides { prewarmNativeDateTimePickers() },
                LocalNativePrimaryTabRow provides
                    nativeBridge?.let { bridge ->
                        { labels, selected, onSelected, enabled, modifier, visibilityScope ->
                            NativePrimaryTabRow(bridge, labels, selected, onSelected, enabled, modifier, visibilityScope)
                        }
                    },
                LocalNativeInfoPopover provides
                    nativeBridge?.infoPopover?.takeIf { nativeComponentsEnabled.value }?.let { show ->
                        { text, bounds ->
                            show(text, bounds?.let { NSValue.valueWithCGRect(CGRectMake(it.left / density, it.top / density, it.width / density, it.height / density)) })
                        }
                    },
                LocalNativeTopBarAction provides
                    nativeBridge?.let { bridge ->
                        { title, description, onClick ->
                            val currentOnClick by rememberUpdatedState(onClick)
                            val action = remember { { currentOnClick() } }
                            LaunchedEffect(title, description) {
                                if (title != null) bridge.showTopBarAction(title, description, action) else bridge.hideTopBarAction(action)
                            }
                            DisposableEffect(action) {
                                onDispose { bridge.hideTopBarAction(action) }
                            }
                        }
                    },
                LocalGlobalEasterEgg provides { type -> nativeBridge?.showEasterEgg(type) },
                LocalHideNativeInterop provides { hideNativeSwitches() },
                LocalNativeSwitch provides { checked, onCheckedChange, enabled, modifier, fadeIn, visible, accessibilityLabel ->
                    NativeSwitch(checked, onCheckedChange, enabled, modifier, fadeIn, visible, accessibilityLabel)
                },
                LocalNativeAppearanceSelector provides { selected, onSelected, modifier ->
                    NativeAppearanceSelector(selected, onSelected, modifier)
                },
                LocalNativeDropdownMenu provides
                    nativeBridge?.dropdownButtonFactory?.let { createButton ->
                        { expanded, onDismissRequest, onClosed, options, selectedIndex, onSelect, modifier ->
                            NativeDropdownMenu(createButton, expanded, onDismissRequest, onClosed, options, selectedIndex, onSelect, modifier)
                        }
                    },
                LocalNativeDropdownIcon provides remember { nativeDropdownIcon() },
                LocalNativeSlider provides { selected, onSelected, enabled, modifier, maxIndex, accessibilityLabel, accessibilityValue ->
                    NativeSlider(selected, onSelected, enabled, modifier, maxIndex, accessibilityLabel, accessibilityValue)
                },
            ) {
                LaunchedEffect(BesteSchuleWebsite.isAvailable) { nativeBridge?.websiteAvailabilityChanged(BesteSchuleWebsite.isAvailable) }
                EnhancedNativeTextInputProvider {
                    Box(trackpadBack?.let { Modifier.trackpadBackContent(it) } ?: Modifier) {
                        App(
                            theme = { isDark, usesSystemAppearance ->
                                nativeBridge?.updateTheme(isDark, usesSystemAppearance)
                            },
                            colors = { colors -> nativeBridge?.updateColorScheme(colors) },
                            onNavHostReady = { controller -> nativeBridge?.attach(controller) },
                            onRootDestinationChanged = { route -> nativeBridge?.rootDestinationChanged(route) },
                            onFragmentDestinationChanged = { route -> nativeBridge?.fragmentDestinationChanged(route) },
                            onCanNavigateBackChanged = { canNavigateBack -> nativeBridge?.canNavigateBackChanged(canNavigateBack) },
                            onOfflineStatusChanged = { offline -> nativeBridge?.offlineStatusChanged(offline) },
                            onAnimationsEnabledChanged = { enabled -> nativeBridge?.updateAnimationsEnabled(enabled) },
                            onNativeHapticsEnabledChanged = { enabled -> setNativeHapticsEnabled(enabled) },
                        )
                    }
                }
            }
        }
    if (nativeBridge != null) {
        controller.view.backgroundColor = UIColor.clearColor
        controller.view.opaque = false
    }
    return controller
}
