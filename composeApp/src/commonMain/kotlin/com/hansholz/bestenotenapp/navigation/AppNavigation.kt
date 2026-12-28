package com.hansholz.bestenotenapp.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.savedstate.SavedState
import com.hansholz.bestenotenapp.components.enhanced.hasActiveEnhancedDialogs
import com.hansholz.bestenotenapp.main.LocalBiometricAuthenticationAvailable
import com.hansholz.bestenotenapp.main.LocalRequireBiometricAuthentification
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.reviews.LocalStoreReviewManager
import com.hansholz.bestenotenapp.screens.biometry.Biometry
import com.hansholz.bestenotenapp.screens.grades.Grades
import com.hansholz.bestenotenapp.screens.login.Login
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(
    viewModel: ViewModel,
    onNavHostReady: suspend (NavController) -> Unit = {},
    onRootDestinationChanged: (String) -> Unit = {},
    onFragmentDestinationChanged: (String) -> Unit = {},
    onCanNavigateBackChanged: (Boolean) -> Unit = {},
) = kSafeProviderCompose(viewModel.kSafe) {
    val scope = rememberCoroutineScope()
    val requireBiometricAuthentification by LocalRequireBiometricAuthentification.current
    val biometricAuthenticationAvailable = LocalBiometricAuthenticationAvailable.current
    val token by secureMutableStateOf("", "authToken")
    val studentId by storedMutableStateOf("", "studentId")
    val startDestination =
        rememberSaveable {
            when {
                token.isEmpty() || studentId.isEmpty() -> Screen.Login.route
                requireBiometricAuthentification && biometricAuthenticationAvailable -> Screen.Biometry.route
                else -> Screen.Main.route
            }
        }
    val navController = rememberNavController()
    val currentDestination by navController.currentBackStackEntryAsState()
    val reviewManager = LocalStoreReviewManager.current
    LaunchedEffect(currentDestination?.destination?.route) {
        reviewManager?.cancelPending()
        currentDestination?.destination?.route?.let { route ->
            onRootDestinationChanged(route)
            if (route != Screen.Main.route) {
                onNavHostReady(navController)
                onCanNavigateBackChanged(navController.previousBackStackEntry != null)
                if (route == Screen.Grades.route) onFragmentDestinationChanged(Fragment.Grades.route)
            }
        }
    }
    SharedTransitionLayout(if (hasActiveEnhancedDialogs) Modifier.clearAndSetSemantics {} else Modifier) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            composable(route = Screen.Biometry.route) {
                Biometry(
                    viewModel = viewModel,
                    onNavigateToScreen = {
                        navController.navigate(it.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                )
            }

            composable(route = Screen.Login.route) {
                Login(
                    viewModel = viewModel,
                    onNavigateHome = {
                        navController.navigate(Screen.Main.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                    onNavigateToGrades = {
                        scope.launch {
                            navController.navigate(Screen.Grades.route)
                            navController.addOnDestinationChangedListener(
                                object : NavController.OnDestinationChangedListener {
                                    override fun onDestinationChanged(
                                        controller: NavController,
                                        destination: NavDestination,
                                        arguments: SavedState?,
                                    ) {
                                        if (destination.route == Screen.Login.route) {
                                            controller.removeOnDestinationChangedListener(this)
                                            viewModel.clearOpenedGrades()
                                        }
                                    }
                                },
                            )
                        }
                    },
                )
            }

            composable(route = Screen.Main.route) {
                val activeStudent = viewModel.studentId.value
                if (activeStudent != null) {
                    key(activeStudent) {
                        AppNavigationDrawer(
                            viewModel = viewModel,
                            onNavHostReady = onNavHostReady,
                            onDestinationChanged = onFragmentDestinationChanged,
                            onCanNavigateBackChanged = onCanNavigateBackChanged,
                            onNavigateToLogin = {
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                }
                            },
                        )
                    }
                }
            }

            composable(route = Screen.Grades.route) {
                Grades(
                    viewModel = viewModel,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                    isOpened = true,
                    navigateBack = {
                        navController.popBackStack(Screen.Grades.route, inclusive = true)
                    },
                )
            }
        }
    }
}
