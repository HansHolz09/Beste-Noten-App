package com.hansholz.bestenotenapp.ios

import com.hansholz.bestenotenapp.navigation.AppShortcuts

public fun openAppShortcut(route: String): Unit = AppShortcuts.open(route)

public fun openAppNotification(route: String): Unit = AppShortcuts.open(route, fromNotification = true)
