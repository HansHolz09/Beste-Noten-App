package com.hansholz.bestenotenapp.ios

import platform.Foundation.NSValue
import platform.UIKit.UIButton
import com.hansholz.bestenotenapp.NativeComponentBridge as AppNativeComponentBridge

public class NativeComponentBridge {
    internal val appBridge = AppNativeComponentBridge()

    public fun setCallbacks(
        onRootDestinationChanged: (String) -> Unit,
        onFragmentDestinationChanged: (String) -> Unit,
        onCanNavigateBackChanged: (Boolean) -> Unit,
        onThemeChanged: (Boolean, Boolean) -> Unit,
        onPrimaryTabsChanged: (String, Int, Boolean) -> Unit,
        onPrimaryTabsVisibilityChanged: (Double) -> Unit,
        onOfflineStatusChanged: (Boolean) -> Unit,
    ): Unit = appBridge.setCallbacks(
        onRootDestinationChanged,
        onFragmentDestinationChanged,
        onCanNavigateBackChanged,
        onThemeChanged,
        onPrimaryTabsChanged,
        onPrimaryTabsVisibilityChanged,
        onOfflineStatusChanged,
    )

    public fun setStickyHeaderColorCallback(callback: (Int, Boolean) -> Unit): Unit = appBridge.setStickyHeaderColorCallback(callback)

    public fun setWebsiteAvailabilityCallback(callback: (Boolean) -> Unit): Unit = appBridge.setWebsiteAvailabilityCallback(callback)

    public fun setInfoPopoverCallback(callback: (String, NSValue?) -> Unit): Unit = appBridge.setInfoPopoverCallback(callback)

    public fun setTopBarActionCallback(callback: (String?, String) -> Unit): Unit = appBridge.setTopBarActionCallback(callback)

    public fun performTopBarAction(): Unit = appBridge.performTopBarAction()

    public fun setDropdownButtonFactory(factory: () -> UIButton): Unit = appBridge.setDropdownButtonFactory(factory)

    public fun selectFragment(route: String): Unit = appBridge.selectFragment(route)

    public fun performClickHaptic(): Unit = appBridge.performClickHaptic()

    public fun navigateBack(): Boolean = appBridge.navigateBack()

    public fun trackpadBackShouldBegin(): Boolean = appBridge.trackpadBackShouldBegin()

    public fun trackpadBackChanged(fraction: Double): Unit = appBridge.trackpadBackChanged(fraction)

    public fun trackpadBackEnded(complete: Boolean): Unit = appBridge.trackpadBackEnded(complete)

    public fun selectPrimaryTab(index: Int): Boolean = appBridge.selectPrimaryTab(index)

    public fun showEasterEgg(type: String): Unit = appBridge.showEasterEgg(type)

    public fun sidebarTopInsetChanged(points: Double): Unit = appBridge.sidebarTopInsetChanged(points)

    public fun contentTopInsetChanged(points: Double): Unit = appBridge.contentTopInsetChanged(points)

    public fun contentBottomBarInsetChanged(
        points: Double,
        toastLift: Double,
    ): Unit = appBridge.contentBottomBarInsetChanged(points, toastLift)

    public fun verticalBarInsetReductionChanged(
        left: Double,
        right: Double,
    ): Unit = appBridge.verticalBarInsetReductionChanged(left, right)

    public fun systemAppearanceChanged(isDark: Boolean): Unit = appBridge.systemAppearanceChanged(isDark)
}
