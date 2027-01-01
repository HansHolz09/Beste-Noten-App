package com.hansholz.bestenotenapp.screens.timetable

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.PredictiveBackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_cancel
import bestenotenapp.composeapp.generated.resources.logo
import bestenotenapp.composeapp.generated.resources.nav_timetable
import bestenotenapp.composeapp.generated.resources.timetable_date_picker_confirm
import bestenotenapp.composeapp.generated.resources.timetable_date_picker_title
import bestenotenapp.composeapp.generated.resources.timetable_download
import bestenotenapp.composeapp.generated.resources.timetable_export_failed
import bestenotenapp.composeapp.generated.resources.timetable_export_file_name
import bestenotenapp.composeapp.generated.resources.timetable_menu
import bestenotenapp.composeapp.generated.resources.timetable_next_week
import bestenotenapp.composeapp.generated.resources.timetable_no_lessons
import bestenotenapp.composeapp.generated.resources.timetable_open_date_picker
import bestenotenapp.composeapp.generated.resources.timetable_previous_week
import bestenotenapp.composeapp.generated.resources.timetable_refresh
import bestenotenapp.composeapp.generated.resources.timetable_save
import bestenotenapp.composeapp.generated.resources.timetable_share
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Arrow_back
import com.composables.icons.materialsymbols.rounded.Arrow_back_ios_new
import com.composables.icons.materialsymbols.rounded.Arrow_forward
import com.composables.icons.materialsymbols.rounded.Arrow_forward_ios
import com.composables.icons.materialsymbols.rounded.Calendar_month
import com.composables.icons.materialsymbols.rounded.Download
import com.composables.icons.materialsymbols.rounded.Event_busy
import com.composables.icons.materialsymbols.rounded.Ios_share
import com.composables.icons.materialsymbols.rounded.Menu
import com.composables.icons.materialsymbols.rounded.Refresh
import com.composables.icons.materialsymbols.rounded.Save
import com.composables.icons.materialsymbols.rounded.Share
import com.dokar.sonner.Toast
import com.dokar.sonner.ToastType
import com.hansholz.bestenotenapp.api.models.JournalWeek
import com.hansholz.bestenotenapp.components.AdaptiveDatePicker
import com.hansholz.bestenotenapp.components.EmptyStateMessage
import com.hansholz.bestenotenapp.components.TopAppBarScaffold
import com.hansholz.bestenotenapp.components.UpdateOnNewDay
import com.hansholz.bestenotenapp.components.capturable
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedContentBlur
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.currentHazeSourceKey
import com.hansholz.bestenotenapp.components.enhanced.enhancedHazeContentColor
import com.hansholz.bestenotenapp.components.enhanced.enhancedHazeEffect
import com.hansholz.bestenotenapp.components.enhanced.enhancedSharedBounds
import com.hansholz.bestenotenapp.components.enhanced.enhancedSharedElement
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedPagerState
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.hazeSourceTopFade
import com.hansholz.bestenotenapp.components.rememberCaptureController
import com.hansholz.bestenotenapp.main.LocalHideNativeDateTimePickers
import com.hansholz.bestenotenapp.main.LocalNativeBottomBarPadding
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalPrewarmNativeDateTimePickers
import com.hansholz.bestenotenapp.main.LocalShowAbsences
import com.hansholz.bestenotenapp.main.LocalShowOnlyRelevantData
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.main.getPlatform
import com.hansholz.bestenotenapp.main.isApplePlatform
import com.hansholz.bestenotenapp.navigation.AppShortcuts
import com.hansholz.bestenotenapp.notifications.TimetableNotificationEngine
import com.hansholz.bestenotenapp.theme.FontFamilies
import com.hansholz.bestenotenapp.utils.captureAsyncAndSaveOrShare
import com.hansholz.bestenotenapp.utils.localizedText
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.weekNr
import com.hansholz.bestenotenapp.utils.withRelevantLessons
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.format
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.TimeSource

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalComposeUiApi::class, FormatStringsInDatetimeFormats::class)
@Composable
fun Timetable(
    viewModel: ViewModel,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
) {
    with(sharedTransitionScope) {
        val timetableViewModel = viewModel { TimetableViewModel(viewModel) }

        val scope = rememberCoroutineScope()
        val vibrator = rememberEnhancedVibrator()
        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current
        val hideNativeDateTimePickers = LocalHideNativeDateTimePickers.current
        val prewarmNativeDateTimePickers = LocalPrewarmNativeDateTimePickers.current
        var lastActivity by remember { mutableStateOf(TimeSource.Monotonic.markNow()) }
        val nativeComponentsEnabled by LocalNativeComponentsEnabled.current
        val hazeContentColor = enhancedHazeContentColor(colorScheme.onPrimaryContainer)

        var showAbsences by LocalShowAbsences.current
        val showOnlyRelevantData by LocalShowOnlyRelevantData.current

        val isCompactWindow =
            !currentWindowAdaptiveInfoV2()
                .windowSizeClass
                .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

        TopAppBarScaffold(
            modifier =
                Modifier.enhancedSharedBounds(
                    sharedTransitionScope = sharedTransitionScope,
                    sharedContentState = rememberSharedContentState(key = "timetable-card"),
                    animatedVisibilityScope = animatedVisibilityScope,
                ),
            title = stringResource(Res.string.nav_timetable),
            titleModifier =
                Modifier
                    .enhancedSharedElement(
                        sharedTransitionScope = sharedTransitionScope,
                        sharedContentState = rememberSharedContentState(key = "timetable-title"),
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
                        contentDescription = stringResource(Res.string.timetable_menu),
                    )
                }
            },
            sideMenuExpanded = viewModel.mediumExpandedDrawerState.value.isOpen,
            hazeState = viewModel.hazeBackgroundState,
        ) { innerPadding, topAppBarBackground ->
            Box(
                Modifier.fillMaxSize().pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(PointerEventPass.Initial)
                            lastActivity = TimeSource.Monotonic.markNow()
                        }
                    }
                },
            ) {
                val isScreenExiting by remember {
                    derivedStateOf { animatedVisibilityScope.transition.targetState == EnterExitState.PostExit }
                }
                val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
                val nativeBottomBarPadding = LocalNativeBottomBarPadding.current
                var bottomPadding by remember { mutableStateOf(innerPadding.calculateBottomPadding()) }
                var bottomBarPadding by remember { mutableStateOf(nativeBottomBarPadding) }
                if (!isScreenExiting) {
                    bottomPadding = innerPadding.calculateBottomPadding()
                    bottomBarPadding = nativeBottomBarPadding
                }
                val toolbarOffset = bottomBarPadding ?: (bottomPadding + 12.dp)

                val topPadding = innerPadding.calculateTopPadding()
                val toolbarContentPadding = PaddingValues(top = topPadding, bottom = (toolbarOffset - 12.dp).coerceAtLeast(0.dp))
                val contentPadding = PaddingValues(top = topPadding, bottom = toolbarContentPadding.calculateBottomPadding() + timetableViewModel.toolbarPadding)
                val verticalPadding = PaddingValues(start = innerPadding.calculateStartPadding(layoutDirection), end = innerPadding.calculateEndPadding(layoutDirection))

                val lessonPopupShown = remember { mutableStateOf(false) }
                val pagerState = rememberEnhancedPagerState(Int.MAX_VALUE, Int.MAX_VALUE / 2)
                var isCurrentWeekLoading by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    repeat(3) { index ->
                        do {
                            delay(500.milliseconds)
                            if (isCurrentWeekLoading || lessonPopupShown.value || timetableViewModel.contentBlurred ||
                                pagerState.isScrollInProgress || animatedVisibilityScope.transition.isRunning
                            ) {
                                lastActivity = TimeSource.Monotonic.markNow()
                            }
                        } while (lastActivity.elapsedNow() < if (index == 0) 1.5.seconds else 10.seconds)
                        prewarmNativeDateTimePickers(index == 0)
                    }
                }
                UpdateOnNewDay {
                    lessonPopupShown.value = false
                    viewModel.journalWeeks.clear()
                    timetableViewModel.startPageDate = currentSchoolDay()
                    pagerState.scrollToPage(Int.MAX_VALUE / 2)
                    listOf(0, -1, 1).forEach { offset ->
                        scope.launch { viewModel.getJournalWeek(timetableViewModel.startPageDate.plus(offset, DateTimeUnit.WEEK)) }
                    }
                }
                val pendingTimetableDate by AppShortcuts.pendingTimetableDate
                LaunchedEffect(pendingTimetableDate) {
                    val date = pendingTimetableDate ?: return@LaunchedEffect
                    val startDate = timetableViewModel.startPageDate
                    val startMonday = startDate.minus(startDate.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
                    val monday = date.minus(date.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
                    pagerState.scrollToPage(Int.MAX_VALUE / 2 + startMonday.daysUntil(monday) / 7)
                    AppShortcuts.pendingTimetableDate.value = null
                }
                val contentBlurRadius = animateDpAsState(if (timetableViewModel.contentBlurred) 10.dp else 0.dp)
                var refreshTick by retain { mutableStateOf(0) }
                val allAbsences by remember(viewModel, showAbsences) {
                    derivedStateOf { if (showAbsences) viewModel.absences.flatMap { it.second }.distinctBy { it.id } else emptyList() }
                }

                @Composable
                fun pageContent(
                    currentPage: Int,
                    captureOnly: Boolean = false,
                    isLoaded: (Boolean) -> Unit = {},
                ) {
                    val isCurrentPage by remember(pagerState, currentPage) {
                        derivedStateOf { currentPage == pagerState.currentPage }
                    }
                    val weekDate =
                        retain(timetableViewModel.startPageDate, currentPage) {
                            timetableViewModel.startPageDate.plus(currentPage - (Int.MAX_VALUE / 2), DateTimeUnit.WEEK)
                        }
                    var isLoading by remember(weekDate, showAbsences, showOnlyRelevantData) { mutableStateOf(true) }
                    var week by retain(weekDate) { mutableStateOf<JournalWeek?>(null) }

                    suspend fun loadWeek(
                        useCached: Boolean = true,
                        getAbsences: Boolean = false,
                    ): JournalWeek? {
                        val loadedWeek = viewModel.getJournalWeek(weekDate, useCached, getAbsences) ?: return null
                        if (!showOnlyRelevantData) return loadedWeek
                        val yearIds =
                            buildSet {
                                loadedWeek.yearId?.toIntOrNull()?.let(::add)
                                loadedWeek.days
                                    .orEmpty()
                                    .flatMap { it.lessons.orEmpty() }
                                    .mapNotNullTo(this) { it.group?.yearId }
                                if (isEmpty()) {
                                    viewModel.years
                                        .firstOrNull { year ->
                                            val from = parseDateOrNull(year.from) ?: return@firstOrNull false
                                            val to = parseDateOrNull(year.to) ?: return@firstOrNull false
                                            weekDate in from..to
                                        }?.id
                                        ?.let(::add)
                                }
                            }
                        viewModel.loadStudentGroups(yearIds)
                        val studentGroups = viewModel.studentGroupsByYear.toMap()
                        return withContext(Dispatchers.Default) { loadedWeek.withRelevantLessons(studentGroups) }
                    }

                    LaunchedEffect(weekDate, showAbsences, showOnlyRelevantData) {
                        timetableViewModel.yearsJob.join()
                        val loadedWeek = loadWeek()
                        if (!isCurrentPage) {
                            withTimeoutOrNull(if (currentPage > pagerState.currentPage) 150.milliseconds else 300.milliseconds) {
                                snapshotFlow { pagerState.targetPage == currentPage }.first { it }
                            }
                        }
                        snapshotFlow {
                            (isCurrentPage || !animatedVisibilityScope.transition.isRunning) && (!pagerState.isScrollInProgress || pagerState.targetPage == currentPage)
                        }.first { it }
                        week = loadedWeek
                        isLoading = false
                        if (week?.days?.all { it.lessons.isNullOrEmpty() } ?: true) isLoaded(false)
                    }
                    LaunchedEffect(weekDate, showAbsences, isCurrentPage) {
                        if (!showAbsences || !isCurrentPage || viewModel.isDemoAccount.value) return@LaunchedEffect
                        timetableViewModel.yearsJob.join()
                        viewModel.getJournalWeek(weekDate, getAbsences = true)
                    }
                    val cachedWeek = viewModel.journalWeeks.firstOrNull { it.first == weekDate.weekNr }?.second
                    LaunchedEffect(cachedWeek) {
                        if (!isLoading && cachedWeek != null) week = loadWeek()
                    }
                    var isRefreshLoading by remember { mutableStateOf(false) }
                    LaunchedEffect(refreshTick) {
                        val currentRefreshTick = refreshTick
                        if (currentRefreshTick != 0 && currentPage == pagerState.currentPage) {
                            if (timetableViewModel.userScrollEnabled && !lessonPopupShown.value) {
                                vibrator.enhancedVibrateN(EnhancedVibrations.SPIN)
                                isRefreshLoading = true
                                try {
                                    delay(1.seconds)
                                    viewModel.loadYears()
                                    loadWeek(false, showAbsences)?.let {
                                        week = it
                                        vibrator.enhancedVibrateN(EnhancedVibrations.QUICK_FALL)
                                    }
                                } finally {
                                    isRefreshLoading = false
                                    if (refreshTick == currentRefreshTick) {
                                        refreshTick = 0
                                    }
                                }
                            } else if (refreshTick == currentRefreshTick) {
                                refreshTick = 0
                            }
                        }
                    }
                    LaunchedEffect(isCurrentPage, isLoading, isRefreshLoading) {
                        if (isCurrentPage && !captureOnly) isCurrentWeekLoading = isLoading || isRefreshLoading
                    }
                    LaunchedEffect(week, isCurrentPage, isScreenExiting, lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
                        val displayedWeek = week ?: return@LaunchedEffect
                        if (captureOnly || !isCurrentPage || isScreenExiting || !lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) return@LaunchedEffect
                        val loadedAt = viewModel.journalWeekLoadedAt[displayedWeek.id] ?: return@LaunchedEffect
                        delay(2.5.seconds)
                        TimetableNotificationEngine.markSeen(displayedWeek.days.orEmpty(), loadedAt)
                    }
                    val hasNoLessons = week?.days.orEmpty().all { it.lessons.isNullOrEmpty() }
                    val pullToRefreshState = rememberPullToRefreshState()
                    PullToRefreshBox(
                        isRefreshing = isRefreshLoading,
                        onRefresh = { if (getPlatform() != Platform.DESKTOP) refreshTick++ },
                        state = pullToRefreshState,
                        indicator = {
                            if (timetableViewModel.userScrollEnabled && !lessonPopupShown.value) {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(verticalPadding),
                                ) {
                                    PullToRefreshDefaults.LoadingIndicator(
                                        modifier =
                                            Modifier
                                                .align(Alignment.TopCenter)
                                                .padding(top = topPadding)
                                                .consumeWindowInsets(PaddingValues(top = topPadding)),
                                        isRefreshing = isRefreshLoading,
                                        state = pullToRefreshState,
                                    )
                                }
                            }
                        },
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            item {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillParentMaxSize()
                                            .padding(if (captureOnly) PaddingValues() else verticalPadding),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    EnhancedAnimatedContent(
                                        targetState = isLoading || hasNoLessons,
                                        animationEnabled = !captureOnly,
                                        transitionSpec = {
                                            if (isCurrentPage) {
                                                (fadeIn(tween(220, delayMillis = 90)) + scaleIn(tween(220, delayMillis = 90), initialScale = 0.92f))
                                                    .togetherWith(fadeOut(tween(90)))
                                            } else {
                                                EnterTransition.None.togetherWith(ExitTransition.None).using(null)
                                            }
                                        },
                                    ) { targetState ->
                                        Box(Modifier.fillMaxSize()) {
                                            if (targetState) {
                                                EnhancedAnimatedContent(
                                                    targetState = isLoading,
                                                    animationEnabled = !captureOnly,
                                                    transitionSpec = {
                                                        if (isCurrentPage) {
                                                            (fadeIn(tween(220, delayMillis = 90)) + scaleIn(tween(220, delayMillis = 90), initialScale = 0.92f))
                                                                .togetherWith(fadeOut(tween(90)))
                                                        } else {
                                                            EnterTransition.None.togetherWith(ExitTransition.None).using(null)
                                                        }
                                                    },
                                                ) { isLoading ->
                                                    if (isLoading) {
                                                        Box(
                                                            modifier = Modifier.padding(contentPadding).fillMaxSize(),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            ContainedLoadingIndicator()
                                                        }
                                                    } else if (hasNoLessons) {
                                                        EmptyStateMessage(
                                                            title = stringResource(Res.string.timetable_no_lessons),
                                                            icon = MaterialSymbols.Rounded.Event_busy,
                                                            modifier =
                                                                Modifier.padding(contentPadding).consumeWindowInsets(contentPadding).then(
                                                                    if (getPlatform() ==
                                                                        Platform.IOS
                                                                    ) {
                                                                        Modifier
                                                                    } else {
                                                                        Modifier.imePadding()
                                                                    },
                                                                ),
                                                        )
                                                    }
                                                }
                                            } else {
                                                if (captureOnly) {
                                                    LaunchedEffect(Unit) {
                                                        repeat(2) { withFrameNanos {} }
                                                        isLoaded(true)
                                                    }
                                                }
                                                WeekScheduleView(
                                                    viewModel = viewModel,
                                                    week = week,
                                                    absences = allAbsences,
                                                    lessonPopupShown = lessonPopupShown,
                                                    isCurrentPage = isCurrentPage,
                                                    contentPadding = if (captureOnly) PaddingValues() else contentPadding,
                                                    modifier = Modifier.padding(horizontal = 6.dp),
                                                    enabled = timetableViewModel.userScrollEnabled,
                                                    captureOnly = captureOnly,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                var isPagerShown by remember { mutableStateOf(animatedVisibilityScope.transition.currentState != EnterExitState.PreEnter) }
                LaunchedEffect(Unit) {
                    withFrameNanos {}
                    isPagerShown = true
                }
                EnhancedContentBlur(
                    blurRadius = contentBlurRadius,
                    modifier = Modifier.hazeSource(viewModel.hazeBackgroundState, key = currentHazeSourceKey()).hazeSourceTopFade(),
                ) {
                    if (isPagerShown) {
                        HorizontalPager(
                            state = pagerState,
                            beyondViewportPageCount = if (animatedVisibilityScope.transition.currentState == EnterExitState.PreEnter) 0 else 1,
                            userScrollEnabled = timetableViewModel.userScrollEnabled && !lessonPopupShown.value,
                        ) { pageContent(it) }
                    }
                }
                topAppBarBackground(innerPadding.calculateTopPadding())

                SharedTransitionLayout(
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = -toolbarOffset)
                            .padding(verticalPadding)
                            .consumeWindowInsets(toolbarContentPadding)
                            .then(if (getPlatform() == Platform.IOS) Modifier else Modifier.imePadding()),
                ) {
                    val sharedContentState = rememberSharedContentState(key = "toolbar-card")

                    var backProgress by remember { mutableFloatStateOf(0f) }
                    var isBackInProgress by remember { mutableStateOf(false) }
                    @Suppress("DEPRECATION")
                    PredictiveBackHandler(enabled = timetableViewModel.toolbarState != 0) { progressFlow ->
                        try {
                            isBackInProgress = true

                            progressFlow.collect { event ->
                                backProgress = event.progress
                            }

                            scope.launch {
                                hideNativeDateTimePickers()
                                timetableViewModel.toolbarState = 0
                                timetableViewModel.contentBlurred = false
                                delay(250.milliseconds)
                                if (timetableViewModel.toolbarState == 0) timetableViewModel.userScrollEnabled = true
                                isBackInProgress = false
                                backProgress = 0f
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
                        if (isScreenExiting && timetableViewModel.toolbarState != 0) {
                            hideNativeDateTimePickers()
                            timetableViewModel.toolbarState = 0
                            timetableViewModel.contentBlurred = false
                            timetableViewModel.userScrollEnabled = true
                            isBackInProgress = false
                            backProgress = 0f
                        }
                    }

                    AnimatedContent(
                        targetState = timetableViewModel.toolbarState,
                        modifier = Modifier.padding(top = topPadding + 12.dp + toolbarOffset),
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
                                val toolbarIconTint by animateColorAsState(if (lessonPopupShown.value) hazeContentColor.copy(0.38f) else hazeContentColor)
                                val calendarContainerColor by animateColorAsState(if (lessonPopupShown.value) hazeContentColor.copy(0.12f) else colorScheme.primary.copy(0.5f))
                                val calendarIconTint by animateColorAsState(if (lessonPopupShown.value) hazeContentColor.copy(0.38f) else colorScheme.onPrimary)
                                Box(
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    HorizontalFloatingToolbar(
                                        expanded = true,
                                        modifier =
                                            Modifier
                                                .onGloballyPositioned {
                                                    timetableViewModel.toolbarPadding = with(density) { it.size.height.toDp() + 12.dp }
                                                }.enhancedSharedBounds(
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
                                                    scope.launch {
                                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                                    }
                                                },
                                                enabled = !lessonPopupShown.value,
                                                hapticEnabled = false,
                                                isExpressive = false,
                                            ) {
                                                Icon(
                                                    imageVector =
                                                        if (isApplePlatform()) {
                                                            MaterialSymbols.Rounded.Arrow_back_ios_new
                                                        } else {
                                                            MaterialSymbols.Rounded.Arrow_back
                                                        },
                                                    contentDescription = stringResource(Res.string.timetable_previous_week),
                                                    tint = toolbarIconTint,
                                                )
                                            }
                                            var showCaptureArea by remember { mutableStateOf(false) }
                                            if (showCaptureArea) {
                                                val captureController = rememberCaptureController()
                                                Box(Modifier.size(0.dp).graphicsLayer(alpha = 0f)) {
                                                    key(pagerState.currentPage) {
                                                        CompositionLocalProvider(LocalDensity provides Density(4f, 2f)) {
                                                            Column(Modifier.requiredSize(750.dp, 1000.dp).capturable(captureController).background(colorScheme.background)) {
                                                                Row(
                                                                    Modifier.padding(10.dp).align(Alignment.CenterHorizontally),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                ) {
                                                                    Image(imageResource(Res.drawable.logo), null, Modifier.size(40.dp))
                                                                    Text(
                                                                        text = "Beste-Noten-App",
                                                                        modifier = Modifier.padding(start = 10.dp),
                                                                        color = colorScheme.onSurface,
                                                                        fontFamily = FontFamilies.KeaniaOne,
                                                                        maxLines = 1,
                                                                    )
                                                                }
                                                                pageContent(pagerState.currentPage, true) { containsDays ->
                                                                    if (containsDays) {
                                                                        scope.launch {
                                                                            try {
                                                                                val monday =
                                                                                    timetableViewModel.startPageDate
                                                                                        .plus(pagerState.currentPage - (Int.MAX_VALUE / 2), DateTimeUnit.WEEK)
                                                                                        .let { it.minus(it.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY) }
                                                                                val formattedDate = monday.format(LocalDate.Format { byUnicodePattern("dd.MM.yyyy") })
                                                                                captureController.captureAsyncAndSaveOrShare(
                                                                                    getString(Res.string.timetable_export_file_name, formattedDate, monday),
                                                                                )
                                                                            } catch (e: CancellationException) {
                                                                                throw e
                                                                            } catch (e: Exception) {
                                                                                e.printStackTrace()
                                                                                viewModel.toaster.show(
                                                                                    Toast(
                                                                                        message = localizedText(Res.string.timetable_export_failed),
                                                                                        type = ToastType.Error,
                                                                                    ),
                                                                                )
                                                                            } finally {
                                                                                showCaptureArea = false
                                                                            }
                                                                        }
                                                                    } else {
                                                                        viewModel.toaster.show(
                                                                            Toast(
                                                                                message = localizedText(Res.string.timetable_no_lessons),
                                                                                type = ToastType.Warning,
                                                                            ),
                                                                        )
                                                                        showCaptureArea = false
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            EnhancedIconButton(
                                                onClick = { showCaptureArea = true },
                                                enabled = !lessonPopupShown.value,
                                            ) {
                                                Icon(
                                                    imageVector =
                                                        when (getPlatform()) {
                                                            Platform.ANDROID -> MaterialSymbols.Rounded.Share
                                                            Platform.IOS -> MaterialSymbols.Rounded.Ios_share
                                                            Platform.DESKTOP -> MaterialSymbols.Rounded.Save
                                                            Platform.WEB -> MaterialSymbols.Rounded.Download
                                                        },
                                                    contentDescription =
                                                        stringResource(
                                                            when (getPlatform()) {
                                                                Platform.ANDROID, Platform.IOS -> Res.string.timetable_share
                                                                Platform.DESKTOP -> Res.string.timetable_save
                                                                Platform.WEB -> Res.string.timetable_download
                                                            },
                                                        ),
                                                    tint = toolbarIconTint,
                                                )
                                            }
                                        },
                                        trailingContent = {
                                            EnhancedIconButton(
                                                onClick = { refreshTick++ },
                                                enabled = !lessonPopupShown.value,
                                                hapticEnabled = false,
                                            ) {
                                                Icon(
                                                    imageVector = MaterialSymbols.Rounded.Refresh,
                                                    contentDescription = stringResource(Res.string.timetable_refresh),
                                                    tint = toolbarIconTint,
                                                )
                                            }
                                            EnhancedIconButton(
                                                onClick = {
                                                    scope.launch {
                                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                                    }
                                                },
                                                enabled = !lessonPopupShown.value,
                                                hapticEnabled = false,
                                                isExpressive = false,
                                            ) {
                                                Icon(
                                                    imageVector =
                                                        if (isApplePlatform()) {
                                                            MaterialSymbols.Rounded.Arrow_forward_ios
                                                        } else {
                                                            MaterialSymbols.Rounded.Arrow_forward
                                                        },
                                                    contentDescription = stringResource(Res.string.timetable_next_week),
                                                    tint = toolbarIconTint,
                                                )
                                            }
                                        },
                                        collapsedShadowElevation = 0.dp,
                                        expandedShadowElevation = 0.dp,
                                    ) {
                                        EnhancedIconButton(
                                            onClick = {
                                                viewModel.loadNoSchoolDates()
                                                timetableViewModel.toolbarState = 1
                                                isBackInProgress = false
                                                backProgress = 0f
                                                timetableViewModel.userScrollEnabled = false
                                                timetableViewModel.contentBlurred = true
                                            },
                                            enabled = !lessonPopupShown.value,
                                            modifier = Modifier.width(64.dp),
                                            colors =
                                                IconButtonDefaults.filledIconButtonColors(
                                                    containerColor = calendarContainerColor,
                                                    disabledContainerColor = calendarContainerColor,
                                                ),
                                        ) {
                                            Icon(
                                                imageVector = MaterialSymbols.Rounded.Calendar_month,
                                                contentDescription = stringResource(Res.string.timetable_open_date_picker),
                                                tint = calendarIconTint,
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
                                                        spring(0.65f, Spring.StiffnessMediumLow)
                                                    },
                                                    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit),
                                                    renderInOverlayDuringTransition = !isScreenExiting,
                                                ).then(backHandlingModifier)
                                                .padding(horizontal = 12.dp)
                                                .sizeIn(maxWidth = 500.dp)
                                                .clip(RoundedCornerShape(28.dp))
                                                .verticalScroll(rememberScrollState())
                                                .then(
                                                    if (nativeComponentsEnabled) {
                                                        Modifier.enhancedHazeEffect(viewModel.hazeBackgroundState, colorScheme.primaryContainer)
                                                    } else {
                                                        Modifier
                                                    },
                                                ),
                                        colors = CardDefaults.cardColors(if (nativeComponentsEnabled) Color.Transparent else colorScheme.primaryContainer),
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.timetable_date_picker_title),
                                            modifier = Modifier.padding(15.dp).align(Alignment.CenterHorizontally),
                                            color = hazeContentColor,
                                            style = typography.headlineSmall,
                                        )
                                        val datePickerState =
                                            rememberDatePickerState(
                                                initialSelectedDateMillis =
                                                    timetableViewModel.startPageDate
                                                        .plus(pagerState.currentPage - (Int.MAX_VALUE / 2), DateTimeUnit.WEEK)
                                                        .atStartOfDayIn(TimeZone.UTC)
                                                        .toEpochMilliseconds(),
                                                selectableDates =
                                                    object : SelectableDates {
                                                        override fun isSelectableDate(utcTimeMillis: Long) = viewModel.isSelectableDate(utcTimeMillis)
                                                    },
                                            )
                                        AdaptiveDatePicker(
                                            selectedDateMillis = datePickerState.selectedDateMillis,
                                            onSelectedDateChanged = { datePickerState.selectedDateMillis = it },
                                            modifier = Modifier.requiredHeight(370.dp).widthIn(max = 400.dp).fillMaxWidth(),
                                            isSelectableDate = viewModel::isSelectableDate,
                                            isLoading = viewModel.isNoSchoolDatesLoading.value,
                                            visible = this@AnimatedContent.transition.targetState == EnterExitState.Visible,
                                        ) {
                                            DatePicker(
                                                state = datePickerState,
                                                modifier = Modifier.requiredHeight(420.dp).requiredWidth(400.dp).skipToLookaheadSize(),
                                                colors =
                                                    DatePickerDefaults.colors(
                                                        containerColor = colorScheme.primaryContainer,
                                                        headlineContentColor = colorScheme.onSurface,
                                                        weekdayContentColor = hazeContentColor,
                                                        navigationContentColor = colorScheme.onSurface,
                                                        yearContentColor = colorScheme.onSurface,
                                                        dividerColor = colorScheme.onSurface,
                                                    ),
                                                title = null,
                                                headline = {
                                                    EnhancedAnimatedContent(datePickerState.selectedDateMillis) { selectedDateMillis ->
                                                        ProvideTextStyle(LocalTextStyle.current.copy(fontSize = 22.sp)) {
                                                            DatePickerDefaults.DatePickerHeadline(
                                                                selectedDateMillis = selectedDateMillis,
                                                                displayMode = datePickerState.displayMode,
                                                                dateFormatter = remember { DatePickerDefaults.dateFormatter() },
                                                                modifier = Modifier.padding(PaddingValues(start = 24.dp, end = 12.dp, bottom = 12.dp)),
                                                                contentColor = colorScheme.onSurface,
                                                            )
                                                        }
                                                    }
                                                },
                                            )
                                        }
                                        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp).align(Alignment.End)) {
                                            EnhancedOutlinedButton(
                                                onClick = {
                                                    scope.launch {
                                                        hideNativeDateTimePickers()
                                                        timetableViewModel.toolbarState = 0
                                                        timetableViewModel.contentBlurred = false
                                                        delay(250.milliseconds)
                                                        if (timetableViewModel.toolbarState == 0) timetableViewModel.userScrollEnabled = true
                                                    }
                                                },
                                            ) {
                                                Text(stringResource(Res.string.action_cancel))
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            EnhancedButton(
                                                onClick = {
                                                    scope.launch {
                                                        hideNativeDateTimePickers()
                                                        timetableViewModel.toolbarState = 0
                                                        timetableViewModel.contentBlurred = false
                                                        val selectedDate =
                                                            Instant
                                                                .fromEpochMilliseconds(datePickerState.selectedDateMillis!!)
                                                                .toLocalDateTime(TimeZone.UTC)
                                                                .date
                                                        timetableViewModel.startPageDate = selectedDate
                                                        pagerState.scrollToPage(Int.MAX_VALUE / 2)
                                                        delay(250.milliseconds)
                                                        if (timetableViewModel.toolbarState == 0) timetableViewModel.userScrollEnabled = true
                                                    }
                                                },
                                                enabled = datePickerState.selectedDateMillis != null,
                                            ) {
                                                Text(stringResource(Res.string.timetable_date_picker_confirm))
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
