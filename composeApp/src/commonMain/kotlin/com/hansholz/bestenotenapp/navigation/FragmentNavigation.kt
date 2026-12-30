package com.hansholz.bestenotenapp.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.hansholz.bestenotenapp.components.TrackpadBackTransition
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.screens.grades.Grades
import com.hansholz.bestenotenapp.screens.home.Home
import com.hansholz.bestenotenapp.screens.settings.Settings
import com.hansholz.bestenotenapp.screens.subjectsAndTeachers.SubjectsAndTeachers
import com.hansholz.bestenotenapp.screens.timetable.Timetable
import com.hansholz.bestenotenapp.screens.website.Website

@Composable
fun FragmentNavigation(
    viewModel: ViewModel,
    navController: NavHostController,
    onNavigateToLogin: () -> Unit,
) {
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
                                }
                                ?.destination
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
