package com.hansholz.bestenotenapp.screens.grades

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.PredictiveBackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_back
import bestenotenapp.composeapp.generated.resources.action_close
import bestenotenapp.composeapp.generated.resources.grades_charts
import bestenotenapp.composeapp.generated.resources.grades_close_search
import bestenotenapp.composeapp.generated.resources.grades_edit_weightings
import bestenotenapp.composeapp.generated.resources.grades_empty
import bestenotenapp.composeapp.generated.resources.grades_given_on
import bestenotenapp.composeapp.generated.resources.grades_history
import bestenotenapp.composeapp.generated.resources.grades_lower_secondary
import bestenotenapp.composeapp.generated.resources.grades_mark_as_read
import bestenotenapp.composeapp.generated.resources.grades_no_search_results
import bestenotenapp.composeapp.generated.resources.grades_no_subject
import bestenotenapp.composeapp.generated.resources.grades_open_menu
import bestenotenapp.composeapp.generated.resources.grades_period
import bestenotenapp.composeapp.generated.resources.grades_refresh
import bestenotenapp.composeapp.generated.resources.grades_search
import bestenotenapp.composeapp.generated.resources.grades_select_years
import bestenotenapp.composeapp.generated.resources.grades_semester_name
import bestenotenapp.composeapp.generated.resources.grades_semesters
import bestenotenapp.composeapp.generated.resources.grades_setting_assessments_without_grades
import bestenotenapp.composeapp.generated.resources.grades_setting_averages
import bestenotenapp.composeapp.generated.resources.grades_setting_history
import bestenotenapp.composeapp.generated.resources.grades_setting_read_marking
import bestenotenapp.composeapp.generated.resources.grades_setting_teacher_first_names
import bestenotenapp.composeapp.generated.resources.grades_setting_use_weightings
import bestenotenapp.composeapp.generated.resources.grades_tab_abitur
import bestenotenapp.composeapp.generated.resources.grades_tab_by_date
import bestenotenapp.composeapp.generated.resources.grades_tab_by_subject
import bestenotenapp.composeapp.generated.resources.grades_type_and_date
import bestenotenapp.composeapp.generated.resources.grades_unread_badge
import bestenotenapp.composeapp.generated.resources.grades_upper_secondary
import bestenotenapp.composeapp.generated.resources.grades_years
import bestenotenapp.composeapp.generated.resources.nav_grades
import bestenotenapp.composeapp.generated.resources.nav_settings
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Arrow_back
import com.composables.icons.materialsymbols.rounded.Arrow_back_ios_new
import com.composables.icons.materialsymbols.rounded.Balance
import com.composables.icons.materialsymbols.rounded.Bar_chart
import com.composables.icons.materialsymbols.rounded.Calendar_month
import com.composables.icons.materialsymbols.rounded.Check
import com.composables.icons.materialsymbols.rounded.Close
import com.composables.icons.materialsymbols.rounded.Disabled_visible
import com.composables.icons.materialsymbols.rounded.Done_all
import com.composables.icons.materialsymbols.rounded.History
import com.composables.icons.materialsymbols.rounded.Menu
import com.composables.icons.materialsymbols.rounded.Playlist_remove
import com.composables.icons.materialsymbols.rounded.Refresh
import com.composables.icons.materialsymbols.rounded.Search
import com.composables.icons.materialsymbols.rounded.Search_off
import com.composables.icons.materialsymbols.rounded.Settings
import com.composables.icons.materialsymbols.rounded.Title
import com.hansholz.bestenotenapp.api.models.GradeCollection
import com.hansholz.bestenotenapp.components.AdaptivePrimaryTabRow
import com.hansholz.bestenotenapp.components.EmptyStateMessage
import com.hansholz.bestenotenapp.components.GradeValueBox
import com.hansholz.bestenotenapp.components.PreferencePosition
import com.hansholz.bestenotenapp.components.TopAppBarScaffold
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimated
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedBasicTextField
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedCheckbox
import com.hansholz.bestenotenapp.components.enhanced.EnhancedContentBlur
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.currentHazeSourceKey
import com.hansholz.bestenotenapp.components.enhanced.enhancedHazeContentColor
import com.hansholz.bestenotenapp.components.enhanced.enhancedHazeEffect
import com.hansholz.bestenotenapp.components.enhanced.enhancedSharedBounds
import com.hansholz.bestenotenapp.components.enhanced.enhancedSharedElement
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrate
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedPagerState
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.hazeSourceTopFade
import com.hansholz.bestenotenapp.components.icons.MathAvg
import com.hansholz.bestenotenapp.components.rememberLazyListScrollSpeedState
import com.hansholz.bestenotenapp.components.settingsToggleItem
import com.hansholz.bestenotenapp.components.stagedHeight
import com.hansholz.bestenotenapp.main.LocalAbiturEnabled
import com.hansholz.bestenotenapp.main.LocalGradeAverageEnabled
import com.hansholz.bestenotenapp.main.LocalGradeAverageUseWeighting
import com.hansholz.bestenotenapp.main.LocalNativeBottomBarPadding
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNativePrimaryTabRow
import com.hansholz.bestenotenapp.main.LocalScrollZoomAnimationEnabled
import com.hansholz.bestenotenapp.main.LocalShowCollectionsWithoutGrades
import com.hansholz.bestenotenapp.main.LocalShowGradeHistory
import com.hansholz.bestenotenapp.main.LocalShowReadMarking
import com.hansholz.bestenotenapp.main.LocalShowTeachersWithFirstname
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.main.getPlatform
import com.hansholz.bestenotenapp.main.isApplePlatform
import com.hansholz.bestenotenapp.navigation.AppShortcuts
import com.hansholz.bestenotenapp.reviews.ReviewAfterDismiss
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiturPage
import com.hansholz.bestenotenapp.screens.grades.abitur.hasSecondaryTwo
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import com.hansholz.bestenotenapp.theme.FontFamilies
import com.hansholz.bestenotenapp.theme.LocalAnimationsEnabled
import com.hansholz.bestenotenapp.utils.HistoryObject
import com.hansholz.bestenotenapp.utils.LocalFormats
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.filterHistory
import com.hansholz.bestenotenapp.utils.formateDate
import com.hansholz.bestenotenapp.utils.isScrollingUp
import com.hansholz.bestenotenapp.utils.resolve
import com.hansholz.bestenotenapp.utils.secondaryStage
import com.hansholz.bestenotenapp.utils.shortSubjectName
import com.hansholz.bestenotenapp.utils.translateHistoryBody
import com.nomanr.animate.compose.presets.zoomingextrances.ZoomIn
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalComposeUiApi::class)
@Composable
fun Grades(
    viewModel: ViewModel,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    isOpened: Boolean = false,
    navigateBack: () -> Unit = {},
    onNavigateToAbiturSettings: () -> Unit = {},
) = kSafeProviderCompose(viewModel.kSafe) {
    with(sharedTransitionScope) {
        val gradesViewModel = viewModel { GradesViewModel(viewModel) }
        val pendingGradesRefresh by AppShortcuts.pendingGradesRefresh
        LaunchedEffect(pendingGradesRefresh) {
            if (isOpened || !pendingGradesRefresh) return@LaunchedEffect
            AppShortcuts.pendingGradesRefresh.value = false
            if (viewModel.gradeCollections.isNotEmpty() && !gradesViewModel.isLoading) gradesViewModel.refreshGrades(viewModel)
        }

        val scope = rememberCoroutineScope()
        val vibrator = rememberEnhancedVibrator()
        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current
        val formats = LocalFormats.current
        val softwareKeyboardController = LocalSoftwareKeyboardController.current

        val isCompactWindow =
            !currentWindowAdaptiveInfoV2()
                .windowSizeClass
                .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

        val animationsEnabled by LocalAnimationsEnabled.current
        val scrollZoomAnimationEnabled by LocalScrollZoomAnimationEnabled.current
        val nativeComponentsEnabled by LocalNativeComponentsEnabled.current
        val hazeContentColor = enhancedHazeContentColor(colorScheme.onPrimaryContainer)
        val nativePrimaryTabRow = LocalNativePrimaryTabRow.current
        val usesNativePrimaryTabs = nativeComponentsEnabled && nativePrimaryTabRow != null
        var gradeAverageEnabled by LocalGradeAverageEnabled.current
        var gradeAverageUseWeighting by LocalGradeAverageUseWeighting.current
        var showGradeHistory by LocalShowGradeHistory.current
        var showReadMarking by LocalShowReadMarking.current
        var showCollectionsWithoutGrades by LocalShowCollectionsWithoutGrades.current
        var showTeachersWithFirstname by LocalShowTeachersWithFirstname.current
        val abiturEnabled by LocalAbiturEnabled.current
        val showAbitur =
            abiturEnabled && !isOpened && hasSecondaryTwo(viewModel)

        val gradeAverageCalculator = remember { GradeAverageCalculator() }
        val subjectWeightings = remember { mutableStateMapOf<String, GradeAverageCalculator.SubjectWeightingConfig>() }
        var weightingDialogState by remember { mutableStateOf<SubjectWeightingDialogState?>(null) }
        var weightingDialogVisible by remember { mutableStateOf(false) }

        ReviewAfterDismiss(
            visible = gradesViewModel.toolbarState == 3 || gradesViewModel.toolbarState == 4,
            ready =
                !isOpened && !gradesViewModel.isLoading && !weightingDialogVisible &&
                    (gradesViewModel.toolbarState == 0 || gradesViewModel.toolbarState == 3 || gradesViewModel.toolbarState == 4),
        )

        TopAppBarScaffold(
            modifier =
                Modifier.enhancedSharedBounds(
                    sharedTransitionScope = sharedTransitionScope,
                    sharedContentState = rememberSharedContentState(key = viewModel.gradesSharedKey.value),
                    animatedVisibilityScope = animatedVisibilityScope,
                ),
            title = stringResource(Res.string.nav_grades),
            nativePrimaryTabs = usesNativePrimaryTabs,
            titleModifier =
                Modifier
                    .enhancedSharedElement(
                        sharedTransitionScope = sharedTransitionScope,
                        sharedContentState = rememberSharedContentState(key = if (viewModel.gradesSharedKey.value == "grades-card") "grades-title" else "abitur-title"),
                        animatedVisibilityScope = animatedVisibilityScope,
                    ).skipToLookaheadSize(),
            navigationIcon = {
                if (isOpened) {
                    EnhancedIconButton(
                        onClick = navigateBack,
                    ) {
                        Icon(
                            imageVector =
                                if (isApplePlatform()) {
                                    MaterialSymbols.Rounded.Arrow_back_ios_new
                                } else {
                                    MaterialSymbols.Rounded.Arrow_back
                                },
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                } else {
                    EnhancedIconButton(
                        onClick = {
                            scope.launch {
                                viewModel.closeOrOpenDrawer(isCompactWindow)
                            }
                        },
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Menu,
                            contentDescription = stringResource(Res.string.grades_open_menu),
                        )
                    }
                }
            },
            sideMenuExpanded = !isOpened && viewModel.mediumExpandedDrawerState.value.isOpen,
            hazeState = viewModel.hazeBackgroundState,
        ) { innerPadding, topAppBarBackground ->
            Box(Modifier.fillMaxSize()) {
                val isScreenExiting by remember {
                    derivedStateOf { animatedVisibilityScope.transition.targetState == EnterExitState.PostExit }
                }
                val nativeBottomBarPadding = LocalNativeBottomBarPadding.current
                var bottomPadding by remember { mutableStateOf(innerPadding.calculateBottomPadding()) }
                var bottomBarPadding by remember { mutableStateOf(nativeBottomBarPadding) }
                if (!isScreenExiting) {
                    bottomPadding = innerPadding.calculateBottomPadding()
                    bottomBarPadding = nativeBottomBarPadding
                }
                val toolbarOffset = bottomBarPadding ?: (bottomPadding + 12.dp)

                val effectiveTopPadding =
                    if (usesNativePrimaryTabs) innerPadding.calculateTopPadding() else gradesViewModel.topPadding
                val toolbarContentPadding = PaddingValues(top = effectiveTopPadding, bottom = (toolbarOffset - 12.dp).coerceAtLeast(0.dp))
                val contentPadding = PaddingValues(top = effectiveTopPadding, bottom = toolbarContentPadding.calculateBottomPadding() + gradesViewModel.toolbarPadding)
                val verticalPadding = PaddingValues(start = innerPadding.calculateStartPadding(layoutDirection), end = innerPadding.calculateEndPadding(layoutDirection))
                val overlayPadding =
                    PaddingValues(
                        start = innerPadding.calculateStartPadding(layoutDirection),
                        top = effectiveTopPadding,
                        end = innerPadding.calculateEndPadding(layoutDirection),
                        bottom = toolbarContentPadding.calculateBottomPadding() + gradesViewModel.toolbarPadding,
                    )

                val pagerState = rememberEnhancedPagerState(if (showAbitur) 3 else 2, if (showAbitur && viewModel.openAbiturTab.value) 2 else 0)
                LaunchedEffect(showAbitur, viewModel.openAbiturTab.value) {
                    if (showAbitur && viewModel.openAbiturTab.value) {
                        pagerState.scrollToPage(2)
                        viewModel.openAbiturTab.value = false
                    }
                }
                val contentBlurRadius = animateDpAsState(if (gradesViewModel.contentBlurred) 10.dp else 0.dp)
                val firstLazyListState = rememberLazyListState()
                val secondLazyListState = rememberLazyListState()
                val abiturScrollState = rememberScrollState()
                val currentLazyListState =
                    when (pagerState.currentPage) {
                        0 -> firstLazyListState
                        1 -> secondLazyListState
                        else -> rememberLazyListState()
                    }
                val filteredGradeItems by remember {
                    derivedStateOf {
                        val halfYearsByYear = halfYearsByYear(viewModel)
                        val query = gradesViewModel.searchQuery.text.trim()
                        viewModel
                            .gradeCollections
                            .asSequence()
                            .distinctBy { it.id }
                            .filter { gradesViewModel.isSelected(viewModel, it, halfYearsByYear) }
                            .filter { showCollectionsWithoutGrades || !it.grades.isNullOrEmpty() }
                            .filter {
                                query.isEmpty() ||
                                    it.name.orEmpty().contains(query, ignoreCase = true) ||
                                    it.subject
                                        ?.name
                                        .orEmpty()
                                        .contains(query, ignoreCase = true) ||
                                    it.subject
                                        ?.let(::shortSubjectName)
                                        .orEmpty()
                                        .contains(query, ignoreCase = true)
                            }.toList()
                    }
                }
                val dateSortedGradeItems by remember {
                    derivedStateOf {
                        filteredGradeItems.sortedWith(compareByDescending<GradeCollection> { it.givenAt }.thenBy { it.name })
                    }
                }
                val subjectGroupedGradeItems by remember {
                    derivedStateOf {
                        filteredGradeItems
                            .sortedWith(compareBy({ it.subject?.name }, { it.givenAt }, { it.name }))
                            .groupBy { it.subject?.name }
                            .toList()
                    }
                }
                LaunchedEffect(Unit) {
                    snapshotFlow { Triple(gradesViewModel.selectedYears.toList(), gradesViewModel.selectedHalfYears.toList(), gradesViewModel.searchQuery.text.toString()) }
                        .drop(1)
                        .collect {
                            firstLazyListState.requestScrollToItem(0)
                            secondLazyListState.requestScrollToItem(0)
                        }
                }
                var preloadedPages by remember { mutableIntStateOf(0) }
                LaunchedEffect(Unit) {
                    snapshotFlow { animatedVisibilityScope.transition.isRunning }.first { !it }
                    repeat(2) {
                        delay(150.milliseconds)
                        snapshotFlow { pagerState.isScrollInProgress }.first { !it }
                        preloadedPages++
                    }
                }
                EnhancedContentBlur(
                    blurRadius = contentBlurRadius,
                    modifier = Modifier.hazeSource(viewModel.hazeBackgroundState, key = currentHazeSourceKey()).hazeSourceTopFade(),
                ) {
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = preloadedPages,
                        userScrollEnabled = gradesViewModel.userScrollEnabled,
                    ) { currentPage ->
                        if (currentPage == 2) {
                            AbiturPage(
                                viewModel = viewModel,
                                subjectWeightings = subjectWeightings,
                                scrollState = abiturScrollState,
                                contentPadding =
                                    PaddingValues(
                                        start = innerPadding.calculateStartPadding(layoutDirection),
                                        top = effectiveTopPadding + 6.dp,
                                        end = innerPadding.calculateEndPadding(layoutDirection),
                                        bottom = bottomPadding,
                                    ),
                                userScrollEnabled = gradesViewModel.userScrollEnabled,
                                active = pagerState.settledPage == 2 && !pagerState.isScrollInProgress,
                                visible = pagerState.isScrollInProgress || pagerState.currentPage == 2,
                                controlsVisible = { animatedVisibilityScope.transition.targetState == EnterExitState.Visible },
                                onOpenSettings = onNavigateToAbiturSettings,
                            )
                            return@HorizontalPager
                        }
                        EnhancedAnimatedContent(gradesViewModel.isLoading || filteredGradeItems.isEmpty()) { targetState ->
                            Box(Modifier.fillMaxSize()) {
                                if (targetState) {
                                    EnhancedAnimatedContent(gradesViewModel.isLoading) { isLoading ->
                                        if (isLoading) {
                                            Box(
                                                modifier = Modifier.padding(overlayPadding).fillMaxSize(),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                ContainedLoadingIndicator()
                                            }
                                        } else {
                                            EmptyStateMessage(
                                                title =
                                                    if (gradesViewModel.searchQuery.text.isEmpty()) {
                                                        stringResource(Res.string.grades_empty)
                                                    } else {
                                                        stringResource(Res.string.grades_no_search_results)
                                                    },
                                                icon =
                                                    if (gradesViewModel.searchQuery.text.isEmpty()) {
                                                        MaterialSymbols.Rounded.Playlist_remove
                                                    } else {
                                                        MaterialSymbols.Rounded.Search_off
                                                    },
                                                modifier =
                                                    Modifier
                                                        .padding(overlayPadding)
                                                        .consumeWindowInsets(if (getPlatform() == Platform.IOS) toolbarContentPadding else overlayPadding)
                                                        .imePadding(),
                                            )
                                        }
                                    }
                                } else {
                                    when (currentPage) {
                                        0 -> {
                                            val speedState = rememberLazyListScrollSpeedState(firstLazyListState)
                                            LazyColumn(
                                                state = firstLazyListState,
                                                modifier = Modifier.stagedHeight(),
                                                contentPadding = contentPadding,
                                                userScrollEnabled = gradesViewModel.userScrollEnabled,
                                            ) {
                                                items(dateSortedGradeItems, key = { it.id }) { collection ->
                                                    EnhancedAnimated(
                                                        modifier = (if (animationsEnabled) Modifier.animateItem() else Modifier).padding(verticalPadding),
                                                        preset = ZoomIn(),
                                                        enabled = scrollZoomAnimationEnabled,
                                                        durationMillis = 200,
                                                    ) { isAnimated ->
                                                        LaunchedEffect(Unit) {
                                                            if (firstLazyListState.isScrollInProgress && isAnimated && abs(speedState.pxPerSecond) > 4000) {
                                                                vibrator.enhancedVibrate(EnhancedVibrations.LOW_TICK)
                                                            }
                                                        }
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            val grade = collection.grades?.getOrNull(0)
                                                            val notRead = grade?.read == false && viewModel.user.value?.role == "guardian" && showReadMarking
                                                            ListItem(
                                                                modifier = Modifier.weight(1f),
                                                                supportingContent = {
                                                                    Column {
                                                                        Text(stringResource(Res.string.grades_type_and_date, collection.type, formateDate(collection.givenAt)))

                                                                        val collectionHistories = collection.histories ?: emptyList()
                                                                        val gradeHistories = grade?.histories ?: emptyList()

                                                                        val teachers =
                                                                            (collectionHistories + gradeHistories)
                                                                                .mapNotNull { it.conductor?.let { conductor -> conductor.id to conductor.name.orEmpty() } }
                                                                                .distinct()

                                                                        if ((collectionHistories.isNotEmpty() || gradeHistories.isNotEmpty()) && showGradeHistory) {
                                                                            Spacer(Modifier.height(10.dp))
                                                                            Text(stringResource(Res.string.grades_history), textDecoration = TextDecoration.Underline)
                                                                            collectionHistories.filterHistory().forEach {
                                                                                Row {
                                                                                    it.conductor?.let { conductor ->
                                                                                        Text(
                                                                                            listOfNotNull(
                                                                                                if (showTeachersWithFirstname) {
                                                                                                    conductor.forename
                                                                                                } else {
                                                                                                    conductor.forename
                                                                                                        ?.take(1)
                                                                                                        ?.plus(".")
                                                                                                },
                                                                                                conductor.name,
                                                                                            ).joinToString(" ") +
                                                                                                ": ",
                                                                                        )
                                                                                    }
                                                                                    Text(translateHistoryBody(HistoryObject.ASSESSMENT, it.body, teachers, formats).resolve())
                                                                                }
                                                                            }
                                                                            gradeHistories.filterHistory().forEach {
                                                                                Row {
                                                                                    it.conductor?.let { conductor ->
                                                                                        Text(
                                                                                            listOfNotNull(
                                                                                                if (showTeachersWithFirstname) {
                                                                                                    conductor.forename
                                                                                                } else {
                                                                                                    conductor.forename
                                                                                                        ?.take(1)
                                                                                                        ?.plus(".")
                                                                                                },
                                                                                                conductor.name,
                                                                                            ).joinToString(" ") +
                                                                                                ": ",
                                                                                        )
                                                                                    }
                                                                                    Text(translateHistoryBody(HistoryObject.GRADE, it.body, teachers, formats).resolve())
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                },
                                                                leadingContent = {
                                                                    BadgedBox(
                                                                        badge = {
                                                                            if (notRead) {
                                                                                Badge {
                                                                                    Text(stringResource(Res.string.grades_unread_badge))
                                                                                }
                                                                            }
                                                                        },
                                                                    ) {
                                                                        GradeValueBox(grade?.value, viewModel.levelFor(collection))
                                                                    }
                                                                },
                                                                colors = ListItemDefaults.colors(Color.Transparent),
                                                            ) {
                                                                Text(listOfNotNull(collection.subject?.let(::shortSubjectName), collection.name).joinToString(": "))
                                                            }
                                                            EnhancedAnimatedVisibility(notRead) {
                                                                val isLoading = grade?.id in viewModel.gradesBeingMarkedAsRead
                                                                Box(
                                                                    modifier = Modifier.padding(10.dp),
                                                                    contentAlignment = Alignment.Center,
                                                                ) {
                                                                    EnhancedIconButton(
                                                                        enabled = !isLoading,
                                                                        onClick = {
                                                                            grade?.let {
                                                                                viewModel.viewModelScope.launch {
                                                                                    viewModel.markGradeAsRead(it)
                                                                                }
                                                                            }
                                                                        },
                                                                    ) {
                                                                        Icon(
                                                                            imageVector = MaterialSymbols.Rounded.Check,
                                                                            contentDescription = stringResource(Res.string.grades_mark_as_read),
                                                                        )
                                                                    }
                                                                    this@Row.EnhancedAnimatedVisibility(isLoading) {
                                                                        CircularWavyProgressIndicator(Modifier.size(32.dp))
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        1 -> {
                                            val speedState = rememberLazyListScrollSpeedState(secondLazyListState)
                                            val stickyHeaderStartInset =
                                                with(density) {
                                                    (verticalPadding.calculateStartPadding(layoutDirection) + 10.dp).toPx()
                                                }
                                            val stickyHeaderEndInset =
                                                with(density) {
                                                    (verticalPadding.calculateEndPadding(layoutDirection) + 10.dp).toPx()
                                                }
                                            val stickyHeaderCornerRadius = with(density) { 28.5.dp.toPx() }
                                            val stickyHeaderClipTopInset = with(density) { 0.5.dp.toPx() }
                                            val nativeStickyHeaderClipShape =
                                                remember(stickyHeaderStartInset, stickyHeaderEndInset, stickyHeaderCornerRadius, stickyHeaderClipTopInset) {
                                                    GenericShape { size, _ ->
                                                        val right = size.width - stickyHeaderEndInset
                                                        val cornerBottom = stickyHeaderClipTopInset + stickyHeaderCornerRadius
                                                        val control = stickyHeaderCornerRadius * 0.5522848f
                                                        moveTo(stickyHeaderStartInset + stickyHeaderCornerRadius, stickyHeaderClipTopInset)
                                                        lineTo(right - stickyHeaderCornerRadius, stickyHeaderClipTopInset)
                                                        cubicTo(
                                                            right - stickyHeaderCornerRadius + control,
                                                            stickyHeaderClipTopInset,
                                                            right,
                                                            cornerBottom - control,
                                                            right,
                                                            cornerBottom,
                                                        )
                                                        lineTo(size.width, cornerBottom)
                                                        lineTo(size.width, size.height)
                                                        lineTo(0f, size.height)
                                                        lineTo(0f, cornerBottom)
                                                        lineTo(stickyHeaderStartInset, cornerBottom)
                                                        cubicTo(
                                                            stickyHeaderStartInset,
                                                            cornerBottom - control,
                                                            stickyHeaderStartInset + stickyHeaderCornerRadius - control,
                                                            stickyHeaderClipTopInset,
                                                            stickyHeaderStartInset + stickyHeaderCornerRadius,
                                                            stickyHeaderClipTopInset,
                                                        )
                                                        close()
                                                    }
                                                }
                                            LazyColumn(
                                                state = secondLazyListState,
                                                modifier =
                                                    Modifier
                                                        .fillMaxSize()
                                                        .padding(top = contentPadding.calculateTopPadding())
                                                        .then(
                                                            if (nativeComponentsEnabled) {
                                                                Modifier.clip(nativeStickyHeaderClipShape)
                                                            } else {
                                                                Modifier
                                                            },
                                                        ).stagedHeight(),
                                                contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding()),
                                                userScrollEnabled = gradesViewModel.userScrollEnabled,
                                            ) {
                                                subjectGroupedGradeItems.forEach { [title, subjectItems] ->
                                                    stickyHeader(key = title.orEmpty()) {
                                                        EnhancedAnimated(
                                                            modifier = if (animationsEnabled) Modifier.animateItem() else Modifier,
                                                            preset = ZoomIn(),
                                                            enabled = scrollZoomAnimationEnabled,
                                                            durationMillis = 200,
                                                        ) { isAnimated ->
                                                            LaunchedEffect(Unit) {
                                                                if (secondLazyListState.isScrollInProgress && isAnimated && abs(speedState.pxPerSecond) > 4000) {
                                                                    vibrator.enhancedVibrate(EnhancedVibrations.LOW_TICK)
                                                                }
                                                            }
                                                            val subjectKey = remember(title, subjectItems) { gradeAverageCalculator.subjectWeightingKey(title, subjectItems) }
                                                            val subjectTitle =
                                                                subjectItems.firstNotNullOfOrNull { it.subject }?.let(::shortSubjectName)
                                                                    ?: stringResource(Res.string.grades_no_subject)
                                                            val storedSubjectWeighting = subjectWeightings[subjectKey]
                                                            val subjectLevel = subjectItems.firstNotNullOfOrNull { viewModel.levelFor(it) }
                                                            val averageText =
                                                                remember(
                                                                    gradeAverageEnabled,
                                                                    subjectKey,
                                                                    subjectItems,
                                                                    storedSubjectWeighting,
                                                                    gradeAverageUseWeighting,
                                                                    subjectLevel,
                                                                    formats,
                                                                ) {
                                                                    if (gradeAverageEnabled) {
                                                                        val subjectWeighting =
                                                                            storedSubjectWeighting ?: gradeAverageCalculator.loadSubjectWeighting(
                                                                                kSafe = kSafe,
                                                                                subjectKey = subjectKey,
                                                                                useWeightingInsteadOfPercent = gradeAverageUseWeighting,
                                                                                school =
                                                                                    viewModel.user.value
                                                                                        ?.school
                                                                                        .takeIf { subjectLevel?.secondaryStage() == SecondaryStage.TWO },
                                                                            )
                                                                        gradeAverageCalculator.formatAverageLabel(
                                                                            gradeAverageCalculator.calculateSubjectAverage(
                                                                                collections = subjectItems,
                                                                                weighting = subjectWeighting,
                                                                                useWeightingInsteadOfPercent = gradeAverageUseWeighting,
                                                                                level = subjectLevel,
                                                                            ),
                                                                            formats,
                                                                        )
                                                                    } else {
                                                                        null
                                                                    }
                                                                }
                                                            Column(
                                                                Modifier
                                                                    .fillMaxWidth()
                                                                    .height(56.dp)
                                                                    .then(
                                                                        if (nativeComponentsEnabled) {
                                                                            Modifier
                                                                                .padding(verticalPadding)
                                                                                .padding(horizontal = 10.dp)
                                                                                .clip(RoundedCornerShape(28.dp))
                                                                        } else {
                                                                            Modifier
                                                                        },
                                                                    ).then(
                                                                        if (gradeAverageEnabled && !isOpened) {
                                                                            Modifier.clickable(
                                                                                interactionSource = null,
                                                                                indication = if (getPlatform() == Platform.ANDROID) ripple() else LocalIndication.current,
                                                                                onClickLabel = stringResource(Res.string.grades_edit_weightings),
                                                                            ) {
                                                                                vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                                                                                weightingDialogState =
                                                                                    SubjectWeightingDialogState(
                                                                                        subjectTitle = subjectTitle,
                                                                                        subjectKey = subjectKey,
                                                                                        subjectCollections = subjectItems,
                                                                                    )
                                                                                weightingDialogVisible = true
                                                                            }
                                                                        } else {
                                                                            Modifier
                                                                        },
                                                                    ),
                                                            ) {
                                                                if (!nativeComponentsEnabled) HorizontalDivider(thickness = 1.dp)
                                                                Box(Modifier.weight(1f)) {
                                                                    Box(
                                                                        Modifier
                                                                            .fillMaxSize()
                                                                            .enhancedHazeEffect(
                                                                                hazeState =
                                                                                    if (nativeComponentsEnabled) {
                                                                                        viewModel.hazeBackgroundState2
                                                                                    } else {
                                                                                        viewModel.hazeBackgroundState3
                                                                                    },
                                                                                color = colorScheme.secondaryContainer,
                                                                            ).then(
                                                                                if (nativeComponentsEnabled) {
                                                                                    Modifier
                                                                                } else {
                                                                                    Modifier.enhancedHazeEffect(viewModel.hazeBackgroundState2, colorScheme.secondaryContainer) {
                                                                                        mask(Brush.verticalGradient(colors = listOf(Color.Transparent, Color.Red)))
                                                                                    }
                                                                                },
                                                                            ),
                                                                    )
                                                                    Row(
                                                                        modifier =
                                                                            Modifier
                                                                                .fillMaxSize()
                                                                                .padding(horizontal = 16.dp)
                                                                                .then(if (nativeComponentsEnabled) Modifier else Modifier.padding(verticalPadding)),
                                                                        verticalAlignment = Alignment.CenterVertically,
                                                                    ) {
                                                                        Text(
                                                                            text = subjectTitle,
                                                                            modifier = Modifier.weight(1f),
                                                                            style = typography.titleMedium,
                                                                            maxLines = 1,
                                                                            overflow = TextOverflow.Ellipsis,
                                                                        )
                                                                        if (averageText != null && !isOpened) {
                                                                            Text(
                                                                                text = averageText.resolve(),
                                                                                style = typography.titleMedium,
                                                                                fontFamily = FontFamilies.Sniglet,
                                                                                maxLines = 1,
                                                                                overflow = TextOverflow.Ellipsis,
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                                if (!nativeComponentsEnabled) HorizontalDivider(thickness = 1.dp)
                                                            }
                                                        }
                                                    }
                                                    items(subjectItems, key = { it.id }) { collection ->
                                                        EnhancedAnimated(
                                                            modifier = (if (animationsEnabled) Modifier.animateItem() else Modifier).padding(verticalPadding),
                                                            preset = ZoomIn(),
                                                            enabled = scrollZoomAnimationEnabled,
                                                            durationMillis = 200,
                                                        ) { isAnimated ->
                                                            LaunchedEffect(Unit) {
                                                                if (secondLazyListState.isScrollInProgress && isAnimated && abs(speedState.pxPerSecond) > 4000) {
                                                                    vibrator.enhancedVibrate(EnhancedVibrations.LOW_TICK)
                                                                }
                                                            }
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                val grade = collection.grades?.getOrNull(0)
                                                                val notRead = grade?.read == false && viewModel.user.value?.role == "guardian" && showReadMarking
                                                                ListItem(
                                                                    supportingContent = {
                                                                        Column {
                                                                            Text(stringResource(Res.string.grades_given_on, formateDate(collection.givenAt)))

                                                                            val collectionHistories = collection.histories ?: emptyList()
                                                                            val gradeHistories = grade?.histories ?: emptyList()

                                                                            val teachers =
                                                                                (collectionHistories + gradeHistories)
                                                                                    .mapNotNull { it.conductor?.let { conductor -> conductor.id to conductor.name.orEmpty() } }
                                                                                    .distinct()

                                                                            if ((collectionHistories.isNotEmpty() || gradeHistories.isNotEmpty()) && showGradeHistory) {
                                                                                Spacer(Modifier.height(10.dp))
                                                                                Text(stringResource(Res.string.grades_history), textDecoration = TextDecoration.Underline)
                                                                                collectionHistories.filterHistory().forEach {
                                                                                    Row {
                                                                                        it.conductor?.let { conductor ->
                                                                                            Text(
                                                                                                listOfNotNull(
                                                                                                    if (showTeachersWithFirstname) {
                                                                                                        conductor.forename
                                                                                                    } else {
                                                                                                        conductor.forename
                                                                                                            ?.take(1)
                                                                                                            ?.plus(".")
                                                                                                    },
                                                                                                    conductor.name,
                                                                                                ).joinToString(" ") +
                                                                                                    ": ",
                                                                                            )
                                                                                        }
                                                                                        Text(translateHistoryBody(HistoryObject.ASSESSMENT, it.body, teachers, formats).resolve())
                                                                                    }
                                                                                }
                                                                                gradeHistories.filterHistory().forEach {
                                                                                    Row {
                                                                                        it.conductor?.let { conductor ->
                                                                                            Text(
                                                                                                listOfNotNull(
                                                                                                    if (showTeachersWithFirstname) {
                                                                                                        conductor.forename
                                                                                                    } else {
                                                                                                        conductor.forename
                                                                                                            ?.take(1)
                                                                                                            ?.plus(".")
                                                                                                    },
                                                                                                    conductor.name,
                                                                                                ).joinToString(" ") +
                                                                                                    ": ",
                                                                                            )
                                                                                        }
                                                                                        Text(translateHistoryBody(HistoryObject.GRADE, it.body, teachers, formats).resolve())
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    },
                                                                    leadingContent = {
                                                                        BadgedBox(
                                                                            badge = {
                                                                                if (notRead) {
                                                                                    Badge {
                                                                                        Text(stringResource(Res.string.grades_unread_badge))
                                                                                    }
                                                                                }
                                                                            },
                                                                        ) {
                                                                            GradeValueBox(grade?.value, viewModel.levelFor(collection))
                                                                        }
                                                                    },
                                                                    colors = ListItemDefaults.colors(Color.Transparent),
                                                                    modifier = Modifier.weight(1f).hazeSource(viewModel.hazeBackgroundState2),
                                                                ) {
                                                                    Text(listOfNotNull(collection.name, collection.type).joinToString(" - "))
                                                                }
                                                                EnhancedAnimatedVisibility(notRead) {
                                                                    val isLoading = grade?.id in viewModel.gradesBeingMarkedAsRead
                                                                    Box(
                                                                        modifier = Modifier.padding(10.dp),
                                                                        contentAlignment = Alignment.Center,
                                                                    ) {
                                                                        EnhancedIconButton(
                                                                            enabled = !isLoading,
                                                                            onClick = {
                                                                                grade?.let {
                                                                                    viewModel.viewModelScope.launch {
                                                                                        viewModel.markGradeAsRead(it)
                                                                                    }
                                                                                }
                                                                            },
                                                                        ) {
                                                                            Icon(
                                                                                imageVector = MaterialSymbols.Rounded.Check,
                                                                                contentDescription = stringResource(Res.string.grades_mark_as_read),
                                                                            )
                                                                        }
                                                                        this@Row.EnhancedAnimatedVisibility(isLoading) {
                                                                            CircularWavyProgressIndicator(Modifier.size(32.dp))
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
                            }
                        }
                    }
                }
                if (gradesViewModel.contentBlurred) Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures {} })
                topAppBarBackground(effectiveTopPadding)
                val tabLabels =
                    listOfNotNull(
                        stringResource(Res.string.grades_tab_by_date),
                        stringResource(Res.string.grades_tab_by_subject),
                        stringResource(Res.string.grades_tab_abitur).takeIf { showAbitur },
                    )
                val selectTab: (Int) -> Unit = { page ->
                    if (gradesViewModel.userScrollEnabled) scope.launch { pagerState.animateScrollToPage(page) }
                }
                AdaptivePrimaryTabRow(
                    animatedVisibilityScope = animatedVisibilityScope,
                    labels = tabLabels,
                    selectedTabIndex = pagerState.currentPage.coerceAtMost(tabLabels.lastIndex),
                    onTabSelected = selectTab,
                    enabled = gradesViewModel.userScrollEnabled,
                    modifier =
                        if (usesNativePrimaryTabs) {
                            Modifier.onGloballyPositioned {
                                gradesViewModel.topPadding = innerPadding.calculateTopPadding()
                            }
                        } else {
                            Modifier
                                .padding(verticalPadding)
                                .padding(top = innerPadding.calculateTopPadding())
                                .onGloballyPositioned {
                                    gradesViewModel.topPadding = with(density) { it.size.height.toDp() } + innerPadding.calculateTopPadding()
                                }
                        },
                    containerColor = Color.Transparent,
                    divider = {
                        HorizontalDivider(thickness = if (pagerState.currentPage == 0) 2.dp else 1.dp)
                    },
                ) {
                    tabLabels.forEachIndexed { index, label ->
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = { selectTab(index) },
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)),
                            text = {
                                Text(
                                    text = label,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }
                }

                EnhancedAnimatedVisibility(
                    visible = pagerState.currentPage != 2,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                ) {
                    SharedTransitionLayout(
                        modifier =
                            Modifier
                                .offset(y = -toolbarOffset)
                                .padding(verticalPadding)
                                .consumeWindowInsets(toolbarContentPadding)
                                .imePadding(),
                    ) {
                        val sharedContentState = rememberSharedContentState(key = "toolbar-card")
                        val ime = WindowInsets.ime

                        var backProgress by remember { mutableFloatStateOf(0f) }
                        var isBackInProgress by remember { mutableStateOf(false) }
                        @Suppress("DEPRECATION")
                        PredictiveBackHandler(enabled = gradesViewModel.toolbarState != 0 && !gradesViewModel.isLoading) { progressFlow ->
                            try {
                                isBackInProgress = true

                                progressFlow.collect { event ->
                                    backProgress = event.progress
                                }

                                scope.launch {
                                    gradesViewModel.searchQuery.clearText()
                                    gradesViewModel.toolbarState = 0
                                    gradesViewModel.contentBlurred = false
                                    gradesViewModel.toolbarExpansionLocked = true
                                    delay(250.milliseconds)
                                    if (gradesViewModel.toolbarState == 0) gradesViewModel.userScrollEnabled = true
                                    isBackInProgress = false
                                    backProgress = 0f
                                    delay(750.milliseconds)
                                    gradesViewModel.toolbarExpansionLocked = false
                                }
                            } catch (_: CancellationException) {
                                isBackInProgress = false
                                backProgress = 0f
                            }
                        }
                        val backHandlingModifier =
                            if (isBackInProgress) {
                                Modifier.graphicsLayer {
                                    scaleX = 1f - (backProgress * 0.2f)
                                    scaleY = 1f - (backProgress * 0.2f)
                                }
                            } else {
                                Modifier
                            }

                        LaunchedEffect(isScreenExiting) {
                            if (isScreenExiting && gradesViewModel.toolbarState != 0) {
                                gradesViewModel.toolbarState = 0
                                gradesViewModel.searchQuery.clearText()
                                gradesViewModel.contentBlurred = false
                                gradesViewModel.userScrollEnabled = true
                                isBackInProgress = false
                                backProgress = 0f
                            }
                        }

                        val toolbarTransition = updateTransition(gradesViewModel.toolbarState, label = "grades toolbar")
                        toolbarTransition.AnimatedContent(
                            modifier =
                                Modifier.padding(top = gradesViewModel.topPadding + 12.dp + toolbarOffset).onGloballyPositioned {
                                    if (toolbarTransition.currentState < 2 && toolbarTransition.targetState < 2) {
                                        gradesViewModel.toolbarPadding =
                                            with(density) {
                                                (if (getPlatform() == Platform.IOS) 0.dp else ime.getBottom(density).toDp()) + it.size.height.toDp() + 12.dp
                                            }
                                    }
                                },
                            contentAlignment = Alignment.BottomCenter,
                            transitionSpec = {
                                if (isScreenExiting) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    fadeIn(animationSpec = tween(250)) togetherWith
                                        fadeOut(animationSpec = tween(250)) using
                                        SizeTransform(
                                            clip = false,
                                            sizeAnimationSpec = { _, _ -> spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow) },
                                        )
                                }
                            },
                        ) { targetState ->
                            when (targetState) {
                                0 -> {
                                    Box(
                                        contentAlignment = Alignment.BottomCenter,
                                    ) {
                                        HorizontalFloatingToolbar(
                                            expanded = !(animationsEnabled && !gradesViewModel.toolbarExpansionLocked) || currentLazyListState.isScrollingUp(),
                                            modifier =
                                                Modifier
                                                    .enhancedSharedBounds(
                                                        sharedTransitionScope = sharedTransitionScope,
                                                        sharedContentState = sharedContentState,
                                                        animatedVisibilityScope = this@AnimatedContent,
                                                        boundsTransform = { _, _ ->
                                                            spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow)
                                                        },
                                                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit),
                                                        renderInOverlayDuringTransition = !isScreenExiting,
                                                    ).clip(RoundedCornerShape(100))
                                                    .enhancedHazeEffect(
                                                        hazeState = viewModel.hazeBackgroundState,
                                                        color = colorScheme.primaryContainer,
                                                        glassShape = RoundedCornerShape(100),
                                                    ),
                                            colors = FloatingToolbarDefaults.standardFloatingToolbarColors(Color.Transparent),
                                            leadingContent = {
                                                EnhancedIconButton(
                                                    onClick = {
                                                        gradesViewModel.toolbarState = 1
                                                        isBackInProgress = false
                                                        backProgress = 0f
                                                    },
                                                    enabled = !gradesViewModel.isLoading && pagerState.currentPage != 2,
                                                    isExpressive = false,
                                                ) {
                                                    Icon(
                                                        imageVector = MaterialSymbols.Rounded.Search,
                                                        contentDescription = stringResource(Res.string.grades_search),
                                                        tint = hazeContentColor,
                                                    )
                                                }
                                                EnhancedIconButton(
                                                    onClick = {
                                                        gradesViewModel.toolbarState = 2
                                                        isBackInProgress = false
                                                        backProgress = 0f
                                                        gradesViewModel.userScrollEnabled = false
                                                        gradesViewModel.contentBlurred = true
                                                    },
                                                    enabled = viewModel.years.isNotEmpty() && !gradesViewModel.isLoading && pagerState.currentPage != 2,
                                                ) {
                                                    Icon(
                                                        imageVector = MaterialSymbols.Rounded.Calendar_month,
                                                        contentDescription = stringResource(Res.string.grades_select_years),
                                                        tint = hazeContentColor,
                                                    )
                                                }
                                            },
                                            trailingContent = {
                                                EnhancedIconButton(
                                                    onClick = {
                                                        if (isOpened) {
                                                            scope.launch {
                                                                gradesViewModel.isLoading = true
                                                                viewModel.openGradesFromJson {
                                                                    gradesViewModel.selectDefault(viewModel, viewModel.years.lastOrNull())
                                                                }
                                                                gradesViewModel.isLoading = false
                                                            }
                                                        } else {
                                                            gradesViewModel.refreshGrades(viewModel)
                                                        }
                                                    },
                                                    enabled = !gradesViewModel.isLoading,
                                                ) {
                                                    Icon(
                                                        imageVector = MaterialSymbols.Rounded.Refresh,
                                                        contentDescription = stringResource(Res.string.grades_refresh),
                                                        tint = hazeContentColor,
                                                    )
                                                }
                                                EnhancedIconButton(
                                                    onClick = {
                                                        gradesViewModel.toolbarState = 3
                                                        isBackInProgress = false
                                                        backProgress = 0f
                                                        gradesViewModel.userScrollEnabled = false
                                                        gradesViewModel.contentBlurred = true
                                                    },
                                                    enabled = !gradesViewModel.isLoading,
                                                    isExpressive = false,
                                                ) {
                                                    Icon(
                                                        imageVector = MaterialSymbols.Rounded.Settings,
                                                        contentDescription = stringResource(Res.string.nav_settings),
                                                        tint = hazeContentColor,
                                                    )
                                                }
                                            },
                                            collapsedShadowElevation = 0.dp,
                                            expandedShadowElevation = 0.dp,
                                        ) {
                                            EnhancedIconButton(
                                                onClick = {
                                                    gradesViewModel.toolbarState = 4
                                                    isBackInProgress = false
                                                    backProgress = 0f
                                                    gradesViewModel.userScrollEnabled = false
                                                    gradesViewModel.contentBlurred = true
                                                },
                                                enabled = !gradesViewModel.isLoading && pagerState.currentPage != 2,
                                                modifier = Modifier.width(64.dp),
                                                colors =
                                                    IconButtonDefaults.filledIconButtonColors(
                                                        containerColor = colorScheme.primary.copy(0.5f),
                                                        disabledContainerColor = Color.Transparent,
                                                    ),
                                                isExpressive = !animationsEnabled || currentLazyListState.isScrollingUp(),
                                            ) { enabled ->
                                                Icon(
                                                    imageVector = MaterialSymbols.Rounded.Bar_chart,
                                                    contentDescription = stringResource(Res.string.grades_charts),
                                                    tint = if (enabled) colorScheme.onPrimary else hazeContentColor,
                                                )
                                            }
                                        }
                                    }
                                }

                                1 -> {
                                    Box(
                                        contentAlignment = Alignment.BottomCenter,
                                    ) {
                                        Card(
                                            modifier =
                                                Modifier
                                                    .enhancedSharedBounds(
                                                        sharedTransitionScope = sharedTransitionScope,
                                                        sharedContentState = sharedContentState,
                                                        animatedVisibilityScope = this@AnimatedContent,
                                                        boundsTransform = { _, _ ->
                                                            spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow)
                                                        },
                                                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit),
                                                        renderInOverlayDuringTransition = !isScreenExiting,
                                                    ).then(backHandlingModifier)
                                                    .padding(horizontal = 12.dp)
                                                    .sizeIn(maxWidth = 500.dp)
                                                    .clip(RoundedCornerShape(28.dp))
                                                    .enhancedHazeEffect(viewModel.hazeBackgroundState, colorScheme.primaryContainer),
                                            colors = CardDefaults.cardColors(Color.Transparent),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                val focusRequester = remember { FocusRequester() }
                                                if (getPlatform() == Platform.IOS) {
                                                    LaunchedEffect(toolbarTransition.currentState, toolbarTransition.isRunning) {
                                                        if (toolbarTransition.currentState == 1 && !toolbarTransition.isRunning) {
                                                            focusRequester.requestFocus()
                                                        }
                                                    }
                                                } else {
                                                    LaunchedEffect(Unit) {
                                                        delay(500.milliseconds)
                                                        focusRequester.requestFocus()
                                                    }
                                                }
                                                EnhancedIconButton(
                                                    onClick = {},
                                                    modifier = Modifier.clearAndSetSemantics {},
                                                    enabled = false,
                                                ) {
                                                    Icon(
                                                        imageVector = MaterialSymbols.Rounded.Search,
                                                        contentDescription = null,
                                                        tint = hazeContentColor,
                                                    )
                                                }
                                                EnhancedBasicTextField(
                                                    state = gradesViewModel.searchQuery,
                                                    modifier =
                                                        Modifier
                                                            .weight(1f)
                                                            .padding(vertical = 15.dp)
                                                            .focusRequester(focusRequester),
                                                    lineLimits = TextFieldLineLimits.SingleLine,
                                                    textStyle = TextStyle.Default.copy(hazeContentColor, 20.sp),
                                                    cursorBrush = SolidColor(hazeContentColor),
                                                )
                                                EnhancedIconButton(
                                                    onClick = {
                                                        softwareKeyboardController?.hide()
                                                        gradesViewModel.searchQuery.clearText()
                                                        gradesViewModel.closeToolbar()
                                                    },
                                                    isExpressive = false,
                                                ) {
                                                    Icon(
                                                        imageVector = MaterialSymbols.Rounded.Close,
                                                        contentDescription = stringResource(Res.string.grades_close_search),
                                                        tint = hazeContentColor,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                2 -> {
                                    Box(
                                        contentAlignment = Alignment.BottomCenter,
                                    ) {
                                        Card(
                                            modifier =
                                                Modifier
                                                    .enhancedSharedBounds(
                                                        sharedTransitionScope = sharedTransitionScope,
                                                        sharedContentState = sharedContentState,
                                                        animatedVisibilityScope = this@AnimatedContent,
                                                        boundsTransform = { _, _ ->
                                                            spring(0.65f, Spring.StiffnessMediumLow)
                                                        },
                                                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit),
                                                        renderInOverlayDuringTransition = !isScreenExiting,
                                                    ).then(backHandlingModifier)
                                                    .padding(horizontal = 12.dp)
                                                    .sizeIn(maxWidth = 500.dp)
                                                    .clip(RoundedCornerShape(28.dp))
                                                    .enhancedHazeEffect(viewModel.hazeBackgroundState, colorScheme.primaryContainer),
                                            colors = CardDefaults.cardColors(Color.Transparent),
                                        ) {
                                            LaunchedEffect(Unit) {
                                                if (!viewModel.allGradeCollectionsLoaded.value) {
                                                    gradesViewModel.isLoading = true
                                                    try {
                                                        viewModel.loadAllGradeCollections()
                                                    } finally {
                                                        gradesViewModel.isLoading = false
                                                    }
                                                }
                                            }
                                            val availableStages =
                                                viewModel.years
                                                    .mapNotNull { viewModel.levelsByYear[it.id]?.secondaryStage() }
                                                    .distinct()
                                            val selectedStage =
                                                gradesViewModel.selectedSecondaryStage
                                                    ?.takeIf { it in availableStages }
                                                    ?: availableStages.lastOrNull()
                                            Text(
                                                text = stringResource(if (selectedStage == SecondaryStage.TWO) Res.string.grades_semesters else Res.string.grades_years),
                                                modifier = Modifier.padding(15.dp).align(Alignment.CenterHorizontally),
                                                color = hazeContentColor,
                                                style = typography.headlineSmall,
                                            )
                                            ProvideTextStyle(LocalTextStyle.current.copy(hazeContentColor)) {
                                                if (availableStages.size > 1) {
                                                    PrimaryTabRow(
                                                        selectedTabIndex = availableStages.indexOf(selectedStage),
                                                        containerColor = Color.Transparent,
                                                        divider = {},
                                                    ) {
                                                        availableStages.forEach { stage ->
                                                            Tab(
                                                                selected = selectedStage == stage,
                                                                text = {
                                                                    Text(
                                                                        if (stage == SecondaryStage.TWO) {
                                                                            stringResource(Res.string.grades_upper_secondary)
                                                                        } else {
                                                                            stringResource(Res.string.grades_lower_secondary)
                                                                        },
                                                                    )
                                                                },
                                                                onClick = {
                                                                    gradesViewModel.selectDefault(
                                                                        viewModel,
                                                                        viewModel.years.lastOrNull { viewModel.levelsByYear[it.id]?.secondaryStage() == stage },
                                                                    )
                                                                    vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                                                },
                                                                modifier = Modifier.clip(RoundedCornerShape(8.dp)),
                                                            )
                                                        }
                                                    }
                                                }
                                                EnhancedAnimatedContent(
                                                    targetState = selectedStage,
                                                    modifier = Modifier.weight(1f, false),
                                                ) { stage ->
                                                    LazyColumn(
                                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                                    ) {
                                                        if (stage == SecondaryStage.TWO) {
                                                            val halfYearsByYear = halfYearsByYear(viewModel)
                                                            items(halfYearsByYear.values.flatten()) { halfYear ->
                                                                val name =
                                                                    Regex("""(.)\. ?(?:HJ|Halbjahr)(.*)""").matchEntire(halfYear.name)?.destructured?.let { [number, year] ->
                                                                        stringResource(Res.string.grades_semester_name, halfYear.name, number, year.replaceFirst(" ", ", "))
                                                                    } ?: halfYear.name
                                                                Row(
                                                                    modifier =
                                                                        Modifier
                                                                            .fillMaxWidth()
                                                                            .clickable(enabled = !gradesViewModel.isLoading) {
                                                                                gradesViewModel.toggleHalfYear(viewModel, halfYear)
                                                                                vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                                                            }.padding(horizontal = 15.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                ) {
                                                                    EnhancedCheckbox(
                                                                        checked = gradesViewModel.selectedHalfYears.any { it.id == halfYear.id },
                                                                        onCheckedChange = { gradesViewModel.toggleHalfYear(viewModel, halfYear) },
                                                                        modifier = Modifier.semantics { contentDescription = name },
                                                                        enabled = !gradesViewModel.isLoading,
                                                                    )
                                                                    Text(
                                                                        text = stringResource(Res.string.grades_period, name, formateDate(halfYear.from), formateDate(halfYear.to)),
                                                                        style = typography.bodyLarge,
                                                                    )
                                                                }
                                                            }
                                                        } else {
                                                            items(
                                                                viewModel.years.filter {
                                                                    viewModel.levelsByYear[it.id]?.secondaryStage() == stage
                                                                },
                                                            ) { year ->
                                                                Row(
                                                                    modifier =
                                                                        Modifier
                                                                            .fillMaxWidth()
                                                                            .clickable(enabled = !gradesViewModel.isLoading) {
                                                                                if (!gradesViewModel.selectedYears.remove(year)) gradesViewModel.selectedYears.add(year)
                                                                                vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                                                            }.padding(horizontal = 15.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                ) {
                                                                    EnhancedCheckbox(
                                                                        checked = gradesViewModel.selectedYears.contains(year),
                                                                        onCheckedChange = {
                                                                            if (!gradesViewModel.selectedYears.remove(year)) gradesViewModel.selectedYears.add(year)
                                                                        },
                                                                        modifier = Modifier.semantics { contentDescription = year.name },
                                                                        enabled = !gradesViewModel.isLoading,
                                                                    )
                                                                    Text(
                                                                        text = stringResource(Res.string.grades_period, year.name, formateDate(year.from), formateDate(year.to)),
                                                                        style = typography.bodyLarge,
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            EnhancedButton(
                                                onClick = {
                                                    gradesViewModel.closeToolbar()
                                                },
                                                enabled = !gradesViewModel.isLoading,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).align(Alignment.End),
                                            ) {
                                                EnhancedAnimatedContent(gradesViewModel.isLoading) {
                                                    if (it) {
                                                        CircularWavyProgressIndicator()
                                                    } else {
                                                        Text(stringResource(Res.string.action_close))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                3 -> {
                                    var settingsControlsReady by remember { mutableStateOf(!nativeComponentsEnabled) }
                                    LaunchedEffect(Unit) {
                                        delay(60.milliseconds)
                                        settingsControlsReady = true
                                    }
                                    val settingsControlsVisible = targetState == gradesViewModel.toolbarState && settingsControlsReady
                                    Box(
                                        contentAlignment = Alignment.BottomCenter,
                                    ) {
                                        Card(
                                            modifier =
                                                Modifier
                                                    .enhancedSharedBounds(
                                                        sharedTransitionScope = sharedTransitionScope,
                                                        sharedContentState = sharedContentState,
                                                        animatedVisibilityScope = this@AnimatedContent,
                                                        boundsTransform = { _, _ ->
                                                            spring(0.65f, Spring.StiffnessMediumLow)
                                                        },
                                                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit),
                                                        renderInOverlayDuringTransition = !isScreenExiting,
                                                    ).then(backHandlingModifier)
                                                    .padding(horizontal = 12.dp)
                                                    .sizeIn(maxWidth = 500.dp)
                                                    .clip(RoundedCornerShape(28.dp))
                                                    .enhancedHazeEffect(viewModel.hazeBackgroundState, colorScheme.primaryContainer),
                                            colors = CardDefaults.cardColors(Color.Transparent),
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.nav_settings),
                                                modifier = Modifier.padding(15.dp).align(Alignment.CenterHorizontally),
                                                color = hazeContentColor,
                                                style = typography.headlineSmall,
                                            )
                                            ProvideTextStyle(LocalTextStyle.current.copy(hazeContentColor)) {
                                                LazyColumn(
                                                    modifier = Modifier.weight(1f, false),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                                ) {
                                                    if (!isOpened) {
                                                        settingsToggleItem(
                                                            checked = gradeAverageEnabled,
                                                            onCheckedChange = {
                                                                gradeAverageEnabled = it
                                                                put("gradeAverageEnabled", it)
                                                                if (!it) {
                                                                    weightingDialogVisible = false
                                                                }
                                                            },
                                                            text = Res.string.grades_setting_averages,
                                                            icon = MathAvg,
                                                            textModifier = Modifier.skipToLookaheadSize(),
                                                            position = PreferencePosition.Top,
                                                            controlVisible = settingsControlsVisible,
                                                            nativeControlFadeIn = true,
                                                        )
                                                        settingsToggleItem(
                                                            checked = gradeAverageUseWeighting,
                                                            onCheckedChange = {
                                                                if (gradeAverageUseWeighting != it) {
                                                                    gradeAverageUseWeighting = it
                                                                    put("gradeAverageUseWeighting", it)
                                                                    gradeAverageCalculator.convertStoredSubjectWeightingsMode(
                                                                        kSafe = kSafe,
                                                                        useWeightingInsteadOfPercent = it,
                                                                    )
                                                                    subjectWeightings.clear()
                                                                }
                                                            },
                                                            text = Res.string.grades_setting_use_weightings,
                                                            icon = MaterialSymbols.Rounded.Balance,
                                                            textModifier = Modifier.skipToLookaheadSize(),
                                                            position = PreferencePosition.Middle,
                                                            controlVisible = settingsControlsVisible,
                                                            nativeControlFadeIn = true,
                                                        )
                                                    }
                                                    settingsToggleItem(
                                                        checked = showGradeHistory,
                                                        onCheckedChange = {
                                                            showGradeHistory = it
                                                            put("showGradeHistory", it)
                                                        },
                                                        text = Res.string.grades_setting_history,
                                                        icon = MaterialSymbols.Rounded.History,
                                                        textModifier = Modifier.skipToLookaheadSize(),
                                                        position =
                                                            if (viewModel.isDemoAccount.value) {
                                                                PreferencePosition.Bottom
                                                            } else if (isOpened) {
                                                                PreferencePosition.Single
                                                            } else {
                                                                PreferencePosition.Middle
                                                            },
                                                        controlVisible = settingsControlsVisible,
                                                        nativeControlFadeIn = true,
                                                    )
                                                    if (!viewModel.isDemoAccount.value && !isOpened) {
                                                        settingsToggleItem(
                                                            checked = showCollectionsWithoutGrades,
                                                            onCheckedChange = {
                                                                showCollectionsWithoutGrades = it
                                                                put("showCollectionsWithoutGrades", it)
                                                            },
                                                            text = Res.string.grades_setting_assessments_without_grades,
                                                            icon = MaterialSymbols.Rounded.Disabled_visible,
                                                            textModifier = Modifier.skipToLookaheadSize(),
                                                            position = PreferencePosition.Middle,
                                                            controlVisible = settingsControlsVisible,
                                                            nativeControlFadeIn = true,
                                                        )
                                                        if (viewModel.user.value?.role == "guardian") {
                                                            settingsToggleItem(
                                                                checked = showReadMarking,
                                                                onCheckedChange = {
                                                                    showReadMarking = it
                                                                    put("showReadMarking", it)
                                                                },
                                                                text = Res.string.grades_setting_read_marking,
                                                                icon = MaterialSymbols.Rounded.Done_all,
                                                                textModifier = Modifier.skipToLookaheadSize(),
                                                                position = PreferencePosition.Middle,
                                                                controlVisible = settingsControlsVisible,
                                                                nativeControlFadeIn = true,
                                                            )
                                                        }
                                                        settingsToggleItem(
                                                            checked = showTeachersWithFirstname,
                                                            onCheckedChange = {
                                                                showTeachersWithFirstname = it
                                                                put("showTeachersWithFirstname", it)
                                                            },
                                                            text = Res.string.grades_setting_teacher_first_names,
                                                            icon = MaterialSymbols.Rounded.Title,
                                                            textModifier = Modifier.skipToLookaheadSize(),
                                                            position = PreferencePosition.Bottom,
                                                            controlVisible = settingsControlsVisible,
                                                            nativeControlFadeIn = true,
                                                        )
                                                    }
                                                }
                                            }
                                            EnhancedButton(
                                                onClick = {
                                                    gradesViewModel.closeToolbar()
                                                },
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).align(Alignment.End),
                                            ) {
                                                Text(stringResource(Res.string.action_close))
                                            }
                                        }
                                    }
                                }

                                4 -> {
                                    Box(
                                        contentAlignment = Alignment.BottomCenter,
                                    ) {
                                        Card(
                                            modifier =
                                                Modifier
                                                    .enhancedSharedBounds(
                                                        sharedTransitionScope = sharedTransitionScope,
                                                        sharedContentState = sharedContentState,
                                                        animatedVisibilityScope = this@AnimatedContent,
                                                        boundsTransform = { _, _ ->
                                                            spring(0.65f, Spring.StiffnessMediumLow)
                                                        },
                                                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit),
                                                        renderInOverlayDuringTransition = !isScreenExiting,
                                                    ).then(backHandlingModifier)
                                                    .padding(horizontal = 12.dp)
                                                    .sizeIn(maxWidth = 600.dp)
                                                    .clip(RoundedCornerShape(28.dp))
                                                    .enhancedHazeEffect(viewModel.hazeBackgroundState, colorScheme.surfaceContainerHighest),
                                            colors = CardDefaults.cardColors(Color.Transparent),
                                        ) {
                                            GradeDiagrams(viewModel, gradesViewModel)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        weightingDialogState?.let { dialogState ->
            val dialogLevel = dialogState.subjectCollections.firstNotNullOfOrNull { viewModel.levelFor(it) }
            val dialogSchool =
                viewModel.user.value
                    ?.school
                    .takeIf { dialogLevel?.secondaryStage() == SecondaryStage.TWO }
            val currentWeighting =
                subjectWeightings[dialogState.subjectKey] ?: gradeAverageCalculator.loadSubjectWeighting(
                    kSafe = kSafe,
                    subjectKey = dialogState.subjectKey,
                    useWeightingInsteadOfPercent = gradeAverageUseWeighting,
                    school = dialogSchool,
                )

            GradeWeightingDialog(
                visible = weightingDialogVisible && gradeAverageEnabled,
                subjectTitle = dialogState.subjectTitle,
                collections = dialogState.subjectCollections,
                level = dialogLevel,
                weighting = currentWeighting,
                useWeightingInsteadOfPercent = gradeAverageUseWeighting,
                onDismissRequest = {
                    scope.launch {
                        weightingDialogVisible = false
                        delay(300.milliseconds)
                        weightingDialogState = null
                    }
                },
                onCategoryWeightChanged = { categoryId, weight ->
                    val latestWeighting =
                        subjectWeightings[dialogState.subjectKey] ?: gradeAverageCalculator.loadSubjectWeighting(
                            kSafe = kSafe,
                            subjectKey = dialogState.subjectKey,
                            useWeightingInsteadOfPercent = gradeAverageUseWeighting,
                            school = dialogSchool,
                        )
                    val updatedWeighting = latestWeighting.withCategoryWeight(categoryId, weight)
                    subjectWeightings[dialogState.subjectKey] = updatedWeighting
                    gradeAverageCalculator.persistSubjectWeighting(
                        kSafe = kSafe,
                        subjectKey = dialogState.subjectKey,
                        weighting = updatedWeighting,
                    )
                },
                onTypeCategoryChanged = { typeName, categoryId ->
                    val latestWeighting =
                        subjectWeightings[dialogState.subjectKey] ?: gradeAverageCalculator.loadSubjectWeighting(
                            kSafe = kSafe,
                            subjectKey = dialogState.subjectKey,
                            useWeightingInsteadOfPercent = gradeAverageUseWeighting,
                            school = dialogSchool,
                        )
                    val updatedWeighting = latestWeighting.withTypeCategory(typeName, categoryId)
                    subjectWeightings[dialogState.subjectKey] = updatedWeighting
                    gradeAverageCalculator.persistSubjectWeighting(
                        kSafe = kSafe,
                        subjectKey = dialogState.subjectKey,
                        weighting = updatedWeighting,
                    )
                },
                onResetToDefault = {
                    subjectWeightings[dialogState.subjectKey] = gradeAverageCalculator.defaultSubjectWeightingConfig(gradeAverageUseWeighting, dialogSchool)
                    gradeAverageCalculator.clearSubjectWeighting(
                        kSafe = kSafe,
                        subjectKey = dialogState.subjectKey,
                    )
                },
            )
        }
    }
}
