package com.hansholz.bestenotenapp

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hansholz.bestenotenapp.components.TrackpadBackController
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrator
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.hideNativeSwitches
import com.hansholz.bestenotenapp.components.showNativeSwitches
import platform.Foundation.NSValue
import platform.UIKit.UIButton
import platform.UIKit.UIView

class NativeComponentBridge {
    internal val enabledState = mutableStateOf(true)
    internal val selectedFragmentState = mutableStateOf("home")
    internal val themeColorSchemeState = mutableStateOf<ColorScheme?>(null)
    internal val themeIsDarkState = mutableStateOf(false)
    internal val animationsEnabledState = mutableStateOf(true)
    internal val systemIsDarkState = mutableStateOf(false)
    internal val easterEggState = mutableStateOf<String?>(null)
    internal val sidebarTopInsetState = mutableStateOf(15.0)
    internal val contentTopInsetState = mutableStateOf(0.0)
    internal val toastLiftState = mutableStateOf(0.0)
    internal val contentBottomBarInsetState = mutableStateOf(0.0)
    internal val verticalBarInsetReductionState = mutableStateOf(WindowInsets(0.dp))
    internal var easterEggOverlayView: UIView? = null
    internal var trackpadBack: TrackpadBackController? = null
    internal var dropdownButtonFactory: (() -> UIButton)? = null

    private var navController: NavController? = null
    private var rootDestinationChanged: ((String) -> Unit)? = null
    private var fragmentDestinationChanged: ((String) -> Unit)? = null
    private var canNavigateBackChanged: ((Boolean) -> Unit)? = null
    private var themeChanged: ((Boolean, Boolean) -> Unit)? = null
    private var primaryTabsChanged: ((String, Int, Boolean) -> Unit)? = null
    private var primaryTabsVisibilityChanged: ((Double) -> Unit)? = null
    private var offlineStatusChanged: ((Boolean) -> Unit)? = null
    private var primaryTabsOwner: String? = null
    private var primaryTabSelected: ((Int) -> Unit)? = null
    private var primaryTabsEnabled = true
    private val stickyHeaderColors = mutableMapOf<Boolean, Int>()
    private var stickyHeaderColorChanged: ((Int, Boolean) -> Unit)? = null
    internal var infoPopover: ((String, NSValue?) -> Unit)? = null
    private var topBarActionChanged: ((String?, String) -> Unit)? = null
    private var topBarAction: (() -> Unit)? = null
    private var websiteAvailable = false
    private var websiteAvailabilityChanged: ((Boolean) -> Unit)? = null

    fun setCallbacks(
        onRootDestinationChanged: (String) -> Unit,
        onFragmentDestinationChanged: (String) -> Unit,
        onCanNavigateBackChanged: (Boolean) -> Unit,
        onThemeChanged: (Boolean, Boolean) -> Unit,
        onPrimaryTabsChanged: (String, Int, Boolean) -> Unit,
        onPrimaryTabsVisibilityChanged: (Double) -> Unit,
        onOfflineStatusChanged: (Boolean) -> Unit,
    ) {
        rootDestinationChanged = onRootDestinationChanged
        fragmentDestinationChanged = onFragmentDestinationChanged
        canNavigateBackChanged = onCanNavigateBackChanged
        themeChanged = onThemeChanged
        primaryTabsChanged = onPrimaryTabsChanged
        primaryTabsVisibilityChanged = onPrimaryTabsVisibilityChanged
        offlineStatusChanged = onOfflineStatusChanged
    }

    /** Receives the ARGB color of the sticky headers with reduced transparency and whether it belongs to the dark theme. */
    fun setStickyHeaderColorCallback(callback: (Int, Boolean) -> Unit) {
        stickyHeaderColorChanged = callback
        stickyHeaderColors.forEach { [isDark, color] -> callback(color, isDark) }
    }

    fun setWebsiteAvailabilityCallback(callback: (Boolean) -> Unit) {
        websiteAvailabilityChanged = callback
        callback(websiteAvailable)
    }

    fun setInfoPopoverCallback(callback: (String, NSValue?) -> Unit) {
        infoPopover = callback
    }

    fun setTopBarActionCallback(callback: (String?, String) -> Unit) {
        topBarActionChanged = callback
    }

    fun performTopBarAction() {
        topBarAction?.invoke()
        performClickHaptic()
    }

    fun setDropdownButtonFactory(factory: () -> UIButton) {
        dropdownButtonFactory = factory
    }

    fun selectFragment(route: String) {
        selectedFragmentState.value = route
        val controller = navController ?: return
        if (controller.currentDestination?.route == route) return
        controller.navigate(route) {
            launchSingleTop = true
            popUpTo(controller.graph.startDestinationId) {
                saveState = false
            }
            restoreState = false
        }
    }

    fun performClickHaptic() {
        EnhancedVibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
    }

    fun navigateBack(): Boolean = navController?.takeIf { it.previousBackStackEntry != null }?.popBackStack() ?: false

    fun trackpadBackShouldBegin(): Boolean = trackpadBack?.shouldBegin() == true

    fun trackpadBackChanged(fraction: Double) {
        trackpadBack?.changed(fraction)
    }

    fun trackpadBackEnded(complete: Boolean) {
        trackpadBack?.ended(complete)
    }

    fun showEasterEgg(type: String) {
        easterEggOverlayView?.hidden = false
        easterEggState.value = null
        easterEggState.value = type
    }

    fun sidebarTopInsetChanged(points: Double) {
        if (sidebarTopInsetState.value != points) sidebarTopInsetState.value = points
    }

    fun contentTopInsetChanged(points: Double) {
        if (contentTopInsetState.value != points) contentTopInsetState.value = points
    }

    fun contentBottomBarInsetChanged(
        points: Double,
        toastLift: Double,
    ) {
        toastLiftState.value = toastLift
        if (contentBottomBarInsetState.value != points) contentBottomBarInsetState.value = points
    }

    fun verticalBarInsetReductionChanged(
        left: Double,
        right: Double,
    ) {
        val insets = WindowInsets(left = left.dp, right = right.dp)
        if (verticalBarInsetReductionState.value != insets) verticalBarInsetReductionState.value = insets
    }

    fun systemAppearanceChanged(isDark: Boolean) {
        if (systemIsDarkState.value != isDark) systemIsDarkState.value = isDark
    }

    fun selectPrimaryTab(index: Int): Boolean {
        if (!primaryTabsEnabled) return false
        primaryTabSelected?.invoke(index)
        return true
    }

    internal fun showPrimaryTabs(
        owner: String,
        labels: List<String>,
        selectedIndex: Int,
        onSelected: (Int) -> Unit,
        enabled: Boolean,
        replaceOwner: Boolean = true,
    ) {
        if (!replaceOwner && primaryTabsOwner != null && primaryTabsOwner != owner) return
        val ownerChanged = primaryTabsOwner != owner
        primaryTabsOwner = owner
        primaryTabSelected = onSelected
        primaryTabsEnabled = enabled
        primaryTabsChanged?.invoke(labels.joinToString("\u001F"), selectedIndex, true)
        if (ownerChanged) primaryTabsVisibilityChanged?.invoke(1.0)
    }

    internal fun primaryTabsVisibilityChanged(
        owner: String,
        visibility: Double,
    ) {
        if (primaryTabsOwner != owner) return
        primaryTabsVisibilityChanged?.invoke(visibility.coerceIn(0.0, 1.0))
    }

    internal fun hidePrimaryTabs(owner: String) {
        if (primaryTabsOwner != owner) return
        primaryTabsOwner = null
        primaryTabSelected = null
        primaryTabsChanged?.invoke("", 0, false)
    }

    internal fun showTopBarAction(
        title: String,
        description: String,
        action: () -> Unit,
    ) {
        topBarAction = action
        topBarActionChanged?.invoke(title, description)
    }

    internal fun hideTopBarAction(action: () -> Unit) {
        if (topBarAction !== action) return
        topBarAction = null
        topBarActionChanged?.invoke(null, "")
    }

    internal fun attach(controller: NavController) {
        navController = controller
    }

    internal fun websiteAvailabilityChanged(available: Boolean) {
        websiteAvailable = available
        websiteAvailabilityChanged?.invoke(available)
    }

    internal fun offlineStatusChanged(offline: Boolean) {
        offlineStatusChanged?.invoke(offline)
    }

    internal fun rootDestinationChanged(route: String) {
        if (route != "main" && route != "grades") {
            hideNativeSwitches()
        } else {
            showNativeSwitches()
        }
        rootDestinationChanged?.invoke(route)
    }

    internal fun fragmentDestinationChanged(route: String) {
        selectedFragmentState.value = route
        fragmentDestinationChanged?.invoke(route)
    }

    internal fun canNavigateBackChanged(canNavigateBack: Boolean) {
        canNavigateBackChanged?.invoke(canNavigateBack)
    }

    internal fun updateColorScheme(colorScheme: ColorScheme) {
        themeColorSchemeState.value = colorScheme
        // Matches the liquid glass of enhancedHazeEffect with reduced transparency
        val isDark = colorScheme.background.luminance() <= 0.5f
        val color =
            colorScheme.surfaceContainerHighest
                .copy(0.85f)
                .compositeOver(colorScheme.background)
                .toArgb()
        if (stickyHeaderColors[isDark] != color) {
            stickyHeaderColors[isDark] = color
            stickyHeaderColorChanged?.invoke(color, isDark)
        }
    }

    internal fun updateAnimationsEnabled(enabled: Boolean) {
        if (animationsEnabledState.value != enabled) animationsEnabledState.value = enabled
    }

    internal fun updateTheme(
        isDark: Boolean,
        usesSystemAppearance: Boolean,
    ) {
        themeIsDarkState.value = isDark
        themeChanged?.invoke(isDark, usesSystemAppearance)
    }
}
