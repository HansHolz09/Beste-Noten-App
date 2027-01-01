package com.hansholz.bestenotenapp.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass
import com.hansholz.bestenotenapp.components.ConfettiPresets
import com.hansholz.bestenotenapp.components.NavigationDrawer
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNavigationDrawerTopPadding
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.reviews.LocalStoreReviewManager
import com.hansholz.bestenotenapp.screens.website.BesteSchuleWebsite
import com.hansholz.bestenotenapp.screens.website.isBesteSchuleWebViewSupported
import io.github.vinceglb.confettikit.compose.ConfettiKit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun AppNavigationDrawer(
    viewModel: ViewModel,
    onNavHostReady: suspend (NavController) -> Unit = {},
    onNavigateToLogin: suspend () -> Unit,
    onDestinationChanged: (String) -> Unit = {},
    onCanNavigateBackChanged: (Boolean) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val vibrator = rememberEnhancedVibrator()
    val isCompactWindow =
        !currentWindowAdaptiveInfoV2()
            .windowSizeClass
            .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

    var showConfetti by remember { mutableStateOf(false) }

    val navController = rememberNavController()
    val currentRoute by navController.currentBackStackEntryAsState()
    val reviewManager = LocalStoreReviewManager.current
    var previousReviewRoute by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(currentRoute?.destination?.route) {
        reviewManager?.cancelPending()
        val route = currentRoute?.destination?.route
        if (previousReviewRoute != null && route == Fragment.Home.route) {
            reviewManager?.completedAction()
        }
        previousReviewRoute = route
        currentRoute?.destination?.route?.let(onDestinationChanged)
        onCanNavigateBackChanged(navController.previousBackStackEntry != null)
    }
    val nativeComponentsEnabled = LocalNativeComponentsEnabled.current.value
    val showWebsite = isBesteSchuleWebViewSupported && !viewModel.isDemoAccount.value
    LaunchedEffect(showWebsite) { BesteSchuleWebsite.isAvailable = showWebsite }
    val navigationDrawerTopPadding = LocalNavigationDrawerTopPadding.current ?: 15.dp
    val storeOwner = rememberViewModelStoreOwner()
    val screenContent: @Composable () -> Unit = {
        CompositionLocalProvider(LocalViewModelStoreOwner provides storeOwner) {
            FragmentNavigation(
                viewModel = viewModel,
                navController = navController,
                onNavigateToLogin = onNavigateToLogin,
            )
        }
    }
    if (!nativeComponentsEnabled) {
        NavigationDrawer(
            compactDrawerState = viewModel.compactDrawerState.value,
            mediumExpandedDrawerState = viewModel.mediumExpandedDrawerState.value,
            hazeState = viewModel.hazeBackgroundState,
            gesturesEnabled = currentRoute?.destination?.route != Fragment.Website.route,
            drawerContent = {
                AppDrawerContent(
                    selectedRoute = currentRoute?.destination?.route,
                    topPadding = navigationDrawerTopPadding,
                    animateLogo = viewModel.compactDrawerState.value.isOpen,
                    showWebsite = showWebsite,
                    onDestinationSelected = { screen ->
                        if (screen == Fragment.Grades) viewModel.gradesSharedKey.value = "grades-card"
                        scope.launch {
                            navController.navigate(screen.route) {
                                launchSingleTop = true
                                if (runCatching { navController.getBackStackEntry(screen.route) }.isSuccess) popUpTo(screen.route)
                            }
                            if (isCompactWindow) viewModel.closeOrOpenDrawer(isCompactWindow)
                        }
                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                    },
                    onLogoClick = {
                        if (!showConfetti) {
                            showConfetti = true
                            vibrator.enhancedVibrateN(EnhancedVibrations.LOGO_RAIN)
                        }
                    },
                )
            },
            content = screenContent,
        )
    } else {
        screenContent()
    }
    LaunchedEffect(navController) {
        onNavHostReady(navController)
    }
    val shortcutRoute by AppShortcuts.pendingRoute
    LaunchedEffect(shortcutRoute) {
        val route = shortcutRoute ?: return@LaunchedEffect
        navController.currentBackStackEntryFlow.first()
        withFrameNanos {}
        AppShortcuts.pendingRoute.value = null
        if (route == navController.currentDestination?.route || (route == Fragment.Website.route && !showWebsite)) return@LaunchedEffect
        if (route == Fragment.Grades.route) viewModel.gradesSharedKey.value = "grades-card"
        navController.navigate(route) {
            launchSingleTop = true
            popUpTo(Fragment.Home.route)
        }
    }

    if (showConfetti) {
        ConfettiKit(
            modifier = Modifier.fillMaxSize(),
            parties = ConfettiPresets.logos(),
            onParticleSystemEnded = { _, activeSystems ->
                if (activeSystems == 0) showConfetti = false
            },
        )
    }
}
