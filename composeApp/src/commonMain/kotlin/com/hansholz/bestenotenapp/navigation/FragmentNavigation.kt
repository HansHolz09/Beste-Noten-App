package com.hansholz.bestenotenapp.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.hansholz.bestenotenapp.components.TrackpadBackTransition
import com.hansholz.bestenotenapp.components.enhanced.hasActiveEnhancedDialogs
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.screens.grades.Grades
import com.hansholz.bestenotenapp.screens.home.Home
import com.hansholz.bestenotenapp.screens.settings.Settings
import com.hansholz.bestenotenapp.screens.subjectsAndTeachers.SubjectsAndTeachers
import com.hansholz.bestenotenapp.screens.timetable.Timetable
import com.hansholz.bestenotenapp.screens.website.Website
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun FragmentNavigation(
    viewModel: ViewModel,
    navController: NavHostController,
    onNavigateToLogin: suspend () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val contentAlpha = remember { Animatable(1f) }
    val homeStoreOwner by rememberUpdatedState(key(viewModel.studentId.value) { rememberViewModelStoreOwner() })
    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = Fragment.Home.route,
            enterTransition = {
                val isBackwards = initialState.destination.route != navController.previousBackStackEntry?.destination?.route
                if (isBackwards) {
                    slideInHorizontally(TrackpadBackTransition.spec()) { -it / 4 } + fadeIn()
                } else {
                    slideInHorizontally(TrackpadBackTransition.spec()) { it }
                }
            },
            exitTransition = {
                val isBackwards = initialState.destination.route != navController.previousBackStackEntry?.destination?.route
                if (isBackwards) {
                    slideOutHorizontally(TrackpadBackTransition.spec()) { it }
                } else {
                    slideOutHorizontally(TrackpadBackTransition.spec()) { -it / 4 } + fadeOut()
                }
            },
        ) {
            composable(route = Fragment.Home.route) {
                Home(
                    viewModel = viewModel,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                    closingCard =
                        when (
                            navController.visibleEntries.value
                                .lastOrNull {
                                    it.destination.route != Fragment.Home.route &&
                                        it.destination.route != Fragment.Settings.route
                                }?.destination
                                ?.route
                        ) {
                            Fragment.Grades.route -> viewModel.gradesSharedKey.value
                            Fragment.Timetable.route -> "timetable-card"
                            Fragment.SubjectsAndTeachers.route -> "subjects-and-teachers-card"
                            Fragment.Website.route -> "website-card"
                            else -> null
                        },
                    onNavigateToScreen = {
                        navController.navigate(it.route) { launchSingleTop = true }
                    },
                    viewModelStoreOwner = homeStoreOwner,
                    contentAlpha = { contentAlpha.value },
                    onSwitchStudent = {
                        scope.launch {
                            contentAlpha.animateTo(0f, tween(150))
                            snapshotFlow { hasActiveEnhancedDialogs }.first { !it }
                            navController.popBackStack(Fragment.Home.route, inclusive = false)
                            viewModel.viewModelScope.launch { viewModel.switchStudent(it) }
                            contentAlpha.snapTo(0.01f)
                            repeat(4) { withFrameNanos {} }
                            contentAlpha.animateTo(1f, tween(250))
                        }
                    },
                )
            }

            composable(route = Fragment.Grades.route) {
                Grades(
                    viewModel = viewModel,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                    onNavigateToAbiturSettings = {
                        viewModel.scrollToAbiturSettings.value = true
                        navController.navigate(Fragment.Settings.route) { launchSingleTop = true }
                    },
                )
            }

            composable(route = Fragment.Timetable.route) {
                Timetable(
                    viewModel = viewModel,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                )
            }

            composable(route = Fragment.SubjectsAndTeachers.route) {
                SubjectsAndTeachers(
                    viewModel = viewModel,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                )
            }

            composable(route = Fragment.Website.route) {
                Website(
                    viewModel = viewModel,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                    onClose = { navController.popBackStack(Fragment.Website.route, inclusive = true) },
                )
            }

            composable(route = Fragment.Settings.route) {
                Settings(
                    viewModel = viewModel,
                    onNavigateToLogin = onNavigateToLogin,
                )
            }
        }
    }
}
