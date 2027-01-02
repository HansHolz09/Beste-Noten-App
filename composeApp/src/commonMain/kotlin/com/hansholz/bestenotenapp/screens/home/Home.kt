package com.hansholz.bestenotenapp.screens.home

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes.Companion.ClamShell
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ExperimentalComposeApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.home_abitur_hint
import bestenotenapp.composeapp.generated.resources.home_abitur_points
import bestenotenapp.composeapp.generated.resources.home_abitur_title
import bestenotenapp.composeapp.generated.resources.home_account_hint
import bestenotenapp.composeapp.generated.resources.home_account_hint_neutral
import bestenotenapp.composeapp.generated.resources.home_account_title
import bestenotenapp.composeapp.generated.resources.home_beste_schule_down
import bestenotenapp.composeapp.generated.resources.home_grade_type_and_date
import bestenotenapp.composeapp.generated.resources.home_grades_hint
import bestenotenapp.composeapp.generated.resources.home_grades_hint_neutral
import bestenotenapp.composeapp.generated.resources.home_grades_refresh
import bestenotenapp.composeapp.generated.resources.home_menu
import bestenotenapp.composeapp.generated.resources.home_not_reachable
import bestenotenapp.composeapp.generated.resources.home_stats_hint
import bestenotenapp.composeapp.generated.resources.home_stats_progress
import bestenotenapp.composeapp.generated.resources.home_stats_progress_neutral
import bestenotenapp.composeapp.generated.resources.home_stats_refresh
import bestenotenapp.composeapp.generated.resources.home_stats_title
import bestenotenapp.composeapp.generated.resources.home_status_dismiss
import bestenotenapp.composeapp.generated.resources.home_status_learn_more
import bestenotenapp.composeapp.generated.resources.home_subjects_and_teachers_hint
import bestenotenapp.composeapp.generated.resources.home_switch_to_current_year
import bestenotenapp.composeapp.generated.resources.home_times_hint
import bestenotenapp.composeapp.generated.resources.home_times_hint_neutral
import bestenotenapp.composeapp.generated.resources.home_times_title
import bestenotenapp.composeapp.generated.resources.home_timetable_hint
import bestenotenapp.composeapp.generated.resources.home_timetable_hint_neutral
import bestenotenapp.composeapp.generated.resources.home_timetable_no_description
import bestenotenapp.composeapp.generated.resources.home_timetable_no_note_description
import bestenotenapp.composeapp.generated.resources.home_timetable_refresh
import bestenotenapp.composeapp.generated.resources.home_timetable_substitution_plan
import bestenotenapp.composeapp.generated.resources.home_website_absences
import bestenotenapp.composeapp.generated.resources.home_website_announcements
import bestenotenapp.composeapp.generated.resources.home_website_class_register
import bestenotenapp.composeapp.generated.resources.home_website_entries
import bestenotenapp.composeapp.generated.resources.home_website_grades
import bestenotenapp.composeapp.generated.resources.home_website_hint
import bestenotenapp.composeapp.generated.resources.home_website_timetable
import bestenotenapp.composeapp.generated.resources.home_year_choose
import bestenotenapp.composeapp.generated.resources.home_year_selected
import bestenotenapp.composeapp.generated.resources.login_choose_student_title
import bestenotenapp.composeapp.generated.resources.nav_grades
import bestenotenapp.composeapp.generated.resources.nav_home
import bestenotenapp.composeapp.generated.resources.nav_subjects_and_teachers
import bestenotenapp.composeapp.generated.resources.nav_timetable
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Abc
import com.composables.icons.materialsymbols.rounded.Account_circle
import com.composables.icons.materialsymbols.rounded.Alternate_email
import com.composables.icons.materialsymbols.rounded.Apartment
import com.composables.icons.materialsymbols.rounded.Architecture
import com.composables.icons.materialsymbols.rounded.Calculate
import com.composables.icons.materialsymbols.rounded.Calendar_clock
import com.composables.icons.materialsymbols.rounded.Campaign
import com.composables.icons.materialsymbols.rounded.Celebration
import com.composables.icons.materialsymbols.rounded.Clock_loader_80
import com.composables.icons.materialsymbols.rounded.Close
import com.composables.icons.materialsymbols.rounded.Date_range
import com.composables.icons.materialsymbols.rounded.Demography
import com.composables.icons.materialsymbols.rounded.Electric_bolt
import com.composables.icons.materialsymbols.rounded.Emoji_events
import com.composables.icons.materialsymbols.rounded.Event_busy
import com.composables.icons.materialsymbols.rounded.Experiment
import com.composables.icons.materialsymbols.rounded.Face
import com.composables.icons.materialsymbols.rounded.Face_2
import com.composables.icons.materialsymbols.rounded.Face_3
import com.composables.icons.materialsymbols.rounded.Face_4
import com.composables.icons.materialsymbols.rounded.Face_5
import com.composables.icons.materialsymbols.rounded.Face_6
import com.composables.icons.materialsymbols.rounded.Format_list_bulleted
import com.composables.icons.materialsymbols.rounded.Format_list_numbered
import com.composables.icons.materialsymbols.rounded.Globe
import com.composables.icons.materialsymbols.rounded.Health_cross
import com.composables.icons.materialsymbols.rounded.History_edu
import com.composables.icons.materialsymbols.rounded.History_toggle_off
import com.composables.icons.materialsymbols.rounded.Hourglass
import com.composables.icons.materialsymbols.rounded.Info
import com.composables.icons.materialsymbols.rounded.Insights
import com.composables.icons.materialsymbols.rounded.Labs
import com.composables.icons.materialsymbols.rounded.Language
import com.composables.icons.materialsymbols.rounded.Link
import com.composables.icons.materialsymbols.rounded.Location_on
import com.composables.icons.materialsymbols.rounded.Menu
import com.composables.icons.materialsymbols.rounded.Menu_book
import com.composables.icons.materialsymbols.rounded.Military_tech
import com.composables.icons.materialsymbols.rounded.News
import com.composables.icons.materialsymbols.rounded.Open_in_browser
import com.composables.icons.materialsymbols.rounded.Public
import com.composables.icons.materialsymbols.rounded.Refresh
import com.composables.icons.materialsymbols.rounded.Schedule
import com.composables.icons.materialsymbols.rounded.School
import com.composables.icons.materialsymbols.rounded.Sick
import com.composables.icons.materialsymbols.rounded.Signature
import com.composables.icons.materialsymbols.rounded.Sports
import com.composables.icons.materialsymbols.rounded.Sports_and_outdoors
import com.composables.icons.materialsymbols.rounded.Stars
import com.composables.icons.materialsymbols.rounded.Sticky_note_2
import com.composables.icons.materialsymbols.rounded.Timelapse
import com.composables.icons.materialsymbols.rounded.Trending_up
import com.composables.icons.materialsymbols.rounded.Workspace_premium
import com.hansholz.bestenotenapp.api.models.GradeCollection
import com.hansholz.bestenotenapp.components.AdaptiveTopBarAction
import com.hansholz.bestenotenapp.components.GradeValueBox
import com.hansholz.bestenotenapp.components.InsetAwareBringIntoViewSpec
import com.hansholz.bestenotenapp.components.MasonryItem
import com.hansholz.bestenotenapp.components.MasonryLanePolicy
import com.hansholz.bestenotenapp.components.ScatterConfig
import com.hansholz.bestenotenapp.components.ScatterItem
import com.hansholz.bestenotenapp.components.StableAdaptiveMasonry
import com.hansholz.bestenotenapp.components.TopAppBarScaffold
import com.hansholz.bestenotenapp.components.TwoToneLinearWavyProgressIndicator
import com.hansholz.bestenotenapp.components.UpdateOnNewDay
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedContent
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedOutlinedButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.enhancedSharedBounds
import com.hansholz.bestenotenapp.components.enhanced.enhancedSharedElement
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrateN
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.hazeSourceTopFade
import com.hansholz.bestenotenapp.components.scatteredIconBackground
import com.hansholz.bestenotenapp.homework.HomeworkEntry
import com.hansholz.bestenotenapp.homework.displayTitle
import com.hansholz.bestenotenapp.main.LocalAbiConfig
import com.hansholz.bestenotenapp.main.LocalAbiturEnabled
import com.hansholz.bestenotenapp.main.LocalBackgroundEnabled
import com.hansholz.bestenotenapp.main.LocalGradeWeightings
import com.hansholz.bestenotenapp.main.LocalHomeCardOrder
import com.hansholz.bestenotenapp.main.LocalHomeworkEnabled
import com.hansholz.bestenotenapp.main.LocalMergeSchoolDayLessons
import com.hansholz.bestenotenapp.main.LocalNativeBottomBarPadding
import com.hansholz.bestenotenapp.main.LocalNewestGradesCount
import com.hansholz.bestenotenapp.main.LocalShowAbiturCard
import com.hansholz.bestenotenapp.main.LocalShowCurrentLesson
import com.hansholz.bestenotenapp.main.LocalShowGreetings
import com.hansholz.bestenotenapp.main.LocalShowNewestGrades
import com.hansholz.bestenotenapp.main.LocalShowNotes
import com.hansholz.bestenotenapp.main.LocalShowOnlyRelevantData
import com.hansholz.bestenotenapp.main.LocalShowUsageHints
import com.hansholz.bestenotenapp.main.LocalShowWebsiteShortcuts
import com.hansholz.bestenotenapp.main.LocalShowYearProgress
import com.hansholz.bestenotenapp.main.LocalTimetableBlockViewEnabled
import com.hansholz.bestenotenapp.main.LocalVerticalBarInsetReduction
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.navigation.Fragment
import com.hansholz.bestenotenapp.notifications.TimetableNotificationEngine
import com.hansholz.bestenotenapp.reviews.ReviewAfterDismiss
import com.hansholz.bestenotenapp.screens.grades.abitur.evaluateAbi
import com.hansholz.bestenotenapp.screens.grades.abitur.formatTenths
import com.hansholz.bestenotenapp.screens.grades.abitur.hasSecondaryTwo
import com.hansholz.bestenotenapp.screens.login.ChooseStudentDialog
import com.hansholz.bestenotenapp.screens.website.BesteSchuleWebsite
import com.hansholz.bestenotenapp.screens.website.isBesteSchuleWebViewSupported
import com.hansholz.bestenotenapp.theme.FontFamilies
import com.hansholz.bestenotenapp.theme.LocalAnimationsEnabled
import com.hansholz.bestenotenapp.theme.LocalThemeIsDark
import com.hansholz.bestenotenapp.utils.LocalFormats
import com.hansholz.bestenotenapp.utils.SchoolDayEntry
import com.hansholz.bestenotenapp.utils.SimpleTime
import com.hansholz.bestenotenapp.utils.createSchoolDayEntries
import com.hansholz.bestenotenapp.utils.formateDate
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.parseMarkdown
import com.hansholz.bestenotenapp.utils.rememberCurrentSimpleTime
import com.hansholz.bestenotenapp.utils.resolve
import com.hansholz.bestenotenapp.utils.schoolYearProgress
import com.hansholz.bestenotenapp.utils.shortSubjectName
import com.hansholz.bestenotenapp.utils.withRelevantLessons
import com.pushpal.jetlime.EventPointType
import com.pushpal.jetlime.EventPosition
import com.pushpal.jetlime.JetLimeDefaults
import com.pushpal.jetlime.JetLimeEventDefaults
import com.pushpal.jetlime.JetLimeExtendedEvent
import com.pushpal.jetlime.LocalJetLimeStyle
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class, FlowPreview::class)
@Composable
fun Home(
    viewModel: ViewModel,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    closingCard: String?,
    viewModelStoreOwner: ViewModelStoreOwner,
    contentAlpha: () -> Float,
    onNavigateToScreen: (Fragment) -> Unit,
    onSwitchStudent: (String) -> Unit,
) {
    with(sharedTransitionScope) {
        val homeViewModel = viewModel(viewModelStoreOwner) { HomeViewModel(viewModel) }

        val students =
            viewModel.user.value
                ?.students
                .orEmpty()
        var showStudentDialog by remember { mutableStateOf(false) }

        ReviewAfterDismiss(
            visible = homeViewModel.isStatsDialogShown || homeViewModel.isTimesDialogShown || homeViewModel.isAccountSchoolDialogShown,
            ready =
                !homeViewModel.isYearSelectionDialogShown && !homeViewModel.isGradesLoading &&
                    !homeViewModel.isTimetableLoading && !homeViewModel.isStatsLoading &&
                    (!homeViewModel.isStatsDialogShown || !homeViewModel.isStatsDialogLoading) &&
                    (!homeViewModel.isTimesDialogShown || !homeViewModel.isTimesDialogLoading),
        )

        val scope = rememberCoroutineScope()
        val vibrator = rememberEnhancedVibrator()
        val formats = LocalFormats.current
        val layoutDirection = LocalLayoutDirection.current
        val isDark = LocalThemeIsDark.current
        val isCompactWindow =
            !currentWindowAdaptiveInfoV2()
                .windowSizeClass
                .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

        val backgroundAlpha = animateFloatAsState(if (LocalBackgroundEnabled.current.value) 0.2f else 0f, tween(750))

        val animationsEnabled by LocalAnimationsEnabled.current
        val showGreetings by LocalShowGreetings.current
        val showNewestGrades by LocalShowNewestGrades.current
        val newestGradesCount by LocalNewestGradesCount.current
        val showCurrentLesson by LocalShowCurrentLesson.current
        val mergeSchoolDayLessons by LocalMergeSchoolDayLessons.current
        val timetableBlockViewEnabled by LocalTimetableBlockViewEnabled.current
        val showNotes by LocalShowNotes.current
        val showOnlyRelevantData by LocalShowOnlyRelevantData.current
        val showYearProgress by LocalShowYearProgress.current
        val showUsageHints by LocalShowUsageHints.current
        val homeworkEnabled by LocalHomeworkEnabled.current
        val showWebsiteShortcuts by LocalShowWebsiteShortcuts.current
        val abiturEnabled by LocalAbiturEnabled.current
        val showAbiturCard by LocalShowAbiturCard.current
        val abiConfig by LocalAbiConfig.current
        val gradeWeightings by LocalGradeWeightings.current
        val roundHalfYears = abiturEnabled && abiConfig.roundHalfYears
        val homeCardOrder by LocalHomeCardOrder.current
        val homeworkRevision = viewModel.homeworkRevision.intValue
        var homework by remember(homeViewModel) { mutableStateOf(emptyList<HomeworkEntry>()) }

        val timetableYearIds by remember { derivedStateOf { homeViewModel.timetableYearIds(viewModel) } }
        LaunchedEffect(homeViewModel, showOnlyRelevantData, showGreetings, timetableYearIds) {
            if (showOnlyRelevantData || showGreetings) viewModel.loadStudentGroups(timetableYearIds)
        }

        LaunchedEffect(homeViewModel, viewModel.currentJournalDay.value?.date, homeworkEnabled, homeworkRevision) {
            homework =
                if (homeworkEnabled) {
                    viewModel.currentJournalDay.value
                        ?.date
                        ?.let(::parseDateOrNull)
                        ?.let { viewModel.getHomeworkForDate(it) }
                        .orEmpty()
                } else {
                    emptyList()
                }
        }

        val newestGrades by remember(newestGradesCount) {
            derivedStateOf {
                viewModel
                    .gradeCollections
                    .asSequence()
                    .filter { !it.grades.isNullOrEmpty() }
                    .distinctBy { it.id }
                    .sortedWith(compareByDescending<GradeCollection> { it.givenAt }.thenBy { it.name })
                    .take(newestGradesCount)
                    .toList()
            }
        }

        if (abiturEnabled && (showAbiturCard || homeViewModel.isAbiturLoaded) && hasSecondaryTwo(viewModel)) {
            LaunchedEffect(homeViewModel, homeViewModel.isAbiturLoading, abiConfig, gradeWeightings) {
                if (homeViewModel.isAbiturLoading) return@LaunchedEffect
                snapshotFlow { viewModel.gradeCollections.toList() to viewModel.years.toList() }.collectLatest {
                    homeViewModel.abi = evaluateAbi(viewModel, abiConfig, gradeWeightings, withTargets = showGreetings)
                }
            }
        }

        var greetingClicks by remember { mutableIntStateOf(0) }
        if (showGreetings) {
            val time by rememberCurrentSimpleTime()
            LaunchedEffect(homeViewModel, time, formats, gradeWeightings, roundHalfYears, showOnlyRelevantData, homeworkEnabled, homeworkRevision) {
                snapshotFlow {
                    listOf(
                        viewModel.user.value,
                        viewModel.cachedUser.value,
                        viewModel.level.value,
                        viewModel.studentGroupsByYear.toMap(),
                        viewModel.isUsingOfflineCache.value,
                        homeViewModel.isGradesLoading,
                        homeViewModel.isTimetableLoading,
                        homeViewModel.isStatsLoading,
                        homeViewModel.isAbiturLoading,
                        homeViewModel.isGreetingDataLoading,
                        homeViewModel.abi,
                    )
                }.collectLatest {
                    homeViewModel.updateGreeting(viewModel, gradeWeightings, roundHalfYears, showOnlyRelevantData, homeworkEnabled)
                }
            }
        }

        key(homeViewModel) {
            UpdateOnNewDay {
                homeViewModel.refreshGrades(viewModel)
                homeViewModel.refreshTimetable(viewModel)
                homeViewModel.refreshStats(viewModel)
                if (!homeViewModel.isStatsDialogShown) {
                    viewModel.dayStudentCount.value = null
                    viewModel.lessonStudentCount.value = null
                    viewModel.lessonStudentBySlot.clear()
                    viewModel.currentDayStudentCount.value = null
                    viewModel.currentLessonStudentCount.value = null
                    viewModel.currentLessonStudentBySlot.clear()
                }
            }
        }

        TopAppBarScaffold(
            title = stringResource(Res.string.nav_home),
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
            actions = {
                if (students.size > 1) {
                    val student = students.firstOrNull { it.id.toString() == viewModel.studentId.value }
                    val name = student?.forename?.takeIf { it.isNotBlank() } ?: student?.name ?: stringResource(Res.string.login_choose_student_title)
                    val limit =
                        when {
                            !isCompactWindow -> 12
                            viewModel.isUsingOfflineCache.value -> 5
                            else -> 9
                        }
                    AdaptiveTopBarAction(
                        text = if (name.length > limit) name.take(limit - 1) + "…" else name,
                        description = stringResource(Res.string.login_choose_student_title),
                        onClick = { showStudentDialog = true },
                        animatedVisibilityScope = animatedVisibilityScope,
                    )
                }
            },
            sideMenuExpanded = viewModel.mediumExpandedDrawerState.value.isOpen,
            hazeState = viewModel.hazeBackgroundState1,
        ) { innerPadding, topAppBarBackground ->
            val masonryScrollState = key(homeViewModel) { rememberScrollState() }
            val masonryState = remember(homeViewModel) { homeViewModel.masonryState.also { it.deferItems(closingCard) } }
            LaunchedEffect(masonryState) { masonryState.composePendingItems((listOfNotNull(closingCard) + homeCardOrder).distinct()) }
            val isLoading = homeViewModel.isGradesLoading || homeViewModel.isTimetableLoading || homeViewModel.isStatsLoading || homeViewModel.isAbiturLoading
            LaunchedEffect(masonryState, isLoading) {
                if (!isLoading) {
                    snapshotFlow { masonryState.itemHeights }
                        .debounce(350.milliseconds)
                        .first { it.isNotEmpty() }
                    masonryState.rebalance(
                        fixedKeys = setOf("site-status", "greeting-text"),
                        preferredKeys = setOf("grades-card", "timetable-card"),
                    )
                }
            }
            val density = LocalDensity.current
            val topInset = innerPadding.calculateTopPadding()
            val bottomInset = innerPadding.calculateBottomPadding()
            val masonryContentPadding =
                PaddingValues(
                    top = topInset,
                    bottom = if (LocalNativeBottomBarPadding.current != null) (bottomInset - 10.dp).coerceAtLeast(0.dp) else bottomInset,
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    end = (if (LocalVerticalBarInsetReduction.current != null) innerPadding else WindowInsets.displayCutout.asPaddingValues()).calculateEndPadding(layoutDirection),
                )
            val bringIntoViewSpec =
                remember(topInset, bottomInset, density) {
                    with(density) {
                        InsetAwareBringIntoViewSpec(
                            topInsetPx = topInset.toPx(),
                            bottomInsetPx = bottomInset.toPx(),
                        )
                    }
                }

            CompositionLocalProvider(LocalBringIntoViewSpec provides bringIntoViewSpec) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .hazeSource(viewModel.hazeBackgroundState1)
                            .hazeSourceTopFade()
                            .graphicsLayer { alpha = contentAlpha() }
                            .verticalScroll(masonryScrollState)
                            .padding(masonryContentPadding),
                ) {
                    StableAdaptiveMasonry(
                        minColumnWidth = 400.dp,
                        state = masonryState,
                        lanePolicy = MasonryLanePolicy.StableBalanced,
                        modifier = Modifier.fillMaxWidth(),
                        order = { listOf("site-status", "switch-to-current-year", "greeting-text") + homeCardOrder + "year-selection" },
                        scrollState = masonryScrollState,
                        scrollPadding = masonryContentPadding,
                        animateItems = animationsEnabled,
                    ) {
                        MasonryItem("site-status") {
                            val uriHandler = LocalUriHandler.current
                            EnhancedAnimatedVisibility(
                                visible = homeViewModel.isSiteStatusShown,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                val url = homeViewModel.siteStatus?.messageUrl?.takeIf { it.isNotBlank() }
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp)
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(colorScheme.primaryContainer.copy(0.7f))
                                            .border(BorderStroke(2.dp, colorScheme.primary), RoundedCornerShape(24.dp))
                                            .clickable(enabled = url != null) {
                                                vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                                url?.let(uriHandler::openUri)
                                            }.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = MaterialSymbols.Rounded.Info,
                                        contentDescription = null,
                                        tint = colorScheme.onPrimaryContainer,
                                    )
                                    Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                                        Text(
                                            text = homeViewModel.siteStatus?.messageText.orEmpty(),
                                            color = colorScheme.onPrimaryContainer,
                                            style = typography.bodyLarge,
                                        )
                                        if (url != null) {
                                            Text(
                                                text = stringResource(Res.string.home_status_learn_more),
                                                color = colorScheme.onPrimaryContainer.copy(0.7f),
                                                style = typography.labelMedium,
                                            )
                                        }
                                    }
                                    EnhancedIconButton(
                                        onClick = { homeViewModel.dismissSiteStatus(viewModel) },
                                    ) {
                                        Icon(
                                            imageVector = MaterialSymbols.Rounded.Close,
                                            contentDescription = stringResource(Res.string.home_status_dismiss),
                                            tint = colorScheme.onPrimaryContainer,
                                        )
                                    }
                                }
                            }
                        }
                        MasonryItem("switch-to-current-year") {
                            EnhancedAnimatedVisibility(
                                visible =
                                    viewModel.canWrite && viewModel.user.value
                                        ?.config
                                        ?.yearId != null,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    EnhancedOutlinedButton(
                                        onClick = {
                                            viewModel.viewModelScope.launch {
                                                if (!viewModel.changeCurrentYear()) return@launch
                                                homeViewModel.refreshGrades(viewModel)
                                                homeViewModel.refreshTimetable(viewModel)
                                                homeViewModel.refreshStats(viewModel)
                                            }
                                        },
                                    ) {
                                        Text(stringResource(Res.string.home_switch_to_current_year))
                                    }
                                }
                            }
                        }
                        if (showGreetings) {
                            MasonryItem("greeting-text") {
                                EnhancedAnimatedContent(viewModel.isBesteSchuleNotReachable.value to viewModel.isBesteSchuleDown.value) { [notReachable, besteSchuleDown] ->
                                    if (notReachable) {
                                        Text(
                                            text = stringResource(Res.string.home_not_reachable),
                                            modifier = Modifier.padding(20.dp),
                                            textAlign = TextAlign.Center,
                                            style = typography.bodyLarge,
                                        )
                                    } else if (besteSchuleDown) {
                                        Text(
                                            text = stringResource(Res.string.home_beste_schule_down),
                                            modifier = Modifier.padding(20.dp),
                                            textAlign = TextAlign.Center,
                                            style = typography.bodyLarge,
                                        )
                                    } else {
                                        EnhancedAnimatedContent(greetingClicks to homeViewModel.greeting, contentKey = { it.first }) { [_, lines] ->
                                            Column(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .padding(20.dp)
                                                        .clickable(
                                                            interactionSource = null,
                                                            indication = null,
                                                            enabled = !viewModel.isBesteSchuleNotReachable.value,
                                                        ) {
                                                            scope.launch {
                                                                homeViewModel.updateGreeting(
                                                                    viewModel = viewModel,
                                                                    gradeWeightings = gradeWeightings,
                                                                    roundHalfYears = roundHalfYears,
                                                                    showOnlyRelevantData = showOnlyRelevantData,
                                                                    homeworkEnabled = homeworkEnabled,
                                                                    isNew = true,
                                                                )
                                                                greetingClicks++
                                                            }
                                                            vibrator.enhancedVibrateN(EnhancedVibrations.SPIN)
                                                        },
                                            ) {
                                                listOf(true, false).forEach { isHello ->
                                                    EnhancedAnimatedContent(
                                                        targetState = lines.find { it.isHello == isHello },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        transitionSpec = { fadeIn(tween(220, delayMillis = 90)) togetherWith fadeOut(tween(90)) },
                                                        contentKey = { line -> line?.let { it.key to it.id } },
                                                    ) { line ->
                                                        if (line != null) {
                                                            Text(
                                                                text = if (!isHello && lines.size > 1) "\n${line.text}" else line.text,
                                                                modifier = Modifier.fillMaxWidth(),
                                                                textAlign = TextAlign.Center,
                                                                fontFamily = FontFamilies.Schoolbell,
                                                                style = typography.titleLarge,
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
                        HomeCard("grades-card", masonryState, masonryScrollState, masonryContentPadding) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(colorScheme.surfaceContainerHighest.copy(0.7f))
                                    .scatteredIconBackground(
                                        items =
                                            remember {
                                                listOf(
                                                    ScatterItem.TextItem("1+"),
                                                    ScatterItem.TextItem("1"),
                                                    ScatterItem.TextItem("1-"),
                                                    ScatterItem.TextItem("2"),
                                                    ScatterItem.TextItem("3+"),
                                                    ScatterItem.TextItem("4-"),
                                                    ScatterItem.TextItem("5"),
                                                    ScatterItem.TextItem("6"),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.School),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.School),
                                                )
                                            },
                                        alpha = backgroundAlpha.value,
                                    ).border(BorderStroke(2.dp, colorScheme.outline), RoundedCornerShape(24.dp))
                                    .clickable {
                                        scope.launch {
                                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                            bringIntoView()
                                            viewModel.gradesSharedKey.value = "grades-card"
                                            onNavigateToScreen(Fragment.Grades)
                                        }
                                    }.enhancedSharedBounds(
                                        sharedTransitionScope = sharedTransitionScope,
                                        sharedContentState = rememberSharedContentState(key = "grades-card"),
                                        animatedVisibilityScope = animatedVisibilityScope,
                                    ),
                            ) {
                                Column(
                                    Modifier
                                        .fillMaxWidth(),
                                ) {
                                    Box(Modifier.fillMaxWidth().padding(10.dp).padding(top = 10.dp)) {
                                        Text(
                                            text = stringResource(Res.string.nav_grades),
                                            modifier =
                                                Modifier
                                                    .align(Alignment.Center)
                                                    .enhancedSharedElement(
                                                        sharedTransitionScope = sharedTransitionScope,
                                                        sharedContentState = rememberSharedContentState(key = "grades-title"),
                                                        animatedVisibilityScope = animatedVisibilityScope,
                                                    ).skipToLookaheadSize(),
                                            style = typography.headlineSmall,
                                        )
                                        EnhancedIconButton(
                                            onClick = {
                                                homeViewModel.refreshGrades(viewModel)
                                            },
                                            modifier = Modifier.align(Alignment.CenterEnd),
                                            enabled = !homeViewModel.isGradesLoading && showNewestGrades && masonryState.draggedKey == null,
                                        ) {
                                            this@Column.EnhancedAnimatedVisibility(
                                                visible = !homeViewModel.isGradesLoading && showNewestGrades && masonryState.draggedKey == null,
                                                enter = scaleIn(),
                                                exit = scaleOut(),
                                            ) {
                                                Icon(
                                                    imageVector = MaterialSymbols.Rounded.Refresh,
                                                    contentDescription = stringResource(Res.string.home_grades_refresh),
                                                )
                                            }
                                        }
                                    }
                                    EnhancedAnimatedVisibility(masonryState.draggedKey == null) {
                                        Column(Modifier.fillMaxWidth()) {
                                            if (showNewestGrades) {
                                                EnhancedAnimatedContent(homeViewModel.isGradesLoading) { targetState ->
                                                    if (targetState) {
                                                        Box(Modifier.fillMaxWidth().sizeIn(minHeight = 100.dp)) {
                                                            ContainedLoadingIndicator(Modifier.align(Alignment.Center))
                                                        }
                                                    } else {
                                                        Column {
                                                            newestGrades.forEach {
                                                                ListItem(
                                                                    supportingContent = {
                                                                        Column {
                                                                            Text(stringResource(Res.string.home_grade_type_and_date, it.type, formateDate(it.givenAt)))
                                                                        }
                                                                    },
                                                                    leadingContent = {
                                                                        GradeValueBox(it.grades?.getOrNull(0)?.value, viewModel.levelFor(it))
                                                                    },
                                                                    colors = ListItemDefaults.colors(Color.Transparent),
                                                                ) {
                                                                    Text(listOfNotNull(it.subject?.let(::shortSubjectName), it.name).joinToString(": "))
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            if (showUsageHints) {
                                                Text(
                                                    text = stringResource(if (showGreetings) Res.string.home_grades_hint else Res.string.home_grades_hint_neutral),
                                                    modifier = Modifier.padding(10.dp).align(Alignment.CenterHorizontally),
                                                    textAlign = TextAlign.Center,
                                                )
                                            } else {
                                                Spacer(Modifier.height(10.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (showAbiturCard && abiturEnabled && hasSecondaryTwo(viewModel)) {
                            HomeCard("abitur-card", masonryState, masonryScrollState, masonryContentPadding) {
                                val abiTotal = homeViewModel.abi?.result?.total
                                val animatedAbiTotal by animateIntAsState(abiTotal ?: 0)
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(colorScheme.surfaceContainerHighest.copy(0.7f))
                                        .scatteredIconBackground(
                                            items =
                                                remember(formats) {
                                                    listOf("1.0", "1.3", "1.7", "2.0", "2.4", "15", "14", "13", "12", "11", "900", "823", "P1", "P4", "LK", "Q2")
                                                        .map { ScatterItem.TextItem(formats.decimal(it)) } +
                                                        listOf(
                                                            MaterialSymbols.Rounded.Workspace_premium,
                                                            MaterialSymbols.Rounded.School,
                                                            MaterialSymbols.Rounded.Emoji_events,
                                                            MaterialSymbols.Rounded.Celebration,
                                                            MaterialSymbols.Rounded.History_edu,
                                                            MaterialSymbols.Rounded.Military_tech,
                                                            MaterialSymbols.Rounded.Trending_up,
                                                            MaterialSymbols.Rounded.Stars,
                                                        ).map { ScatterItem.IconItem(it) }
                                                },
                                            alpha = backgroundAlpha.value,
                                        ).border(BorderStroke(2.dp, colorScheme.outline), RoundedCornerShape(24.dp))
                                        .clickable {
                                            scope.launch {
                                                vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                                bringIntoView()
                                                viewModel.gradesSharedKey.value = "abitur-card"
                                                viewModel.openAbiturTab.value = true
                                                onNavigateToScreen(Fragment.Grades)
                                            }
                                        }.enhancedSharedBounds(
                                            sharedTransitionScope = sharedTransitionScope,
                                            sharedContentState = rememberSharedContentState(key = "abitur-card"),
                                            animatedVisibilityScope = animatedVisibilityScope,
                                        ),
                                ) {
                                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(Modifier.fillMaxWidth().padding(10.dp).padding(top = 10.dp)) {
                                            Text(
                                                text = stringResource(Res.string.home_abitur_title),
                                                modifier = Modifier.align(Alignment.Center),
                                                fontFamily = FontFamilies.KeaniaOne,
                                                style = typography.headlineSmall,
                                            )
                                            EnhancedIconButton(
                                                onClick = {},
                                                modifier = Modifier.clearAndSetSemantics {},
                                                enabled = false,
                                            ) {}
                                        }
                                        EnhancedAnimatedVisibility(masonryState.draggedKey == null) {
                                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                                EnhancedAnimatedContent(homeViewModel.abi?.result?.tenths, contentAlignment = Alignment.Center) { tenths ->
                                                    Text(
                                                        text = tenths?.let { formatTenths(it, formats) } ?: "-",
                                                        fontFamily = FontFamilies.Sniglet,
                                                        fontSize = 48.sp,
                                                        color = colorScheme.primary,
                                                    )
                                                }
                                                Text(stringResource(Res.string.home_abitur_points, animatedAbiTotal), Modifier.padding(bottom = 10.dp))
                                                if (showUsageHints) {
                                                    Text(
                                                        text = stringResource(Res.string.home_abitur_hint),
                                                        modifier = Modifier.padding(10.dp),
                                                        textAlign = TextAlign.Center,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        HomeCard("timetable-card", masonryState, masonryScrollState, masonryContentPadding) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(colorScheme.surfaceContainerHighest.copy(0.7f))
                                    .scatteredIconBackground(
                                        items =
                                            remember {
                                                listOf(
                                                    ScatterItem.TextItem("Ast"),
                                                    ScatterItem.TextItem("Bio"),
                                                    ScatterItem.TextItem("Ch"),
                                                    ScatterItem.TextItem("De"),
                                                    ScatterItem.TextItem("Eng"),
                                                    ScatterItem.TextItem("Eth"),
                                                    ScatterItem.TextItem("Geo"),
                                                    ScatterItem.TextItem("Ge"),
                                                    ScatterItem.TextItem("Inf"),
                                                    ScatterItem.TextItem("Ku"),
                                                    ScatterItem.TextItem("Ma"),
                                                    ScatterItem.TextItem("Mu"),
                                                    ScatterItem.TextItem("Ph"),
                                                    ScatterItem.TextItem("Spo"),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Date_range),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Date_range),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Date_range),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Date_range),
                                                )
                                            },
                                        config = ScatterConfig(cellSize = 85.dp, itemSizeFraction = 0.4f),
                                        alpha = backgroundAlpha.value,
                                    ).border(BorderStroke(2.dp, colorScheme.outline), RoundedCornerShape(24.dp))
                                    .clickable {
                                        scope.launch {
                                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                            bringIntoView()
                                            onNavigateToScreen(Fragment.Timetable)
                                        }
                                    }.enhancedSharedBounds(
                                        sharedTransitionScope = sharedTransitionScope,
                                        sharedContentState = rememberSharedContentState(key = "timetable-card"),
                                        animatedVisibilityScope = animatedVisibilityScope,
                                    ),
                            ) {
                                Column(
                                    Modifier
                                        .fillMaxWidth(),
                                ) {
                                    Box(Modifier.fillMaxWidth().padding(10.dp).padding(top = 10.dp)) {
                                        Text(
                                            text = stringResource(Res.string.nav_timetable),
                                            modifier =
                                                Modifier
                                                    .align(Alignment.Center)
                                                    .enhancedSharedElement(
                                                        sharedTransitionScope = sharedTransitionScope,
                                                        sharedContentState = rememberSharedContentState(key = "timetable-title"),
                                                        animatedVisibilityScope = animatedVisibilityScope,
                                                    ).skipToLookaheadSize(),
                                            style = typography.headlineSmall,
                                        )
                                        EnhancedIconButton(
                                            onClick = {
                                                homeViewModel.refreshTimetable(viewModel)
                                            },
                                            modifier = Modifier.align(Alignment.CenterEnd),
                                            enabled = !homeViewModel.isTimetableLoading && showCurrentLesson && masonryState.draggedKey == null,
                                        ) {
                                            this@Column.EnhancedAnimatedVisibility(
                                                visible = !homeViewModel.isTimetableLoading && showCurrentLesson && masonryState.draggedKey == null,
                                                enter = scaleIn(),
                                                exit = scaleOut(),
                                            ) {
                                                Icon(
                                                    imageVector = MaterialSymbols.Rounded.Refresh,
                                                    contentDescription = stringResource(Res.string.home_timetable_refresh),
                                                )
                                            }
                                        }
                                    }
                                    EnhancedAnimatedVisibility(masonryState.draggedKey == null) {
                                        Column(Modifier.fillMaxWidth()) {
                                            if (showCurrentLesson) {
                                                EnhancedAnimatedContent(homeViewModel.isTimetableLoading) { targetState ->
                                                    if (targetState) {
                                                        Box(Modifier.fillMaxWidth().sizeIn(minHeight = 100.dp)) {
                                                            ContainedLoadingIndicator(Modifier.align(Alignment.Center))
                                                        }
                                                    } else {
                                                        val currentJournalDay =
                                                            viewModel.currentJournalDay.value?.let {
                                                                if (showOnlyRelevantData) {
                                                                    it.withRelevantLessons(viewModel.studentGroupsByYear)
                                                                } else {
                                                                    it
                                                                }
                                                            }
                                                        if (currentJournalDay != null &&
                                                            (
                                                                !currentJournalDay.lessons.isNullOrEmpty() ||
                                                                    homework.isNotEmpty() ||
                                                                    (showNotes && currentJournalDay.notes.orEmpty().any { it.description != null })
                                                            )
                                                        ) {
                                                            val lessons = currentJournalDay.lessons.orEmpty()
                                                            val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
                                                            LaunchedEffect(currentJournalDay, lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
                                                                if (!lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) return@LaunchedEffect
                                                                val loadedAt =
                                                                    viewModel.journalWeeks
                                                                        .firstOrNull { [_, week] -> week.days.orEmpty().any { it.date == currentJournalDay.date } }
                                                                        ?.let { viewModel.journalWeekLoadedAt[it.second.id] } ?: return@LaunchedEffect
                                                                delay(2.5.seconds)
                                                                TimetableNotificationEngine.markSeen(listOf(currentJournalDay), loadedAt)
                                                            }
                                                            val schoolDayEntries =
                                                                remember(lessons, mergeSchoolDayLessons, timetableBlockViewEnabled) {
                                                                    createSchoolDayEntries(lessons, mergeSchoolDayLessons, timetableBlockViewEnabled)
                                                                }
                                                            val currentTime by rememberCurrentSimpleTime()
                                                            Column(Modifier.padding(10.dp).padding(start = 5.dp)) {
                                                                CompositionLocalProvider(
                                                                    LocalJetLimeStyle provides
                                                                        JetLimeDefaults
                                                                            .columnStyle(
                                                                                lineBrush = JetLimeDefaults.lineSolidBrush(colorScheme.primary.copy(0.7f)),
                                                                            ),
                                                                ) {
                                                                    schoolDayEntries.forEachIndexed { index, entry ->
                                                                        val position = EventPosition.dynamic(index, schoolDayEntries.size)
                                                                        if (entry is SchoolDayEntry.Break) {
                                                                            BoxWithConstraints {
                                                                                if (maxWidth >= 96.dp) {
                                                                                    @OptIn(ExperimentalComposeApi::class)
                                                                                    JetLimeExtendedEvent(
                                                                                        style =
                                                                                            JetLimeEventDefaults.eventStyle(
                                                                                                position = position,
                                                                                                pointAnimation =
                                                                                                    if (animationsEnabled && currentTime in entry.from..entry.to) {
                                                                                                        JetLimeEventDefaults.pointAnimation(targetValue = 1.4f)
                                                                                                    } else {
                                                                                                        null
                                                                                                    },
                                                                                                pointType =
                                                                                                    if (entry.from <=
                                                                                                        currentTime
                                                                                                    ) {
                                                                                                        EventPointType.Default
                                                                                                    } else {
                                                                                                        EventPointType.EMPTY
                                                                                                    },
                                                                                                pointColor = colorScheme.surface,
                                                                                                pointFillColor = colorScheme.outline,
                                                                                                pointRadius = 8.dp,
                                                                                                pointStrokeColor = colorScheme.outline,
                                                                                            ),
                                                                                        additionalContent = {
                                                                                            Spacer(Modifier.width(60.dp))
                                                                                        },
                                                                                    ) {
                                                                                        Spacer(Modifier.height(16.dp))
                                                                                    }
                                                                                }
                                                                            }
                                                                            return@forEachIndexed
                                                                        }
                                                                        val lessonEntry = entry as SchoolDayEntry.Lessons
                                                                        val groupLessons = lessonEntry.sourceLessons
                                                                        val firstLesson = groupLessons[0]
                                                                        val lessonTimeStart = lessonEntry.from ?: SimpleTime.parse("00:00")
                                                                        val lessonTimeEnd = lessonEntry.to ?: SimpleTime.parse("00:00")
                                                                        BoxWithConstraints {
                                                                            if (maxWidth >= 96.dp) {
                                                                                @OptIn(ExperimentalComposeApi::class)
                                                                                JetLimeExtendedEvent(
                                                                                    style =
                                                                                        JetLimeEventDefaults.eventStyle(
                                                                                            position = position,
                                                                                            pointAnimation =
                                                                                                if (animationsEnabled &&
                                                                                                    currentTime in lessonTimeStart..lessonTimeEnd
                                                                                                ) {
                                                                                                    JetLimeEventDefaults.pointAnimation(targetValue = 1.4f)
                                                                                                } else {
                                                                                                    null
                                                                                                },
                                                                                            pointType =
                                                                                                if (lessonTimeStart <=
                                                                                                    currentTime
                                                                                                ) {
                                                                                                    EventPointType.Default
                                                                                                } else {
                                                                                                    EventPointType.EMPTY
                                                                                                },
                                                                                            pointColor =
                                                                                                if (lessonEntry.blocks.size > 1) {
                                                                                                    colorScheme.surface
                                                                                                } else {
                                                                                                    when (firstLesson.status) {
                                                                                                        "hold" -> if (isDark) Color(48, 99, 57) else Color(226, 251, 232)
                                                                                                        "canceled" -> colorScheme.errorContainer
                                                                                                        "initial" -> if (isDark) Color.DarkGray else Color.LightGray
                                                                                                        "planned" -> if (isDark) Color(38, 63, 168) else Color(222, 233, 252)
                                                                                                        else -> colorScheme.surface
                                                                                                    }
                                                                                                },
                                                                                        ),
                                                                                    additionalContent = {
                                                                                        Box(Modifier.clip(ClamShell.toShape()).background(colorScheme.primaryContainer)) {
                                                                                            Text(
                                                                                                text =
                                                                                                    groupLessons
                                                                                                        .flatMap { it.rooms.orEmpty() }
                                                                                                        .map { it.localId }
                                                                                                        .toSet()
                                                                                                        .joinToString()
                                                                                                        .ifEmpty { "?" },
                                                                                                modifier = Modifier.width(60.dp).padding(vertical = 2.dp),
                                                                                                color = colorScheme.onPrimaryContainer,
                                                                                                textAlign = TextAlign.Center,
                                                                                            )
                                                                                        }
                                                                                    },
                                                                                ) {
                                                                                    Column(Modifier.padding(start = 5.dp)) {
                                                                                        Text(
                                                                                            text =
                                                                                                buildAnnotatedString {
                                                                                                    if (lessonEntry.lessonCount > 1) {
                                                                                                        withStyle(
                                                                                                            SpanStyle(color = colorScheme.secondary),
                                                                                                        ) { append("${lessonEntry.lessonCount}× ") }
                                                                                                    }
                                                                                                    append(
                                                                                                        groupLessons
                                                                                                            .map { it.subject?.name ?: "?" }
                                                                                                            .toSet()
                                                                                                            .joinToString(),
                                                                                                    )
                                                                                                },
                                                                                            color =
                                                                                                if (currentTime in
                                                                                                    lessonTimeStart..lessonTimeEnd
                                                                                                ) {
                                                                                                    colorScheme.primary
                                                                                                } else {
                                                                                                    Color.Unspecified
                                                                                                },
                                                                                        )
                                                                                        lessonEntry.blocks.flatMap { it.lesson.notes.orEmpty() }.forEach {
                                                                                            Text(
                                                                                                text =
                                                                                                    buildAnnotatedString {
                                                                                                        withStyle(SpanStyle(color = colorScheme.onSecondaryContainer)) {
                                                                                                            append(
                                                                                                                it.type
                                                                                                                    ?.name
                                                                                                                    ?.replace(
                                                                                                                        "Substitution Plan",
                                                                                                                        stringResource(Res.string.home_timetable_substitution_plan),
                                                                                                                    )
                                                                                                                    ?: "?",
                                                                                                            )
                                                                                                            append(":")
                                                                                                        }
                                                                                                        append(if (it.description?.contains('\n') == true) "\n" else " ")
                                                                                                        append(
                                                                                                            it.description?.parseMarkdown()
                                                                                                                ?: AnnotatedString(
                                                                                                                    stringResource(Res.string.home_timetable_no_description),
                                                                                                                ),
                                                                                                        )
                                                                                                    },
                                                                                                modifier = Modifier.padding(vertical = 5.dp),
                                                                                                color =
                                                                                                    if (currentTime in
                                                                                                        lessonTimeStart..lessonTimeEnd
                                                                                                    ) {
                                                                                                        colorScheme.primary
                                                                                                    } else {
                                                                                                        Color.Unspecified
                                                                                                    },
                                                                                                style = typography.bodyMedium,
                                                                                            )
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                                if (showNotes || homework.isNotEmpty()) {
                                                                    val notes =
                                                                        currentJournalDay
                                                                            .notes
                                                                            ?.filter { it.description != null }
                                                                    if (!notes.isNullOrEmpty() || homework.isNotEmpty()) Spacer(Modifier.height(5.dp))
                                                                    if (showNotes) {
                                                                        notes?.forEach { note ->
                                                                            Column {
                                                                                HorizontalDivider(
                                                                                    Modifier.fillMaxWidth().padding(top = 5.dp),
                                                                                    2.dp,
                                                                                    colorScheme.outline,
                                                                                )
                                                                                Row(
                                                                                    modifier = Modifier.padding(top = 5.dp),
                                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                                ) {
                                                                                    Icon(MaterialSymbols.Rounded.News, null, Modifier.padding(end = 10.dp))
                                                                                    Text(
                                                                                        note.description?.parseMarkdown()
                                                                                            ?: AnnotatedString(stringResource(Res.string.home_timetable_no_note_description)),
                                                                                    )
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                    homework.forEach { entry ->
                                                                        Column {
                                                                            HorizontalDivider(Modifier.fillMaxWidth().padding(top = 5.dp), 2.dp, colorScheme.outline)
                                                                            Row(
                                                                                modifier = Modifier.padding(top = 5.dp),
                                                                                verticalAlignment = Alignment.CenterVertically,
                                                                            ) {
                                                                                Icon(
                                                                                    imageVector = MaterialSymbols.Rounded.News,
                                                                                    contentDescription = null,
                                                                                    modifier = Modifier.padding(end = 10.dp),
                                                                                    tint = entry.color?.let { Color(it) } ?: colorScheme.error,
                                                                                )
                                                                                val title = entry.displayTitle.resolve()
                                                                                Text(
                                                                                    if (entry.subjectName.isNullOrBlank()) {
                                                                                        title
                                                                                    } else {
                                                                                        "${entry.subjectName}: $title"
                                                                                    },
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
                                            if (showUsageHints) {
                                                Text(
                                                    text = stringResource(if (showGreetings) Res.string.home_timetable_hint else Res.string.home_timetable_hint_neutral),
                                                    modifier = Modifier.padding(10.dp).align(Alignment.CenterHorizontally),
                                                    textAlign = TextAlign.Center,
                                                )
                                            } else {
                                                Spacer(Modifier.height(10.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        HomeCard("subjects-and-teachers-card", masonryState, masonryScrollState, masonryContentPadding) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(colorScheme.surfaceContainerHighest.copy(0.7f))
                                    .scatteredIconBackground(
                                        items =
                                            remember {
                                                listOf(
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Experiment),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Labs),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Electric_bolt),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Calculate),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Globe),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Sports),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Sports_and_outdoors),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Architecture),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Abc),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Face),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Face_2),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Face_3),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Face_4),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Face_5),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Face_6),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Demography),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Demography),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Demography),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Demography),
                                                )
                                            },
                                        alpha = backgroundAlpha.value,
                                    ).border(BorderStroke(2.dp, colorScheme.outline), RoundedCornerShape(24.dp))
                                    .clickable {
                                        scope.launch {
                                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                            bringIntoView()
                                            onNavigateToScreen(Fragment.SubjectsAndTeachers)
                                        }
                                    }.enhancedSharedBounds(
                                        sharedTransitionScope = sharedTransitionScope,
                                        sharedContentState = rememberSharedContentState(key = "subjects-and-teachers-card"),
                                        animatedVisibilityScope = animatedVisibilityScope,
                                    ),
                            ) {
                                Column(
                                    Modifier
                                        .fillMaxWidth(),
                                ) {
                                    Box(Modifier.fillMaxWidth().padding(10.dp).padding(top = 10.dp)) {
                                        Text(
                                            text = stringResource(Res.string.nav_subjects_and_teachers),
                                            modifier =
                                                Modifier
                                                    .align(Alignment.Center)
                                                    .enhancedSharedElement(
                                                        sharedTransitionScope = sharedTransitionScope,
                                                        sharedContentState = rememberSharedContentState(key = "subjects-and-teachers-title"),
                                                        animatedVisibilityScope = animatedVisibilityScope,
                                                    ).skipToLookaheadSize(),
                                            fontFamily = FontFamilies.KeaniaOne,
                                            style = typography.headlineSmall,
                                        )
                                        EnhancedIconButton(
                                            onClick = {},
                                            modifier = Modifier.clearAndSetSemantics {},
                                            enabled = false,
                                        ) {}
                                    }
                                    EnhancedAnimatedVisibility(masonryState.draggedKey == null) {
                                        Column(Modifier.fillMaxWidth()) {
                                            if (showUsageHints) {
                                                Text(
                                                    text = stringResource(Res.string.home_subjects_and_teachers_hint),
                                                    modifier = Modifier.padding(10.dp).align(Alignment.CenterHorizontally),
                                                    textAlign = TextAlign.Center,
                                                )
                                            } else {
                                                Spacer(Modifier.height(10.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (isBesteSchuleWebViewSupported && !viewModel.isDemoAccount.value) {
                            HomeCard("website-card", masonryState, masonryScrollState, masonryContentPadding) {
                                val openWebsite: (String) -> Unit = { url ->
                                    vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                    scope.launch {
                                        if (!viewModel.prepareWebsite(url)) return@launch
                                        bringIntoView()
                                        onNavigateToScreen(Fragment.Website)
                                    }
                                }
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(colorScheme.surfaceContainerHighest.copy(0.7f))
                                        .scatteredIconBackground(
                                            items =
                                                remember {
                                                    listOf(
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Language),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Public),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Open_in_browser),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Link),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Language),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Public),
                                                    )
                                                },
                                            alpha = backgroundAlpha.value,
                                        ).border(BorderStroke(2.dp, colorScheme.outline), RoundedCornerShape(24.dp))
                                        .clickable { openWebsite(BesteSchuleWebsite.START_URL) }
                                        .enhancedSharedBounds(
                                            sharedTransitionScope = sharedTransitionScope,
                                            sharedContentState = rememberSharedContentState(key = "website-card"),
                                            animatedVisibilityScope = animatedVisibilityScope,
                                        ),
                                ) {
                                    Column(
                                        Modifier
                                            .fillMaxWidth(),
                                    ) {
                                        Box(Modifier.fillMaxWidth().padding(10.dp).padding(top = 10.dp)) {
                                            Text(
                                                text = "beste.schule",
                                                modifier =
                                                    Modifier
                                                        .align(Alignment.Center)
                                                        .enhancedSharedElement(
                                                            sharedTransitionScope = sharedTransitionScope,
                                                            sharedContentState = rememberSharedContentState(key = "website-title"),
                                                            animatedVisibilityScope = animatedVisibilityScope,
                                                        ).skipToLookaheadSize(),
                                                style = typography.headlineSmall,
                                            )
                                            EnhancedIconButton(
                                                onClick = {},
                                                modifier = Modifier.clearAndSetSemantics {},
                                                enabled = false,
                                            ) {}
                                        }
                                        EnhancedAnimatedVisibility(masonryState.draggedKey == null) {
                                            Column(Modifier.fillMaxWidth()) {
                                                val studentId = viewModel.studentId.value
                                                if (showWebsiteShortcuts && !studentId.isNullOrEmpty()) {
                                                    FlowRow(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                                    ) {
                                                        listOf(
                                                            Triple(Res.string.home_website_grades, MaterialSymbols.Rounded.School, "grades"),
                                                            Triple(Res.string.home_website_timetable, MaterialSymbols.Rounded.Date_range, "timetables"),
                                                            Triple(Res.string.home_website_announcements, MaterialSymbols.Rounded.Campaign, "announcements"),
                                                            Triple(Res.string.home_website_entries, MaterialSymbols.Rounded.Sticky_note_2, "notes"),
                                                            Triple(Res.string.home_website_class_register, MaterialSymbols.Rounded.Menu_book, "journal"),
                                                            Triple(Res.string.home_website_absences, MaterialSymbols.Rounded.Event_busy, "absences"),
                                                        ).forEach { [label, icon, page] ->
                                                            AssistChip(
                                                                onClick = { openWebsite(BesteSchuleWebsite.studentUrl(studentId, page)) },
                                                                label = { Text(stringResource(label)) },
                                                                leadingIcon = { Icon(icon, null, Modifier.size(AssistChipDefaults.IconSize)) },
                                                                shape = RoundedCornerShape(50),
                                                                colors = AssistChipDefaults.assistChipColors(containerColor = colorScheme.surfaceContainerHigh.copy(0.6f)),
                                                                border = BorderStroke(1.dp, colorScheme.outline),
                                                            )
                                                        }
                                                    }
                                                }
                                                if (showUsageHints) {
                                                    Text(
                                                        text = stringResource(Res.string.home_website_hint),
                                                        modifier = Modifier.padding(10.dp).align(Alignment.CenterHorizontally),
                                                        textAlign = TextAlign.Center,
                                                    )
                                                } else {
                                                    Spacer(Modifier.height(10.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        HomeCard("stats-card", masonryState, masonryScrollState, masonryContentPadding) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(colorScheme.surfaceContainerHighest.copy(0.7f))
                                    .scatteredIconBackground(
                                        items =
                                            remember {
                                                listOf(
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Sick),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Health_cross),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Event_busy),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.History_toggle_off),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Signature),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Sticky_note_2),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Insights),
                                                    ScatterItem.IconItem(MaterialSymbols.Rounded.Insights),
                                                )
                                            },
                                        alpha = backgroundAlpha.value,
                                    ).border(BorderStroke(2.dp, colorScheme.outline), RoundedCornerShape(24.dp))
                                    .clickable {
                                        homeViewModel.isStatsDialogShown = true
                                        vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                    },
                            ) {
                                Column(
                                    Modifier
                                        .fillMaxWidth(),
                                ) {
                                    Box(Modifier.fillMaxWidth().padding(10.dp).padding(top = 10.dp)) {
                                        Text(
                                            text = stringResource(Res.string.home_stats_title),
                                            modifier = Modifier.align(Alignment.Center),
                                            style = typography.headlineSmall,
                                        )
                                        EnhancedIconButton(
                                            onClick = {
                                                homeViewModel.refreshStats(viewModel)
                                            },
                                            modifier = Modifier.align(Alignment.CenterEnd),
                                            enabled = !homeViewModel.isStatsLoading && showYearProgress && masonryState.draggedKey == null,
                                        ) {
                                            this@Column.EnhancedAnimatedVisibility(
                                                visible = !homeViewModel.isStatsLoading && showYearProgress && masonryState.draggedKey == null,
                                                enter = scaleIn(),
                                                exit = scaleOut(),
                                            ) {
                                                Icon(
                                                    imageVector = MaterialSymbols.Rounded.Refresh,
                                                    contentDescription = stringResource(Res.string.home_stats_refresh),
                                                )
                                            }
                                        }
                                    }
                                    EnhancedAnimatedVisibility(masonryState.draggedKey == null) {
                                        Column(Modifier.fillMaxWidth()) {
                                            if (showYearProgress) {
                                                EnhancedAnimatedContent(homeViewModel.isStatsLoading) {
                                                    if (it) {
                                                        LinearWavyProgressIndicator(Modifier.height(40.dp).fillMaxWidth().padding(10.dp))
                                                    } else {
                                                        val [progress, split] =
                                                            remember(viewModel.intervals.toList()) { schoolYearProgress(viewModel.intervals) }
                                                                ?: return@EnhancedAnimatedContent
                                                        Column {
                                                            TwoToneLinearWavyProgressIndicator(
                                                                progress = progress,
                                                                split = split,
                                                                firstColor = colorScheme.primary,
                                                                secondColor = colorScheme.inversePrimary,
                                                                modifier = Modifier.height(40.dp).fillMaxWidth().padding(10.dp),
                                                            )
                                                            Text(
                                                                text =
                                                                    stringResource(
                                                                        if (showGreetings) Res.string.home_stats_progress else Res.string.home_stats_progress_neutral,
                                                                        (progress * 100).roundToInt(),
                                                                    ),
                                                                modifier = Modifier.padding(10.dp).align(Alignment.CenterHorizontally),
                                                                textAlign = TextAlign.Center,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            if (showUsageHints) {
                                                Text(
                                                    text = stringResource(Res.string.home_stats_hint),
                                                    modifier = Modifier.padding(10.dp).align(Alignment.CenterHorizontally),
                                                    textAlign = TextAlign.Center,
                                                )
                                            } else {
                                                Spacer(Modifier.height(10.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (!viewModel.isDemoAccount.value) {
                            HomeCard("times-card", masonryState, masonryScrollState, masonryContentPadding) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(colorScheme.surfaceContainerHighest.copy(0.7f))
                                        .scatteredIconBackground(
                                            items =
                                                remember {
                                                    listOf(
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Clock_loader_80),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Timelapse),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Hourglass),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Schedule),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Calendar_clock),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Format_list_numbered),
                                                    )
                                                },
                                            alpha = backgroundAlpha.value,
                                        ).border(BorderStroke(2.dp, colorScheme.outline), RoundedCornerShape(24.dp))
                                        .clickable {
                                            homeViewModel.isTimesDialogShown = true
                                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                        },
                                ) {
                                    Column(
                                        Modifier
                                            .fillMaxWidth(),
                                    ) {
                                        Box(Modifier.fillMaxWidth().padding(10.dp).padding(top = 10.dp)) {
                                            Text(
                                                text = stringResource(Res.string.home_times_title),
                                                modifier = Modifier.align(Alignment.Center),
                                                style = typography.headlineSmall,
                                            )
                                            EnhancedIconButton(
                                                onClick = {},
                                                modifier = Modifier.clearAndSetSemantics {},
                                                enabled = false,
                                            ) {}
                                        }
                                        EnhancedAnimatedVisibility(masonryState.draggedKey == null) {
                                            Column(Modifier.fillMaxWidth()) {
                                                if (showUsageHints) {
                                                    Text(
                                                        text = stringResource(if (showGreetings) Res.string.home_times_hint else Res.string.home_times_hint_neutral),
                                                        modifier = Modifier.padding(10.dp).align(Alignment.CenterHorizontally),
                                                        textAlign = TextAlign.Center,
                                                    )
                                                } else {
                                                    Spacer(Modifier.height(10.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (viewModel.user.value != null) {
                            HomeCard("account-and-school-card", masonryState, masonryScrollState, masonryContentPadding) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(colorScheme.surfaceContainerHighest.copy(0.7f))
                                        .scatteredIconBackground(
                                            items =
                                                remember {
                                                    listOf(
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Account_circle),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Info),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Alternate_email),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Format_list_bulleted),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Location_on),
                                                        ScatterItem.IconItem(MaterialSymbols.Rounded.Apartment),
                                                    )
                                                },
                                            alpha = backgroundAlpha.value,
                                        ).border(BorderStroke(2.dp, colorScheme.outline), RoundedCornerShape(24.dp))
                                        .clickable {
                                            homeViewModel.isAccountSchoolDialogShown = true
                                            vibrator.enhancedVibrateN(EnhancedVibrations.CLICK)
                                        },
                                ) {
                                    Column(
                                        Modifier
                                            .fillMaxWidth(),
                                    ) {
                                        Box(Modifier.fillMaxWidth().padding(10.dp).padding(top = 10.dp)) {
                                            Text(
                                                text = stringResource(Res.string.home_account_title),
                                                modifier = Modifier.align(Alignment.Center),
                                                textAlign = TextAlign.Center,
                                                style = typography.headlineSmall,
                                            )
                                            EnhancedIconButton(
                                                onClick = {},
                                                modifier = Modifier.clearAndSetSemantics {},
                                                enabled = false,
                                            ) {}
                                        }
                                        EnhancedAnimatedVisibility(masonryState.draggedKey == null) {
                                            Column(Modifier.fillMaxWidth()) {
                                                if (showUsageHints) {
                                                    Text(
                                                        text = stringResource(if (showGreetings) Res.string.home_account_hint else Res.string.home_account_hint_neutral),
                                                        modifier = Modifier.padding(10.dp).align(Alignment.CenterHorizontally),
                                                        textAlign = TextAlign.Center,
                                                    )
                                                } else {
                                                    Spacer(Modifier.height(10.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (!viewModel.isDemoAccount.value && viewModel.canWrite) {
                            MasonryItem("year-selection") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 20.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    EnhancedOutlinedButton(
                                        onClick = {
                                            homeViewModel.isYearSelectionDialogShown = true
                                        },
                                    ) {
                                        Text(
                                            viewModel.user.value
                                                ?.year
                                                ?.name
                                                ?.let { stringResource(Res.string.home_year_selected, it) } ?: stringResource(Res.string.home_year_choose),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            topAppBarBackground(innerPadding.calculateTopPadding())
        }

        key(homeViewModel) {
            StatsDialog(viewModel, homeViewModel)
            TimesDialog(viewModel, homeViewModel)
            AccountSchoolDialog(viewModel, homeViewModel)
            if (viewModel.canWrite) YearSelectionDialog(viewModel, homeViewModel)
        }
        if (students.size > 1) {
            ChooseStudentDialog(
                visible = showStudentDialog,
                students = students,
                currentStudent = viewModel.studentId.value,
                onDismissRequest = { showStudentDialog = false },
            ) {
                showStudentDialog = false
                if (it != viewModel.studentId.value) onSwitchStudent(it)
            }
        }
    }
}
