package com.hansholz.bestenotenapp.screens.subjectsAndTeachers

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes.Companion.ClamShell
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.home_menu
import bestenotenapp.composeapp.generated.resources.nav_subjects_and_teachers
import bestenotenapp.composeapp.generated.resources.subjects_no_subjects
import bestenotenapp.composeapp.generated.resources.subjects_no_teacher
import bestenotenapp.composeapp.generated.resources.subjects_no_teachers
import bestenotenapp.composeapp.generated.resources.subjects_tab_subjects
import bestenotenapp.composeapp.generated.resources.subjects_tab_teachers
import bestenotenapp.composeapp.generated.resources.subjects_unknown_subject
import bestenotenapp.composeapp.generated.resources.unknown_subject
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Menu
import com.hansholz.bestenotenapp.api.models.Subject
import com.hansholz.bestenotenapp.api.models.Teacher
import com.hansholz.bestenotenapp.components.AdaptivePrimaryTabRow
import com.hansholz.bestenotenapp.components.EmptyStateMessage
import com.hansholz.bestenotenapp.components.TopAppBarScaffold
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimated
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.currentHazeSourceKey
import com.hansholz.bestenotenapp.components.enhanced.enhancedSharedBounds
import com.hansholz.bestenotenapp.components.enhanced.enhancedSharedElement
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedPagerState
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.hazeSourceTopFade
import com.hansholz.bestenotenapp.components.rememberLazyListScrollSpeedState
import com.hansholz.bestenotenapp.components.stagedHeight
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNativePrimaryTabRow
import com.hansholz.bestenotenapp.main.LocalScrollZoomAnimationEnabled
import com.hansholz.bestenotenapp.main.LocalShowAllSubjects
import com.hansholz.bestenotenapp.main.LocalShowTeachersWithFirstname
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.theme.FontFamilies
import com.nomanr.animate.compose.presets.zoomingextrances.ZoomIn
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SubjectsAndTeachers(
    viewModel: ViewModel,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
) {
    with(sharedTransitionScope) {
        val subjectsAndTeachersViewModel = viewModel { SubjectsAndTeachersViewModel(viewModel) }

        val scope = rememberCoroutineScope()
        val vibrator = rememberEnhancedVibrator()
        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current
        val isCompactWindow =
            !currentWindowAdaptiveInfoV2()
                .windowSizeClass
                .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

        val showAllSubjects by LocalShowAllSubjects.current
        val scrollZoomAnimationEnabled by LocalScrollZoomAnimationEnabled.current
        val showTeachersWithFirstname by LocalShowTeachersWithFirstname.current
        val nativeComponentsEnabled by LocalNativeComponentsEnabled.current
        val nativePrimaryTabRow = LocalNativePrimaryTabRow.current
        val usesNativePrimaryTabs = nativeComponentsEnabled && nativePrimaryTabRow != null

        TopAppBarScaffold(
            modifier =
                Modifier.enhancedSharedBounds(
                    sharedTransitionScope = sharedTransitionScope,
                    sharedContentState = rememberSharedContentState(key = "subjects-and-teachers-card"),
                    animatedVisibilityScope = animatedVisibilityScope,
                ),
            title = stringResource(Res.string.nav_subjects_and_teachers),
            nativePrimaryTabs = usesNativePrimaryTabs,
            titleModifier =
                Modifier
                    .enhancedSharedElement(
                        sharedTransitionScope = sharedTransitionScope,
                        sharedContentState = rememberSharedContentState(key = "subjects-and-teachers-title"),
                        animatedVisibilityScope = animatedVisibilityScope,
                    ).skipToLookaheadSize(),
            navigationIcon = {
                EnhancedIconButton(
                    onClick = {
                        scope.launch {
                            viewModel.closeOrOpenDrawer(isCompactWindow)
                        }
                    },
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Menu,
                        contentDescription = stringResource(Res.string.home_menu),
                    )
                }
            },
            sideMenuExpanded = viewModel.mediumExpandedDrawerState.value.isOpen,
            hazeState = viewModel.hazeBackgroundState,
        ) { innerPadding, topAppBarBackground ->
            val effectiveTopPadding =
                if (usesNativePrimaryTabs) innerPadding.calculateTopPadding() else subjectsAndTeachersViewModel.topPadding
            val contentPadding = PaddingValues(top = effectiveTopPadding, bottom = innerPadding.calculateBottomPadding())
            val verticalPadding = PaddingValues(start = innerPadding.calculateStartPadding(layoutDirection), end = innerPadding.calculateEndPadding(layoutDirection))
            val overlayPadding =
                PaddingValues(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = effectiveTopPadding,
                    end = innerPadding.calculateEndPadding(layoutDirection),
                    bottom = innerPadding.calculateBottomPadding(),
                )

            val pagerState = rememberEnhancedPagerState(2)
            HorizontalPager(pagerState, Modifier.hazeSource(viewModel.hazeBackgroundState, key = currentHazeSourceKey()).hazeSourceTopFade()) { page ->
                EnhancedAnimatedContent(subjectsAndTeachersViewModel.isLoading) { targetState ->
                    Box(Modifier.fillMaxSize()) {
                        if (targetState) {
                            ContainedLoadingIndicator(Modifier.padding(overlayPadding).align(Alignment.Center))
                        } else {
                            when (page) {
                                0 -> {
                                    val items =
                                        remember(viewModel.subjects, viewModel.subjectsAndTeachers, viewModel.isDemoAccount, showAllSubjects) {
                                            val subjectsAndTeachers = mutableStateListOf<Pair<Subject?, List<Teacher>?>>()
                                            subjectsAndTeachers.addAll(viewModel.subjectsAndTeachers)
                                            if (showAllSubjects && !viewModel.isDemoAccount.value) {
                                                subjectsAndTeachers.addAll(
                                                    viewModel.subjects
                                                        .filter { subject -> !subjectsAndTeachers.map { it.first }.contains(subject) }
                                                        .map { it to null },
                                                )
                                            }
                                            subjectsAndTeachers.sortedBy { it.first?.name }
                                        }
                                    if (items.isEmpty()) {
                                        EmptyStateMessage(
                                            title = stringResource(Res.string.subjects_no_subjects),
                                            modifier = Modifier.padding(overlayPadding).consumeWindowInsets(overlayPadding).imePadding(),
                                        )
                                    } else {
                                        val lazyListState = rememberLazyListState()
                                        val speedState = rememberLazyListScrollSpeedState(lazyListState)
                                        LazyColumn(
                                            state = lazyListState,
                                            modifier = Modifier.stagedHeight(),
                                            contentPadding = contentPadding,
                                        ) {
                                            items(items) { [subject, teachers] ->
                                                EnhancedAnimated(
                                                    modifier = Modifier.padding(verticalPadding),
                                                    preset = ZoomIn(),
                                                    enabled = scrollZoomAnimationEnabled,
                                                    durationMillis = 200,
                                                ) { isAnimated ->
                                                    LaunchedEffect(Unit) {
                                                        if (lazyListState.isScrollInProgress && isAnimated && abs(speedState.pxPerSecond) > 4000) {
                                                            vibrator.enhancedVibrateN(EnhancedVibrations.LOW_TICK)
                                                        }
                                                    }
                                                    ListItem(
                                                        leadingContent = {
                                                            Box(Modifier.clip(ClamShell.toShape()).background(colorScheme.primaryContainer)) {
                                                                Text(
                                                                    text = subject?.localId ?: "?",
                                                                    color = colorScheme.onPrimaryContainer,
                                                                    textAlign = TextAlign.Center,
                                                                    fontFamily = FontFamilies.Sniglet,
                                                                    modifier = Modifier.width(50.dp).padding(vertical = 5.dp),
                                                                )
                                                            }
                                                        },
                                                        colors = ListItemDefaults.colors(Color.Transparent),
                                                    ) {
                                                        Text(
                                                            text =
                                                                "${subject?.name ?: stringResource(Res.string.unknown_subject)} " +
                                                                    "(${teachers?.ifEmpty { null }?.joinToString {
                                                                        listOfNotNull(if (showTeachersWithFirstname) it.forename else it.forename?.take(1)?.plus("."), it.name)
                                                                            .joinToString(" ")
                                                                    }
                                                                        ?: stringResource(Res.string.subjects_no_teacher)})",
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                1 -> {
                                    if (viewModel.teachersAndSubjects.isEmpty()) {
                                        EmptyStateMessage(
                                            title = stringResource(Res.string.subjects_no_teachers),
                                            modifier = Modifier.padding(overlayPadding).consumeWindowInsets(overlayPadding).imePadding(),
                                        )
                                    } else {
                                        val lazyListState = rememberLazyListState()
                                        val speedState = rememberLazyListScrollSpeedState(lazyListState)
                                        LazyColumn(
                                            state = lazyListState,
                                            modifier = Modifier.stagedHeight(),
                                            contentPadding = contentPadding,
                                        ) {
                                            items(viewModel.teachersAndSubjects) { [teacher, subjects] ->
                                                EnhancedAnimated(
                                                    modifier = Modifier.padding(verticalPadding),
                                                    preset = ZoomIn(),
                                                    enabled = scrollZoomAnimationEnabled,
                                                    durationMillis = 200,
                                                ) { isAnimated ->
                                                    LaunchedEffect(Unit) {
                                                        if (lazyListState.isScrollInProgress && isAnimated && abs(speedState.pxPerSecond) > 4000) {
                                                            vibrator.enhancedVibrateN(EnhancedVibrations.LOW_TICK)
                                                        }
                                                    }
                                                    ListItem(
                                                        leadingContent = {
                                                            Box(Modifier.clip(ClamShell.toShape()).background(colorScheme.primaryContainer)) {
                                                                Text(
                                                                    text = teacher?.localId ?: "",
                                                                    color = colorScheme.onPrimaryContainer,
                                                                    textAlign = TextAlign.Center,
                                                                    fontFamily = FontFamilies.Sniglet,
                                                                    modifier = Modifier.width(50.dp).padding(vertical = 5.dp),
                                                                )
                                                            }
                                                        },
                                                        colors = ListItemDefaults.colors(Color.Transparent),
                                                    ) {
                                                        val unknownSubject = stringResource(Res.string.subjects_unknown_subject)
                                                        Text(
                                                            listOfNotNull(
                                                                if (showTeachersWithFirstname) teacher?.forename else teacher?.forename?.take(1)?.plus("."),
                                                                teacher?.name,
                                                            ).joinToString(" ") +
                                                                " (" + subjects.joinToString { it?.name ?: unknownSubject } + ")",
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            topAppBarBackground(effectiveTopPadding)
            AdaptivePrimaryTabRow(
                animatedVisibilityScope = animatedVisibilityScope,
                labels = listOf(stringResource(Res.string.subjects_tab_subjects), stringResource(Res.string.subjects_tab_teachers)),
                selectedTabIndex = pagerState.currentPage,
                onTabSelected = { page -> scope.launch { pagerState.animateScrollToPage(page) } },
                modifier =
                    if (usesNativePrimaryTabs) {
                        Modifier.onGloballyPositioned {
                            subjectsAndTeachersViewModel.topPadding = innerPadding.calculateTopPadding()
                        }
                    } else {
                        Modifier
                            .padding(verticalPadding)
                            .padding(top = innerPadding.calculateTopPadding())
                            .onGloballyPositioned {
                                subjectsAndTeachersViewModel.topPadding = with(density) { it.size.height.toDp() } + innerPadding.calculateTopPadding()
                            }
                    },
                containerColor = Color.Transparent,
                divider = { HorizontalDivider(thickness = 2.dp) },
            ) {
                Tab(
                    selected = pagerState.currentPage == 0,
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(0)
                        }
                    },
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)),
                    text = {
                        Text(
                            text = stringResource(Res.string.subjects_tab_subjects),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
                Tab(
                    selected = pagerState.currentPage == 1,
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(1)
                        }
                    },
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)),
                    text = {
                        Text(
                            text = stringResource(Res.string.subjects_tab_teachers),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }
    }
}
