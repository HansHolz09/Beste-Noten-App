package com.hansholz.bestenotenapp.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import bestenotenapp.composeApp.BuildConfig
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Account_circle
import com.composables.icons.materialsymbols.rounded.Animation
import com.composables.icons.materialsymbols.rounded.Article
import com.composables.icons.materialsymbols.rounded.Auto_awesome_mosaic
import com.composables.icons.materialsymbols.rounded.Balance
import com.composables.icons.materialsymbols.rounded.Blur_on
import com.composables.icons.materialsymbols.rounded.Brightness_4
import com.composables.icons.materialsymbols.rounded.Brightness_auto
import com.composables.icons.materialsymbols.rounded.Calculate
import com.composables.icons.materialsymbols.rounded.Category
import com.composables.icons.materialsymbols.rounded.Dark_mode
import com.composables.icons.materialsymbols.rounded.Delete_sweep
import com.composables.icons.materialsymbols.rounded.Density_small
import com.composables.icons.materialsymbols.rounded.Disabled_visible
import com.composables.icons.materialsymbols.rounded.Done_all
import com.composables.icons.materialsymbols.rounded.Edit_notifications
import com.composables.icons.materialsymbols.rounded.Fiber_new
import com.composables.icons.materialsymbols.rounded.File_export
import com.composables.icons.materialsymbols.rounded.Filter_alt
import com.composables.icons.materialsymbols.rounded.Fit_page_height
import com.composables.icons.materialsymbols.rounded.Format_list_bulleted
import com.composables.icons.materialsymbols.rounded.Gavel
import com.composables.icons.materialsymbols.rounded.History
import com.composables.icons.materialsymbols.rounded.How_to_reg
import com.composables.icons.materialsymbols.rounded.Info
import com.composables.icons.materialsymbols.rounded.Invert_colors
import com.composables.icons.materialsymbols.rounded.Light_mode
import com.composables.icons.materialsymbols.rounded.Link
import com.composables.icons.materialsymbols.rounded.Local_library
import com.composables.icons.materialsymbols.rounded.Lock
import com.composables.icons.materialsymbols.rounded.Logout
import com.composables.icons.materialsymbols.rounded.Menu
import com.composables.icons.materialsymbols.rounded.Next_week
import com.composables.icons.materialsymbols.rounded.Notification_add
import com.composables.icons.materialsymbols.rounded.Palette
import com.composables.icons.materialsymbols.rounded.Percent
import com.composables.icons.materialsymbols.rounded.Privacy_tip
import com.composables.icons.materialsymbols.rounded.Restart_alt
import com.composables.icons.materialsymbols.rounded.School
import com.composables.icons.materialsymbols.rounded.Settings_backup_restore
import com.composables.icons.materialsymbols.rounded.Star
import com.composables.icons.materialsymbols.rounded.Summarize
import com.composables.icons.materialsymbols.rounded.Sync
import com.composables.icons.materialsymbols.rounded.Task_alt
import com.composables.icons.materialsymbols.rounded.Texture
import com.composables.icons.materialsymbols.rounded.Title
import com.composables.icons.materialsymbols.rounded.Today
import com.composables.icons.materialsymbols.rounded.Touch_app
import com.composables.icons.materialsymbols.rounded.Update
import com.composables.icons.materialsymbols.rounded.Vibration
import com.composables.icons.materialsymbols.rounded.Visibility
import com.composables.icons.materialsymbols.rounded.Wallpaper
import com.composables.icons.materialsymbols.rounded.Warning
import com.composables.icons.materialsymbols.rounded.Waving_hand
import com.composables.icons.materialsymbols.rounded.Wifi
import com.composables.icons.materialsymbols.rounded.Workspace_premium
import com.composables.icons.materialsymbols.rounded.Workspaces
import com.hansholz.bestenotenapp.components.InfoDialog
import com.hansholz.bestenotenapp.components.PreferenceCategory
import com.hansholz.bestenotenapp.components.PreferenceItem
import com.hansholz.bestenotenapp.components.PreferencePosition
import com.hansholz.bestenotenapp.components.TopAppBarScaffold
import com.hansholz.bestenotenapp.components.enhanced.EnhancedAnimatedVisibility
import com.hansholz.bestenotenapp.components.enhanced.EnhancedIconButton
import com.hansholz.bestenotenapp.components.enhanced.EnhancedSlider
import com.hansholz.bestenotenapp.components.enhanced.EnhancedVibrations
import com.hansholz.bestenotenapp.components.enhanced.currentHazeSourceKey
import com.hansholz.bestenotenapp.components.enhanced.enhancedVibrate
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.components.enhanced.systemHapticsEnabled
import com.hansholz.bestenotenapp.components.hazeSourceTopFade
import com.hansholz.bestenotenapp.components.icons.Github
import com.hansholz.bestenotenapp.components.icons.GoogleCalendar
import com.hansholz.bestenotenapp.components.icons.MathAvg
import com.hansholz.bestenotenapp.components.settingsDropdownItem
import com.hansholz.bestenotenapp.components.settingsToggleItem
import com.hansholz.bestenotenapp.components.stagedHeight
import com.hansholz.bestenotenapp.homework.HomeworkType
import com.hansholz.bestenotenapp.main.ExactPlatform
import com.hansholz.bestenotenapp.main.LocalAbiConfig
import com.hansholz.bestenotenapp.main.LocalAbiturEnabled
import com.hansholz.bestenotenapp.main.LocalBackgroundEnabled
import com.hansholz.bestenotenapp.main.LocalBiometricAuthenticationAvailable
import com.hansholz.bestenotenapp.main.LocalGlobalEasterEgg
import com.hansholz.bestenotenapp.main.LocalGradeAverageEnabled
import com.hansholz.bestenotenapp.main.LocalGradeAverageUseWeighting
import com.hansholz.bestenotenapp.main.LocalGradeNotificationIntervalMinutes
import com.hansholz.bestenotenapp.main.LocalGradeNotificationsEnabled
import com.hansholz.bestenotenapp.main.LocalGradeNotificationsShowGrades
import com.hansholz.bestenotenapp.main.LocalGradeNotificationsWifiOnly
import com.hansholz.bestenotenapp.main.LocalHapticsEnabled
import com.hansholz.bestenotenapp.main.LocalHideNativeInterop
import com.hansholz.bestenotenapp.main.LocalHomeCardOrder
import com.hansholz.bestenotenapp.main.LocalHomeworkEnabled
import com.hansholz.bestenotenapp.main.LocalHomeworkGoogleSyncEnabled
import com.hansholz.bestenotenapp.main.LocalHomeworkTypeColors
import com.hansholz.bestenotenapp.main.LocalHomeworkTypes
import com.hansholz.bestenotenapp.main.LocalMergeSchoolDayLessons
import com.hansholz.bestenotenapp.main.LocalNativeAppearanceSelector
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNewestGradesCount
import com.hansholz.bestenotenapp.main.LocalRequireBiometricAuthentification
import com.hansholz.bestenotenapp.main.LocalScrollZoomAnimationEnabled
import com.hansholz.bestenotenapp.main.LocalShowAbiturCard
import com.hansholz.bestenotenapp.main.LocalShowAbsences
import com.hansholz.bestenotenapp.main.LocalShowAllSubjects
import com.hansholz.bestenotenapp.main.LocalShowCollectionsWithoutGrades
import com.hansholz.bestenotenapp.main.LocalShowCurrentLesson
import com.hansholz.bestenotenapp.main.LocalShowGradeHistory
import com.hansholz.bestenotenapp.main.LocalShowGreetings
import com.hansholz.bestenotenapp.main.LocalShowNewestGrades
import com.hansholz.bestenotenapp.main.LocalShowNotes
import com.hansholz.bestenotenapp.main.LocalShowOnlyRelevantData
import com.hansholz.bestenotenapp.main.LocalShowReadMarking
import com.hansholz.bestenotenapp.main.LocalShowTeachersWithFirstname
import com.hansholz.bestenotenapp.main.LocalShowUsageHints
import com.hansholz.bestenotenapp.main.LocalShowWebsiteShortcuts
import com.hansholz.bestenotenapp.main.LocalShowYearProgress
import com.hansholz.bestenotenapp.main.LocalTimetableBlockViewEnabled
import com.hansholz.bestenotenapp.main.LocalTimetableNotificationsDetailLimit
import com.hansholz.bestenotenapp.main.LocalTimetableNotificationsEnabled
import com.hansholz.bestenotenapp.main.LocalTimetableNotificationsLookahead
import com.hansholz.bestenotenapp.main.LocalTimetableNotificationsNextWeekFrom
import com.hansholz.bestenotenapp.main.LocalTimetableNotificationsTypes
import com.hansholz.bestenotenapp.main.LocalWebsiteBackgroundEnabled
import com.hansholz.bestenotenapp.main.LocalWebsiteDesignEnabled
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.main.getExactPlatform
import com.hansholz.bestenotenapp.main.getPlatform
import com.hansholz.bestenotenapp.notifications.GradeNotifications
import com.hansholz.bestenotenapp.notifications.TimetableNotificationEngine
import com.hansholz.bestenotenapp.notifications.TimetableNotificationNotifier
import com.hansholz.bestenotenapp.reviews.LocalStoreReviewManager
import com.hansholz.bestenotenapp.reviews.StoreReview
import com.hansholz.bestenotenapp.screens.grades.GradeAverageCalculator
import com.hansholz.bestenotenapp.screens.grades.abitur.abiSubjectNames
import com.hansholz.bestenotenapp.screens.grades.abitur.currentAbiRuleSet
import com.hansholz.bestenotenapp.screens.grades.abitur.hasSecondaryTwo
import com.hansholz.bestenotenapp.screens.grades.abitur.loadAbiData
import com.hansholz.bestenotenapp.screens.home.resolveHomeCardOrder
import com.hansholz.bestenotenapp.screens.website.isBesteSchuleWebViewSupported
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import com.hansholz.bestenotenapp.theme.LocalAnimationsEnabled
import com.hansholz.bestenotenapp.theme.LocalBlurEnabled
import com.hansholz.bestenotenapp.theme.LocalIsDark
import com.hansholz.bestenotenapp.theme.LocalSupportsCustomColorScheme
import com.hansholz.bestenotenapp.theme.LocalSystemAccessibility
import com.hansholz.bestenotenapp.theme.LocalUseCustomColorScheme
import com.hansholz.bestenotenapp.theme.LocalUseSystemIsDark
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.formateInterval
import com.hansholz.bestenotenapp.utils.openGoogleCalendar
import com.hansholz.bestenotenapp.utils.roundToDecimals
import com.hansholz.bestenotenapp.utils.secondaryStage
import dev.chrisbanes.haze.blur.HazeBlurDefaults
import dev.chrisbanes.haze.hazeSource
import eu.anifantakis.lib.ksafe.biometrics.KSafeBiometrics
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun Settings(
    viewModel: ViewModel,
    onNavigateToLogin: () -> Unit,
) = kSafeProviderCompose(viewModel.kSafe) {
    val settingsViewModel = viewModel { SettingsViewModel() }

    val scope = rememberCoroutineScope()
    val vibrator = rememberEnhancedVibrator()
    val uriHandler = LocalUriHandler.current
    val storeReviewManager = LocalStoreReviewManager.current
    val globalEasterEgg = LocalGlobalEasterEgg.current
    val hideNativeInterop = LocalHideNativeInterop.current
    val nativeAppearanceSelector = LocalNativeAppearanceSelector.current
    val isCompactWindow =
        !currentWindowAdaptiveInfoV2()
            .windowSizeClass
            .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

    var useSystemIsDark by LocalUseSystemIsDark.current
    var isDark by LocalIsDark.current
    var useCustomColorScheme by LocalUseCustomColorScheme.current
    val supportsCustomColorScheme by LocalSupportsCustomColorScheme.current
    var animationsEnabled by LocalAnimationsEnabled.current
    var scrollZoomAnimationEnabled by LocalScrollZoomAnimationEnabled.current
    var blurEnabled by LocalBlurEnabled.current
    val systemAccessibility = LocalSystemAccessibility.current
    var backgroundEnabled by LocalBackgroundEnabled.current
    var hapticsEnabled by LocalHapticsEnabled.current
    var notificationsEnabled by LocalGradeNotificationsEnabled.current
    var notificationIntervalMinutes by LocalGradeNotificationIntervalMinutes.current
    var notificationsWifiOnly by LocalGradeNotificationsWifiOnly.current
    var notificationsShowGrades by LocalGradeNotificationsShowGrades.current
    var timetableNotificationsEnabled by LocalTimetableNotificationsEnabled.current
    var timetableNotificationsLookahead by LocalTimetableNotificationsLookahead.current
    var timetableNotificationsNextWeekFrom by LocalTimetableNotificationsNextWeekFrom.current
    var timetableNotificationsTypes by LocalTimetableNotificationsTypes.current
    var timetableNotificationsDetailLimit by LocalTimetableNotificationsDetailLimit.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val timetableNotificationChannelEnabled = remember(lifecycleState) { TimetableNotificationNotifier.isEnabled() }
    val systemHapticsEnabled = remember(lifecycleState) { systemHapticsEnabled() }
    var showGreetings by LocalShowGreetings.current
    var showNewestGrades by LocalShowNewestGrades.current
    var newestGradesCount by LocalNewestGradesCount.current
    var showCurrentLesson by LocalShowCurrentLesson.current
    var mergeSchoolDayLessons by LocalMergeSchoolDayLessons.current
    var showYearProgress by LocalShowYearProgress.current
    var showUsageHints by LocalShowUsageHints.current
    var showGradeHistory by LocalShowGradeHistory.current
    var showReadMarking by LocalShowReadMarking.current
    var gradeAverageEnabled by LocalGradeAverageEnabled.current
    var gradeAverageUseWeighting by LocalGradeAverageUseWeighting.current
    var showAllSubjects by LocalShowAllSubjects.current
    var showCollectionsWithoutGrades by LocalShowCollectionsWithoutGrades.current
    var abiturEnabled by LocalAbiturEnabled.current
    var showAbiturCard by LocalShowAbiturCard.current
    var abiConfig by LocalAbiConfig.current
    var showAbsences by LocalShowAbsences.current
    var showNotes by LocalShowNotes.current
    var timetableBlockViewEnabled by LocalTimetableBlockViewEnabled.current
    var homeworkEnabled by LocalHomeworkEnabled.current
    var homeworkGoogleSyncEnabled by LocalHomeworkGoogleSyncEnabled.current
    var homeworkTypes by LocalHomeworkTypes.current
    var homeworkTypeColors by LocalHomeworkTypeColors.current
    var showTeachersWithFirstname by LocalShowTeachersWithFirstname.current
    var showWebsiteShortcuts by LocalShowWebsiteShortcuts.current
    var websiteDesignEnabled by LocalWebsiteDesignEnabled.current
    var websiteBackgroundEnabled by LocalWebsiteBackgroundEnabled.current
    var showOnlyRelevantData by LocalShowOnlyRelevantData.current
    var requireBiometricAuthentification by LocalRequireBiometricAuthentification.current
    var homeCardOrder by LocalHomeCardOrder.current
    val nativeComponentsEnabled = LocalNativeComponentsEnabled.current.value
    val biometricAuthentificationAvailable = LocalBiometricAuthenticationAvailable.current
    val authToken by secureMutableStateOf("", "authToken")
    val showReminderInfoDialog = remember { mutableStateOf(false) }
    val showNotificationPermissionDialog = remember { mutableStateOf(false) }
    val showIosNotificationInfoDialog = remember { mutableStateOf(false) }
    var iosNotificationInfoSeen by remember { mutableStateOf(get("iosNotificationInfoSeen", false)) }
    var offlineCacheSize by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) {
        if (viewModel.offlineCacheAvailable) offlineCacheSize = viewModel.offlineCacheSize()
    }

    LaunchedEffect(Unit) {
        if ((notificationsEnabled || timetableNotificationsEnabled) && GradeNotifications.isSupported && !GradeNotifications.hasPermission()) {
            notificationsEnabled = false
            timetableNotificationsEnabled = false
            if (!viewModel.isDemoAccount.value) {
                put("gradeNotificationsEnabled", false)
                put("timetableNotificationsEnabled", false)
                GradeNotifications.onSettingsUpdated()
            }
        }
    }

    TopAppBarScaffold(
        title = "Einstellungen",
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
                    contentDescription = "Menü",
                )
            }
        },
        sideMenuExpanded = viewModel.mediumExpandedDrawerState.value.isOpen,
        hazeState = viewModel.hazeBackgroundState,
    ) { innerPadding, topAppBarBackground ->
        val listState = rememberLazyListState()
        LaunchedEffect(Unit) {
            if (!viewModel.scrollToAbiturSettings.value) return@LaunchedEffect
            viewModel.scrollToAbiturSettings.value = false
            delay(300.milliseconds)
            listState.scroll {
                val maxVelocity = listState.layoutInfo.viewportSize.height * 5f
                var velocity = 0f
                var frameTime = withFrameNanos { it }
                while (listState.canScrollForward) {
                    val target = listState.layoutInfo.visibleItemsInfo.find { it.key == "abitur-settings" }
                    if (target != null) {
                        var previous = 0f
                        animate(0f, target.offset.toFloat(), velocity, spring(stiffness = Spring.StiffnessLow)) { value, _ ->
                            previous += scrollBy(value - previous)
                        }
                        break
                    }
                    val now = withFrameNanos { it }
                    val seconds = (now - frameTime) / 1_000_000_000f
                    frameTime = now
                    velocity = (velocity + maxVelocity * 4 * seconds).coerceAtMost(maxVelocity)
                    scrollBy(velocity * seconds)
                }
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.hazeSource(viewModel.hazeBackgroundState, key = currentHazeSourceKey()).hazeSourceTopFade().stagedHeight(),
            contentPadding = innerPadding,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                PreferenceCategory("Personalisierung", Modifier.padding(horizontal = 15.dp))
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = "Nachtmodus",
                    icon = MaterialSymbols.Rounded.Brightness_4,
                    position = PreferencePosition.Top,
                ) {
                    val appearanceActions =
                        listOf(
                            {
                                useSystemIsDark = true
                                put("useSystemIsDark", true)
                                vibrator.enhancedVibrate(EnhancedVibrations.SLOW_RISE)
                            },
                            {
                                useSystemIsDark = false
                                put("useSystemIsDark", false)
                                isDark = false
                                put("isDark", false)
                                vibrator.enhancedVibrate(EnhancedVibrations.SLOW_RISE)
                            },
                            {
                                useSystemIsDark = false
                                put("useSystemIsDark", false)
                                isDark = true
                                put("isDark", true)
                                vibrator.enhancedVibrate(EnhancedVibrations.SLOW_RISE)
                            },
                        )
                    val selectedAppearance =
                        if (useSystemIsDark) {
                            0
                        } else if (isDark) {
                            2
                        } else {
                            1
                        }
                    if (nativeComponentsEnabled && nativeAppearanceSelector != null) {
                        nativeAppearanceSelector(selectedAppearance, { appearanceActions[it]() }, Modifier)
                    } else {
                        Row {
                            FilledIconToggleButton(
                                checked = selectedAppearance == 0,
                                onCheckedChange = { appearanceActions[0]() },
                                shapes = IconButtonDefaults.toggleableShapes(),
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Brightness_auto,
                                    contentDescription = "Wie System",
                                )
                            }
                            FilledIconToggleButton(
                                checked = selectedAppearance == 1,
                                onCheckedChange = { appearanceActions[1]() },
                                shapes = IconButtonDefaults.toggleableShapes(),
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Light_mode,
                                    contentDescription = "Hell",
                                )
                            }
                            FilledIconToggleButton(
                                checked = selectedAppearance == 2,
                                onCheckedChange = { appearanceActions[2]() },
                                shapes = IconButtonDefaults.toggleableShapes(),
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Dark_mode,
                                    contentDescription = "Dunkel",
                                )
                            }
                        }
                    }
                }
            }
            if (supportsCustomColorScheme) {
                settingsToggleItem(
                    checked = useCustomColorScheme,
                    onCheckedChange = {
                        useCustomColorScheme = it
                        put("useCustomColorScheme", it)
                    },
                    text = "Systemfarben",
                    icon = MaterialSymbols.Rounded.Invert_colors,
                    position = PreferencePosition.Middle,
                )
            }
            if (!nativeComponentsEnabled) {
                settingsToggleItem(
                    checked = animationsEnabled,
                    onCheckedChange = {
                        animationsEnabled = it
                        put("animationsEnabled", it)
                    },
                    text = "Animationen",
                    icon = MaterialSymbols.Rounded.Animation,
                    enabled = !systemAccessibility.reduceMotion,
                    position = PreferencePosition.Middle,
                )
            }
            settingsToggleItem(
                checked = animationsEnabled && scrollZoomAnimationEnabled,
                onCheckedChange = {
                    scrollZoomAnimationEnabled = it
                    put("scrollZoomAnimationEnabled", it)
                },
                text = "Scroll-Zoom-Animation",
                icon = MaterialSymbols.Rounded.Fit_page_height,
                enabled = animationsEnabled,
                position = PreferencePosition.Middle,
            )
            if (!nativeComponentsEnabled) {
                if (HazeBlurDefaults.isBlurEnabledByDefault()) {
                    settingsToggleItem(
                        checked = blurEnabled,
                        onCheckedChange = {
                            blurEnabled = it
                            put("blurEnabled", it)
                        },
                        text = "Unschärfe-Effekt",
                        icon = MaterialSymbols.Rounded.Blur_on,
                        enabled = !systemAccessibility.reduceTransparency,
                        position = PreferencePosition.Middle,
                    )
                }
            }
            settingsToggleItem(
                checked = backgroundEnabled,
                onCheckedChange = {
                    backgroundEnabled = it
                    put("backgroundEnabled", it)
                },
                text = "Hintergrundgrafiken",
                icon = MaterialSymbols.Rounded.Texture,
                position = if (vibrator.isVibrationSupported) PreferencePosition.Middle else PreferencePosition.Bottom,
            )
            if (vibrator.isVibrationSupported) {
                settingsToggleItem(
                    checked = hapticsEnabled && systemHapticsEnabled,
                    onCheckedChange = {
                        hapticsEnabled = it
                        put("hapticsEnabled", it)
                        if (it && !nativeComponentsEnabled) vibrator.enhancedVibrate(EnhancedVibrations.TOGGLE_ON, true)
                    },
                    text = "Haptisches Feedback",
                    subtitle = "In den Systemeinstellungen deaktiviert".takeIf { !systemHapticsEnabled },
                    icon = MaterialSymbols.Rounded.Vibration,
                    enabled = systemHapticsEnabled,
                    position = PreferencePosition.Bottom,
                    hapticsEnabled = false,
                )
            }
            if (GradeNotifications.isSupported) {
                item {
                    PreferenceCategory("Benachrichtigungen", Modifier.padding(horizontal = 15.dp))
                }
                settingsToggleItem(
                    checked = notificationsEnabled,
                    onCheckedChange = {
                        scope.launch {
                            val enabled = it && GradeNotifications.requestPermission()
                            notificationsEnabled = enabled
                            if (it && !enabled) showNotificationPermissionDialog.value = true
                            if (enabled && getPlatform() == Platform.IOS) showIosNotificationInfoDialog.value = true
                            if (!viewModel.isDemoAccount.value) {
                                put("gradeNotificationsEnabled", enabled)
                                GradeNotifications.onSettingsUpdated()
                            }
                        }
                    },
                    text = "Benachrichtigungen über neue Noten",
                    icon = MaterialSymbols.Rounded.Notification_add,
                    position = PreferencePosition.Top,
                )
                settingsToggleItem(
                    checked = notificationsShowGrades,
                    onCheckedChange = { enabled ->
                        if (!notificationsEnabled) {
                            return@settingsToggleItem
                        }
                        notificationsShowGrades = enabled
                        if (!viewModel.isDemoAccount.value) {
                            put("gradeNotificationsShowGrades", enabled)
                        }
                    },
                    text = "${if (viewModel.level.value?.secondaryStage() == SecondaryStage.TWO) "Punkte" else "Noten"} in Benachrichtigungen anzeigen",
                    icon = MaterialSymbols.Rounded.Visibility,
                    enabled = notificationsEnabled,
                    position = PreferencePosition.Middle,
                )
                if (TimetableNotificationNotifier.isSupported) {
                    settingsToggleItem(
                        checked = timetableNotificationsEnabled,
                        onCheckedChange = {
                            scope.launch {
                                val enabled = it && GradeNotifications.requestPermission()
                                timetableNotificationsEnabled = enabled
                                if (it && !enabled) showNotificationPermissionDialog.value = true
                                if (enabled && getPlatform() == Platform.IOS) showIosNotificationInfoDialog.value = true
                                if (!viewModel.isDemoAccount.value) {
                                    put("timetableNotificationsEnabled", enabled)
                                    if (!enabled) TimetableNotificationEngine.clear()
                                    GradeNotifications.onSettingsUpdated()
                                }
                            }
                        },
                        text = "Benachrichtigungen über Stundenplanänderungen",
                        subtitle = "In den Systemeinstellungen deaktiviert".takeIf { timetableNotificationsEnabled && !timetableNotificationChannelEnabled },
                        icon = MaterialSymbols.Rounded.Edit_notifications,
                        onIconClick = GradeNotifications::openSystemSettings.takeIf { timetableNotificationsEnabled && !timetableNotificationChannelEnabled },
                        position = PreferencePosition.Middle,
                    )
                    item {
                        PreferenceItem(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            title = "Benachrichtigen über",
                            subtitle =
                                TimetableNotificationEngine.selectableTypes
                                    .filter { it.name in timetableNotificationsTypes }
                                    .joinToString { it.plural.replaceFirstChar(Char::uppercase) }
                                    .ifEmpty { "Keine Änderungen ausgewählt" },
                            icon = MaterialSymbols.Rounded.Category,
                            enabled = timetableNotificationsEnabled,
                            onClick = {
                                if (timetableNotificationsEnabled) {
                                    settingsViewModel.showTimetableNotificationTypesDialog = true
                                    vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                                }
                            },
                            position = PreferencePosition.Middle,
                        )
                    }
                    settingsDropdownItem(
                        selected = timetableNotificationsLookahead.coerceIn(0..5),
                        options = (0..5).toList(),
                        onSelect = {
                            timetableNotificationsLookahead = it
                            if (!viewModel.isDemoAccount.value) put("timetableNotificationsLookahead", it)
                        },
                        optionLabel = { listOf("Nur heute", "Bis morgen", "2 Schultage", "3 Schultage", "4 Schultage", "Ganze Woche")[it] },
                        text = "Vorausschau in dieser Woche",
                        icon = MaterialSymbols.Rounded.Today,
                        enabled = timetableNotificationsEnabled,
                        position = PreferencePosition.Middle,
                    )
                    settingsDropdownItem(
                        selected = timetableNotificationsNextWeekFrom.coerceIn(0..6),
                        options = (0..6).toList(),
                        onSelect = {
                            timetableNotificationsNextWeekFrom = it
                            if (!viewModel.isDemoAccount.value) put("timetableNotificationsNextWeekFrom", it)
                        },
                        optionLabel = { listOf("Nie", "Ab Montag", "Ab Dienstag", "Ab Mittwoch", "Ab Donnerstag", "Ab Freitag", "Ab Samstag")[it] },
                        text = "Nächste Woche prüfen",
                        icon = MaterialSymbols.Rounded.Next_week,
                        enabled = timetableNotificationsEnabled,
                        position = PreferencePosition.Middle,
                    )
                    settingsDropdownItem(
                        selected = timetableNotificationsDetailLimit,
                        options = listOf(-1, 0, 1, 2, 3, 5, Int.MAX_VALUE),
                        onSelect = {
                            timetableNotificationsDetailLimit = it
                            if (!viewModel.isDemoAccount.value) put("timetableNotificationsDetailLimit", it)
                        },
                        optionLabel = {
                            when (it) {
                                -1 -> "Einzelne Benachrichtigungen"
                                0 -> "Immer zusammengefasst"
                                1 -> "Details bis 1 Änderung"
                                Int.MAX_VALUE -> "Immer alle Details"
                                else -> "Details bis $it Änderungen"
                            }
                        },
                        text = "Darstellung",
                        icon = MaterialSymbols.Rounded.Summarize,
                        enabled = timetableNotificationsEnabled,
                        position = PreferencePosition.Middle,
                    )
                }
                settingsToggleItem(
                    checked = notificationsWifiOnly,
                    onCheckedChange = { enabled ->
                        if (!notificationsEnabled && !timetableNotificationsEnabled) {
                            return@settingsToggleItem
                        }
                        notificationsWifiOnly = enabled
                        if (!viewModel.isDemoAccount.value) {
                            put("gradeNotificationsWifiOnly", enabled)
                            GradeNotifications.onSettingsUpdated()
                        }
                    },
                    text = "Nur mit WLAN überprüfen",
                    icon = MaterialSymbols.Rounded.Wifi,
                    enabled = notificationsEnabled || timetableNotificationsEnabled,
                    position = PreferencePosition.Middle,
                )
                item {
                    val intervalOptions = listOf(15L, 30L, 60L, 120L, 360L, 720L, 1440L)
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = "Überprüfungsintervall",
                        subtitle = "Aktuell: ${formateInterval(notificationIntervalMinutes)}",
                        icon = MaterialSymbols.Rounded.Update,
                        enabled = notificationsEnabled || timetableNotificationsEnabled,
                        position = PreferencePosition.Bottom,
                        trailingContent = {
                            val warningColor by animateColorAsState(if (iosNotificationInfoSeen) colorScheme.onSurfaceVariant else colorScheme.error)
                            EnhancedAnimatedVisibility(getPlatform() == Platform.IOS && (notificationsEnabled || timetableNotificationsEnabled)) {
                                EnhancedIconButton(
                                    onClick = {
                                        showIosNotificationInfoDialog.value = true
                                        iosNotificationInfoSeen = true
                                        put("iosNotificationInfoSeen", true)
                                    },
                                ) {
                                    Icon(
                                        imageVector = MaterialSymbols.Rounded.Warning,
                                        contentDescription = "Hinweis zu Benachrichtigungen",
                                        tint = warningColor,
                                    )
                                }
                            }
                        },
                        bottomContent = {
                            EnhancedSlider(
                                value = intervalOptions.indexOf(notificationIntervalMinutes).coerceAtLeast(0),
                                onValueChange = { index ->
                                    notificationIntervalMinutes = intervalOptions[index]
                                    if (!viewModel.isDemoAccount.value) {
                                        put("gradeNotificationsIntervalMinutes", notificationIntervalMinutes)
                                        GradeNotifications.onSettingsUpdated()
                                    }
                                },
                                valueRange = intervalOptions.indices,
                                contentDescription = "Überprüfungsintervall",
                                stateDescription = formateInterval(notificationIntervalMinutes),
                                modifier = Modifier.fillMaxWidth().padding(start = 56.dp, end = 16.dp, bottom = 12.dp),
                                enabled = notificationsEnabled || timetableNotificationsEnabled,
                            )
                        },
                    )
                }
            }
            item {
                PreferenceCategory("Startseite", Modifier.padding(horizontal = 15.dp))
            }
            settingsToggleItem(
                checked = showGreetings,
                onCheckedChange = {
                    showGreetings = it
                    put("showGreetings", it)
                },
                text = "Schüler persönlich begrüßen",
                icon = MaterialSymbols.Rounded.Waving_hand,
                position = PreferencePosition.Top,
            )
            settingsToggleItem(
                checked = showNewestGrades,
                onCheckedChange = {
                    showNewestGrades = it
                    put("showNewestGrades", it)

                    scope.launch {
                        if (it) viewModel.loadGradeCollections()
                    }
                },
                text = "Neuste Noten anzeigen",
                icon = MaterialSymbols.Rounded.Fiber_new,
                position = PreferencePosition.Middle,
                subtitle = "Anzahl: $newestGradesCount",
                bottomContent = {
                    EnhancedSlider(
                        value = newestGradesCount,
                        onValueChange = {
                            newestGradesCount = it
                            put("newestGradesCount", it)
                        },
                        valueRange = 1..10,
                        contentDescription = "Anzahl neuster Noten",
                        stateDescription = newestGradesCount.toString(),
                        modifier = Modifier.fillMaxWidth().padding(start = 56.dp, end = 16.dp, bottom = 12.dp),
                        enabled = showNewestGrades,
                    )
                },
            )
            if (hasSecondaryTwo(viewModel)) {
                settingsToggleItem(
                    checked = showAbiturCard,
                    onCheckedChange = {
                        showAbiturCard = it
                        put("showAbiturCard", it)

                        viewModel.viewModelScope.launch {
                            if (it) loadAbiData(viewModel)
                        }
                    },
                    text = "Abitur-Prognose anzeigen",
                    icon = MaterialSymbols.Rounded.School,
                    enabled = abiturEnabled,
                    position = PreferencePosition.Middle,
                )
            }
            settingsToggleItem(
                checked = showCurrentLesson,
                onCheckedChange = {
                    showCurrentLesson = it
                    put("showCurrentLesson", it)

                    scope.launch {
                        if (it && viewModel.currentJournalDay.value == null) {
                            viewModel.getJournalWeek()
                        }
                    }
                },
                text = "Aktuellen Schultag anzeigen",
                icon = MaterialSymbols.Rounded.Format_list_bulleted,
                position = PreferencePosition.Middle,
            )
            settingsToggleItem(
                checked = mergeSchoolDayLessons,
                onCheckedChange = {
                    mergeSchoolDayLessons = it
                    put("mergeSchoolDayLessons", it)
                },
                text = "Stunden im Schultag zusammenfassen",
                icon = MaterialSymbols.Rounded.Density_small,
                enabled = showCurrentLesson,
                position = PreferencePosition.Middle,
            )
            if (!viewModel.isDemoAccount.value) {
                settingsToggleItem(
                    checked = showYearProgress,
                    onCheckedChange = {
                        showYearProgress = it
                        put("showYearProgress", it)

                        scope.launch {
                            if (it) viewModel.loadIntervals()
                        }
                    },
                    text = "Schuljahres-Fortschritt anzeigen",
                    icon = MaterialSymbols.Rounded.Percent,
                    position = PreferencePosition.Middle,
                )
            }
            if (isBesteSchuleWebViewSupported && !viewModel.isDemoAccount.value) {
                settingsToggleItem(
                    checked = showWebsiteShortcuts,
                    onCheckedChange = {
                        showWebsiteShortcuts = it
                        put("showWebsiteShortcuts", it)
                    },
                    text = "Direktlinks zur Webseite anzeigen",
                    icon = MaterialSymbols.Rounded.Link,
                    position = PreferencePosition.Middle,
                )
            }
            settingsToggleItem(
                checked = showUsageHints,
                onCheckedChange = {
                    showUsageHints = it
                    put("showUsageHints", it)
                },
                text = "Bedienhinweise anzeigen",
                icon = MaterialSymbols.Rounded.Touch_app,
                position = PreferencePosition.Bottom,
            )
            item {
                PreferenceCategory("Noten", Modifier.padding(horizontal = 15.dp))
            }
            settingsToggleItem(
                checked = gradeAverageEnabled,
                onCheckedChange = {
                    gradeAverageEnabled = it
                    put("gradeAverageEnabled", it)
                },
                text = "Durchschnitte berechnen",
                icon = MathAvg,
                position = PreferencePosition.Top,
            )
            settingsToggleItem(
                checked = gradeAverageUseWeighting,
                onCheckedChange = {
                    if (gradeAverageUseWeighting != it) {
                        gradeAverageUseWeighting = it
                        put("gradeAverageUseWeighting", it)
                        GradeAverageCalculator().convertStoredSubjectWeightingsMode(
                            kSafe = kSafe,
                            useWeightingInsteadOfPercent = it,
                        )
                    }
                },
                text = "Mit Gewichtungen statt Prozenten rechnen",
                icon = MaterialSymbols.Rounded.Balance,
                position = PreferencePosition.Middle,
            )
            settingsToggleItem(
                checked = showGradeHistory,
                onCheckedChange = {
                    showGradeHistory = it
                    put("showGradeHistory", it)
                },
                text = "Noten-Historien anzeigen",
                icon = MaterialSymbols.Rounded.History,
                position = if (viewModel.isDemoAccount.value) PreferencePosition.Bottom else PreferencePosition.Middle,
            )
            if (viewModel.user.value?.role == "guardian") {
                settingsToggleItem(
                    checked = showReadMarking,
                    onCheckedChange = {
                        showReadMarking = it
                        put("showReadMarking", it)
                    },
                    text = "Gelesen-Markierung anzeigen",
                    icon = MaterialSymbols.Rounded.Done_all,
                    position = PreferencePosition.Middle,
                )
            }
            if (!viewModel.isDemoAccount.value) {
                settingsToggleItem(
                    checked = showCollectionsWithoutGrades,
                    onCheckedChange = {
                        showCollectionsWithoutGrades = it
                        put("showCollectionsWithoutGrades", it)
                    },
                    text = "Leistungen ohne Noten anzeigen",
                    icon = MaterialSymbols.Rounded.Disabled_visible,
                    position = PreferencePosition.Bottom,
                )
            }
            if (hasSecondaryTwo(viewModel)) {
                item(key = "abitur-settings") {
                    PreferenceCategory("Abitur", Modifier.padding(horizontal = 15.dp))
                }
                settingsToggleItem(
                    checked = abiturEnabled,
                    onCheckedChange = {
                        abiturEnabled = it
                        put("abiturEnabled", it)
                        if (it && showAbiturCard) viewModel.viewModelScope.launch { loadAbiData(viewModel) }
                    },
                    text = "Abiturrechner anzeigen",
                    icon = MaterialSymbols.Rounded.School,
                    position = PreferencePosition.Top,
                )
                item {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = "Regelwerk",
                        subtitle = currentAbiRuleSet(viewModel, abiConfig).name + if (abiConfig.ruleSetId == null) " (automatisch)" else "",
                        icon = MaterialSymbols.Rounded.Gavel,
                        enabled = abiturEnabled,
                        onClick = {
                            settingsViewModel.showAbiRuleSetDialog = true
                            vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                        },
                        position = PreferencePosition.Middle,
                    )
                }
                item {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = "Leistungskurse",
                        subtitle = abiSubjectNames(viewModel, abiConfig.leistungskurse.orEmpty()).joinToString().ifEmpty { "Nicht festgelegt" },
                        icon = MaterialSymbols.Rounded.Workspace_premium,
                        enabled = abiturEnabled,
                        onClick = {
                            settingsViewModel.showAbiLeistungskursDialog = true
                            vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                        },
                        position = PreferencePosition.Middle,
                    )
                }
                settingsToggleItem(
                    checked = abiConfig.roundHalfYears,
                    onCheckedChange = {
                        abiConfig = abiConfig.copy(roundHalfYears = it)
                        if (!viewModel.isDemoAccount.value) put("abiConfig_${viewModel.studentId.value}", abiConfig)
                    },
                    text = "Halbjahrespunkte runden",
                    icon = MaterialSymbols.Rounded.Calculate,
                    enabled = abiturEnabled,
                    position = PreferencePosition.Middle,
                )
                item {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = "Fächer zuordnen",
                        subtitle = "Fachgruppen für die Belegungsregeln",
                        icon = MaterialSymbols.Rounded.Workspaces,
                        enabled = abiturEnabled,
                        onClick = {
                            settingsViewModel.showAbiSubjectGroupDialog = true
                            vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                        },
                        position = PreferencePosition.Middle,
                    )
                }
                item {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = "Abiturrechner zurücksetzen",
                        icon = MaterialSymbols.Rounded.Restart_alt,
                        enabled = abiturEnabled,
                        onClick = {
                            settingsViewModel.showAbiResetDialog = true
                            vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                        },
                        position = PreferencePosition.Bottom,
                    )
                }
            }
            item {
                PreferenceCategory("Stundenplan", Modifier.padding(horizontal = 15.dp))
            }
            settingsToggleItem(
                checked = timetableBlockViewEnabled,
                onCheckedChange = {
                    timetableBlockViewEnabled = it
                    put("timetableBlockViewEnabled", it)
                },
                text = "Blockansicht verwenden",
                icon = MaterialSymbols.Rounded.Auto_awesome_mosaic,
                position = PreferencePosition.Top,
            )
            if (!viewModel.isDemoAccount.value) {
                settingsToggleItem(
                    checked = showOnlyRelevantData,
                    onCheckedChange = {
                        showOnlyRelevantData = it
                        put("showOnlyRelevantData", it)
                    },
                    text = "Nur relevante Daten anzeigen",
                    icon = MaterialSymbols.Rounded.Filter_alt,
                    position = PreferencePosition.Middle,
                )
                settingsToggleItem(
                    checked = showAbsences,
                    onCheckedChange = {
                        showAbsences = it
                        put("showAbsences", it)

                        scope.launch {
                            if (it && viewModel.absences.isEmpty()) {
                                viewModel.loadYears()
                                viewModel.years.lastOrNull()?.let { year -> viewModel.loadAbsences(year.id.toString()) }
                            }
                        }
                    },
                    text = "Abwesenheits-Einträge anzeigen",
                    icon = MaterialSymbols.Rounded.How_to_reg,
                    position = PreferencePosition.Middle,
                )
            }
            settingsToggleItem(
                checked = showNotes,
                onCheckedChange = {
                    showNotes = it
                    put("showNotes", it)
                },
                text = "Tages-Notizen anzeigen",
                icon = MaterialSymbols.Rounded.Article,
                position = PreferencePosition.Middle,
            )
            settingsToggleItem(
                checked = homeworkEnabled,
                onCheckedChange = {
                    homeworkEnabled = it
                    viewModel.homeworkSyncSettings.homeworkEnabled = it
                    put("homeworkEnabled", it)
                },
                text = "Hausaufgabenheft aktivieren",
                icon = MaterialSymbols.Rounded.Task_alt,
                position = PreferencePosition.Middle,
            )
            settingsToggleItem(
                checked = homeworkGoogleSyncEnabled,
                onCheckedChange = { enabled ->
                    scope.launch {
                        settingsViewModel.homeworkSyncInProgress = true
                        try {
                            if (enabled) {
                                homeworkGoogleSyncEnabled = viewModel.connectGoogleCalendarForHomework()
                                if (homeworkGoogleSyncEnabled) {
                                    showReminderInfoDialog.value = true
                                    viewModel.syncHomeworkNow()
                                }
                            } else {
                                viewModel.disconnectGoogleCalendarForHomework()
                                homeworkGoogleSyncEnabled = false
                            }
                            put("homeworkGoogleSyncEnabled", homeworkGoogleSyncEnabled)
                        } finally {
                            settingsViewModel.homeworkSyncInProgress = false
                        }
                    }
                },
                text = "Eingetragenes mit Google Kalender synchronisieren",
                icon = GoogleCalendar,
                onIconClick = { openGoogleCalendar() },
                iconContentDescription = "Google Kalender öffnen",
                enabled = homeworkEnabled,
                position = if (homeworkGoogleSyncEnabled) PreferencePosition.Middle else PreferencePosition.Bottom,
            )
            if (homeworkGoogleSyncEnabled) {
                item {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = "Jetzt synchronisieren",
                        icon = MaterialSymbols.Rounded.Sync,
                        enabled = homeworkEnabled && !settingsViewModel.homeworkSyncInProgress,
                        onClick = {
                            scope.launch {
                                settingsViewModel.homeworkSyncInProgress = true
                                try {
                                    viewModel.syncHomeworkNow()
                                } finally {
                                    settingsViewModel.homeworkSyncInProgress = false
                                }
                            }
                            vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                        },
                        position = PreferencePosition.Bottom,
                        trailingContent =
                            if (settingsViewModel.homeworkSyncInProgress) {
                                { CircularWavyProgressIndicator(Modifier.size(32.dp)) }
                            } else {
                                null
                            },
                    )
                }
            }
            if (isBesteSchuleWebViewSupported && !viewModel.isDemoAccount.value) {
                item {
                    PreferenceCategory("beste.schule-Webseite", Modifier.padding(horizontal = 15.dp))
                }
                settingsToggleItem(
                    checked = websiteDesignEnabled,
                    onCheckedChange = {
                        websiteDesignEnabled = it
                        put("websiteDesignEnabled", it)
                    },
                    text = "An das App-Design anpassen",
                    icon = MaterialSymbols.Rounded.Palette,
                    position = PreferencePosition.Top,
                )
                settingsToggleItem(
                    checked = websiteBackgroundEnabled,
                    onCheckedChange = {
                        websiteBackgroundEnabled = it
                        put("websiteBackgroundEnabled", it)
                    },
                    text = "App-Hintergrund durchscheinen lassen",
                    icon = MaterialSymbols.Rounded.Wallpaper,
                    enabled = websiteDesignEnabled,
                    position = PreferencePosition.Bottom,
                )
            }
            if (!viewModel.isDemoAccount.value) {
//                [beste.schule currently doesn't return the needed data]
//
//                item {
//                    PreferenceCategory("Fächer und Lehrer", Modifier.padding(horizontal = 15.dp))
//                }
//                settingsToggleItem(
//                    checked = showAllSubjects,
//                    onCheckedChange = {
//                        showAllSubjects = it
//                        put("showAllSubjects", it)
//                    },
//                    text = "Alle Fächer der Schule anzeigen",
//                    icon = MaterialSymbols.Rounded.Subject,
//                )
                item {
                    PreferenceCategory("Allgemein", Modifier.padding(horizontal = 15.dp))
                }
                settingsToggleItem(
                    checked = showTeachersWithFirstname,
                    onCheckedChange = {
                        showTeachersWithFirstname = it
                        put("showTeachersWithFirstname", it)
                    },
                    text = "Lehrer mit Vornamen anzeigen",
                    icon = MaterialSymbols.Rounded.Title,
                )
            }
            if (biometricAuthentificationAvailable) {
                item {
                    PreferenceCategory("Sicherheit", Modifier.padding(horizontal = 15.dp))
                }
                settingsToggleItem(
                    checked = requireBiometricAuthentification,
                    onCheckedChange = {
                        if (it) {
                            KSafeBiometrics.verifyBiometricDirect(
                                (if (getExactPlatform() == ExactPlatform.MACOS) "eine Bestätigung" else "Bestätige") +
                                    ", um die biometrische Authentifizierung beim Start zu aktivieren",
                            ) { isSuccessful ->
                                if (isSuccessful) {
                                    requireBiometricAuthentification = it
                                    putSecure("requireBiometricAuthentification", it)
                                }
                            }
                        } else {
                            requireBiometricAuthentification = it
                            putSecure("requireBiometricAuthentification", it)
                        }
                    },
                    text = "Biometrische Authentifizierung erforderlich",
                    icon = MaterialSymbols.Rounded.Lock,
                )
            }
            if (!viewModel.isDemoAccount.value && viewModel.offlineCacheAvailable) {
                item {
                    PreferenceCategory("Speicher", Modifier.padding(horizontal = 15.dp))
                }
                item {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = "Offline-Daten leeren",
                        subtitle =
                            offlineCacheSize?.let {
                                "${(it / 1_000_000f).roundToDecimals(2).toString().replace('.', ',')} MB an zuletzt geladenen beste.schule-Daten"
                            } ?: "Größe der zuletzt geladenen beste.schule-Daten wird ermittelt",
                        icon = MaterialSymbols.Rounded.Delete_sweep,
                        enabled = !settingsViewModel.cacheClearInProgress,
                        onClick = {
                            scope.launch {
                                settingsViewModel.cacheClearInProgress = true
                                try {
                                    viewModel.clearOfflineCache()
                                    offlineCacheSize = viewModel.offlineCacheSize()
                                } finally {
                                    settingsViewModel.cacheClearInProgress = false
                                }
                            }
                            vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                        },
                        position = PreferencePosition.Single,
                        trailingContent =
                            if (settingsViewModel.cacheClearInProgress) {
                                { CircularWavyProgressIndicator(Modifier.size(32.dp)) }
                            } else {
                                null
                            },
                    )
                }
            }
            item {
                PreferenceCategory("Datensicherung", Modifier.padding(horizontal = 15.dp))
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = "Daten als JSON exportieren",
                    icon = MaterialSymbols.Rounded.File_export,
                    onClick = {
                        settingsViewModel.showExportConfigDialog = true
                        vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                    },
                    position = PreferencePosition.Top,
                )
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = "Daten aus JSON wiederherstellen",
                    icon = MaterialSymbols.Rounded.Settings_backup_restore,
                    onClick = {
                        vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                        scope.launch {
                            settingsViewModel.importJson(
                                viewModel = viewModel,
                                applyHomeworkTypes = { types, colors ->
                                    homeworkTypes = types.distinct()
                                    homeworkTypeColors = colors.filterKeys { key -> homeworkTypes.any { it.value == key } }
                                    put("homeworkTypes", homeworkTypes.map(HomeworkType::value))
                                    put("homeworkTypeColors", homeworkTypeColors)
                                },
                                applyAbiConfig = {
                                    abiConfig = it
                                    if (!viewModel.isDemoAccount.value) put("abiConfig_${viewModel.studentId.value}", it)
                                },
                            ) { appSettings ->
                                useSystemIsDark = appSettings.useSystemIsDark
                                isDark = appSettings.isDark
                                useCustomColorScheme = appSettings.useCustomColorScheme
                                animationsEnabled = appSettings.animationsEnabled
                                scrollZoomAnimationEnabled = appSettings.scrollZoomAnimationEnabled
                                blurEnabled = appSettings.blurEnabled && HazeBlurDefaults.isBlurEnabledByDefault()
                                backgroundEnabled = appSettings.backgroundEnabled
                                hapticsEnabled = appSettings.hapticsEnabled
                                showGreetings = appSettings.showGreetings
                                showNewestGrades = appSettings.showNewestGrades
                                newestGradesCount = appSettings.newestGradesCount.coerceIn(1, 10)
                                showCurrentLesson = appSettings.showCurrentLesson
                                mergeSchoolDayLessons = appSettings.mergeSchoolDayLessons
                                showYearProgress = appSettings.showYearProgress
                                showUsageHints = appSettings.showUsageHints
                                showGradeHistory = appSettings.showGradeHistory
                                showReadMarking = appSettings.showReadMarking
                                gradeAverageEnabled = appSettings.gradeAverageEnabled
                                gradeAverageUseWeighting = appSettings.gradeAverageUseWeighting
                                showAllSubjects = appSettings.showAllSubjects
                                showCollectionsWithoutGrades = appSettings.showCollectionsWithoutGrades
                                abiturEnabled = appSettings.abiturEnabled
                                showAbiturCard = appSettings.showAbiturCard
                                showAbsences = appSettings.showAbsences
                                showNotes = appSettings.showNotes
                                timetableBlockViewEnabled = appSettings.timetableBlockViewEnabled ?: true
                                homeworkEnabled = appSettings.homeworkEnabled ?: true
                                viewModel.homeworkSyncSettings.homeworkEnabled = homeworkEnabled
                                showTeachersWithFirstname = appSettings.showTeachersWithFirstname
                                showWebsiteShortcuts = appSettings.showWebsiteShortcuts ?: true
                                websiteDesignEnabled = appSettings.websiteDesignEnabled ?: true
                                websiteBackgroundEnabled = appSettings.websiteBackgroundEnabled ?: true
                                showOnlyRelevantData = appSettings.showOnlyRelevantData
                                notificationsEnabled = appSettings.gradeNotificationsEnabled
                                notificationIntervalMinutes = appSettings.gradeNotificationsIntervalMinutes
                                notificationsWifiOnly = appSettings.gradeNotificationsWifiOnly
                                notificationsShowGrades = appSettings.gradeNotificationsShowGrades
                                timetableNotificationsEnabled = appSettings.timetableNotificationsEnabled
                                timetableNotificationsLookahead = appSettings.timetableNotificationsLookahead
                                timetableNotificationsNextWeekFrom = appSettings.timetableNotificationsNextWeekFrom
                                timetableNotificationsTypes = appSettings.timetableNotificationsTypes ?: TimetableNotificationEngine.defaultTypes
                                timetableNotificationsDetailLimit = appSettings.timetableNotificationsDetailLimit
                                requireBiometricAuthentification = appSettings.requireBiometricAuthentification
                                homeCardOrder = resolveHomeCardOrder(appSettings.homeCardOrder)
                                put("useSystemIsDark", appSettings.useSystemIsDark)
                                put("isDark", appSettings.isDark)
                                put("useCustomColorScheme", appSettings.useCustomColorScheme)
                                put("animationsEnabled", appSettings.animationsEnabled)
                                put("scrollZoomAnimationEnabled", appSettings.scrollZoomAnimationEnabled)
                                put("blurEnabled", appSettings.blurEnabled && HazeBlurDefaults.isBlurEnabledByDefault())
                                put("backgroundEnabled", appSettings.backgroundEnabled)
                                put("hapticsEnabled", appSettings.hapticsEnabled)
                                put("showGreetings", appSettings.showGreetings)
                                put("showNewestGrades", appSettings.showNewestGrades)
                                put("newestGradesCount", newestGradesCount)
                                put("showCurrentLesson", appSettings.showCurrentLesson)
                                put("mergeSchoolDayLessons", appSettings.mergeSchoolDayLessons)
                                put("showYearProgress", appSettings.showYearProgress)
                                put("showUsageHints", appSettings.showUsageHints)
                                put("showGradeHistory", appSettings.showGradeHistory)
                                put("showReadMarking", appSettings.showReadMarking)
                                put("gradeAverageEnabled", appSettings.gradeAverageEnabled)
                                put("gradeAverageUseWeighting", appSettings.gradeAverageUseWeighting)
                                put("showAllSubjects", appSettings.showAllSubjects)
                                put("showCollectionsWithoutGrades", appSettings.showCollectionsWithoutGrades)
                                put("abiturEnabled", appSettings.abiturEnabled)
                                put("showAbiturCard", appSettings.showAbiturCard)
                                put("showAbsences", appSettings.showAbsences)
                                put("showNotes", appSettings.showNotes)
                                put("timetableBlockViewEnabled", timetableBlockViewEnabled)
                                put("homeworkEnabled", homeworkEnabled)
                                put("showTeachersWithFirstname", appSettings.showTeachersWithFirstname)
                                put("showWebsiteShortcuts", showWebsiteShortcuts)
                                put("websiteDesignEnabled", websiteDesignEnabled)
                                put("websiteBackgroundEnabled", websiteBackgroundEnabled)
                                put("showOnlyRelevantData", appSettings.showOnlyRelevantData)
                                put("gradeNotificationsEnabled", appSettings.gradeNotificationsEnabled)
                                put("gradeNotificationsIntervalMinutes", appSettings.gradeNotificationsIntervalMinutes)
                                put("gradeNotificationsWifiOnly", appSettings.gradeNotificationsWifiOnly)
                                put("gradeNotificationsShowGrades", appSettings.gradeNotificationsShowGrades)
                                put("timetableNotificationsEnabled", appSettings.timetableNotificationsEnabled)
                                put("timetableNotificationsLookahead", appSettings.timetableNotificationsLookahead)
                                put("timetableNotificationsNextWeekFrom", appSettings.timetableNotificationsNextWeekFrom)
                                put("timetableNotificationsTypes", timetableNotificationsTypes)
                                put("timetableNotificationsDetailLimit", appSettings.timetableNotificationsDetailLimit)
                                putSecure("requireBiometricAuthentification", appSettings.requireBiometricAuthentification)
                                put("homeCardOrder", appSettings.homeCardOrder)
                                scope.launch {
                                    if ((notificationsEnabled || timetableNotificationsEnabled) && GradeNotifications.isSupported && !GradeNotifications.requestPermission()) {
                                        notificationsEnabled = false
                                        timetableNotificationsEnabled = false
                                        put("gradeNotificationsEnabled", false)
                                        put("timetableNotificationsEnabled", false)
                                        showNotificationPermissionDialog.value = true
                                    }
                                    GradeNotifications.onSettingsUpdated()
                                }
                            }
                        }
                    },
                    position = PreferencePosition.Bottom,
                )
            }
            item {
                PreferenceCategory("Account", Modifier.padding(horizontal = 15.dp))
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = "Angemeldet als ${viewModel.user.value?.username ?: "Unbekannt"}",
                    subtitle = remember { if (authToken.isEmpty()) "(Temporär angemeldet)" else "(Anmeldung gespeichert)" },
                    icon = MaterialSymbols.Rounded.Account_circle,
                    position = PreferencePosition.Top,
                )
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = "Abmelden",
                    icon = MaterialSymbols.Rounded.Logout,
                    onClick = {
                        hideNativeInterop()
                        scope.launch {
                            viewModel.logout { uriHandler.openUri("https://beste.schule/me/passport") }
                            onNavigateToLogin()
                        }
                        vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                    },
                    position = PreferencePosition.Bottom,
                )
            }
            item {
                PreferenceCategory("Über", Modifier.padding(horizontal = 15.dp))
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = "Quellcode auf GitHub",
                    subtitle = "HansHolz09/Beste-Noten-App",
                    icon = Github,
                    onClick = {
                        uriHandler.openUri("https://github.com/HansHolz09/Beste-Noten-App")
                        vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                    },
                    position = PreferencePosition.Top,
                )
            }
            if (StoreReview.isSupported) {
                item {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = "App bewerten",
                        icon = MaterialSymbols.Rounded.Star,
                        onClick = {
                            storeReviewManager?.openReviewPage()
                            vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                        },
                        position = PreferencePosition.Middle,
                    )
                }
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = "Open-Source-Lizenzen",
                    icon = MaterialSymbols.Rounded.Local_library,
                    onClick = {
                        settingsViewModel.showLicenseDialog = true
                        vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                    },
                    position = PreferencePosition.Middle,
                )
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = "Datenschutzerklärung",
                    icon = MaterialSymbols.Rounded.Privacy_tip,
                    onClick = {
                        uriHandler.openUri("https://github.com/HansHolz09/Beste-Noten-App/blob/main/PRIVACY.md")
                        vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                    },
                    position = PreferencePosition.Middle,
                )
            }
            item {
                var tapCount by remember { mutableStateOf(0) }
                val func = {
                    tapCount++
                    if (tapCount % 7 == 0) {
                        globalEasterEgg?.invoke("fireworks") ?: run { settingsViewModel.showConfetti = true }
                    } else {
                        vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                    }
                }
                val onClick: (() -> Unit)? = if (globalEasterEgg != null || !settingsViewModel.showConfetti) func else null
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = "Beste-Noten-App",
                    subtitle = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    icon = MaterialSymbols.Rounded.Info,
                    onClick = onClick,
                    position = PreferencePosition.Bottom,
                )
            }
            item {
                Spacer(Modifier.height(12.dp))
            }
        }
        topAppBarBackground(innerPadding.calculateTopPadding())
    }

    ExportConfigDialog(settingsViewModel, viewModel)
    AbiturSettingsDialogs(settingsViewModel, viewModel)
    LibrariesDialog(settingsViewModel)
    TimetableNotificationTypesDialog(settingsViewModel, viewModel)
    if (globalEasterEgg == null) ConfettiEasterEgg(settingsViewModel)
    InfoDialog(
        visible = showReminderInfoDialog,
        title = "Erinnerungen laufen über Google Kalender",
        message =
            buildAnnotatedString {
                append("Erinnerungen werden nicht über diese App gesendet. ")
                if (getPlatform() in listOf(Platform.ANDROID, Platform.IOS)) {
                    append("Um Benachrichtigungen für Hausaufgaben zu erhalten, bitte die ")
                    withLink(
                        LinkAnnotation.Clickable("open_google_calendar") {
                            vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                            openGoogleCalendar()
                        },
                    ) {
                        append("Google-Kalender-App")
                    }
                    append(" mit dem verknüpften Google-Konto installiert haben und die Berechtigung für Benachrichtigungen gewähren.")
                } else {
                    append("Um Benachrichtigungen für Hausaufgaben zu erhalten, bitte die Google-Kalender-App")
                    append(" mit dem verknüpften Google-Konto auf einem mobilen Gerät installiert haben.")
                }
            },
    )
    InfoDialog(
        visible = showIosNotificationInfoDialog,
        title = "Benachrichtigungen können sich verzögern",
        message =
            buildAnnotatedString {
                append("${if (getExactPlatform() == ExactPlatform.IPADOS) "iPadOS" else "iOS"} bestimmt selbst, wann die App im Hintergrund nach Neuigkeiten sucht. ")
                append("Das eingestellte Intervall ist daher nur ein Richtwert.\n\n")
                append("Damit Benachrichtigungen ankommen, darf die App im Hintergrund nicht geschlossen, also nicht in der App-Übersicht nach oben weggewischt werden.")
            },
    )
    InfoDialog(
        visible = showNotificationPermissionDialog,
        title = "Benachrichtigungen nicht erlaubt",
        message =
            buildAnnotatedString {
                append("Benachrichtigungen sind für diese App derzeit nicht erlaubt. Um Benachrichtigungen zu erhalten, bitte die Berechtigung in den ")
                withLink(
                    LinkAnnotation.Clickable("open_notification_settings") {
                        vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                        GradeNotifications.openSystemSettings()
                    },
                ) {
                    append("Systemeinstellungen")
                }
                append(" erteilen und die Option anschließend erneut aktivieren.")
            },
    )
}
