package com.hansholz.bestenotenapp.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.action_log_out
import bestenotenapp.composeapp.generated.resources.nav_grades
import bestenotenapp.composeapp.generated.resources.nav_home
import bestenotenapp.composeapp.generated.resources.nav_settings
import bestenotenapp.composeapp.generated.resources.nav_timetable
import bestenotenapp.composeapp.generated.resources.settings_abitur_advanced_courses
import bestenotenapp.composeapp.generated.resources.settings_abitur_advanced_courses_none
import bestenotenapp.composeapp.generated.resources.settings_abitur_assign_subjects
import bestenotenapp.composeapp.generated.resources.settings_abitur_assign_subjects_description
import bestenotenapp.composeapp.generated.resources.settings_abitur_reset
import bestenotenapp.composeapp.generated.resources.settings_abitur_round_semesters
import bestenotenapp.composeapp.generated.resources.settings_abitur_rule_set
import bestenotenapp.composeapp.generated.resources.settings_abitur_rule_set_automatic
import bestenotenapp.composeapp.generated.resources.settings_abitur_thirteen_years
import bestenotenapp.composeapp.generated.resources.settings_animations
import bestenotenapp.composeapp.generated.resources.settings_background_graphics
import bestenotenapp.composeapp.generated.resources.settings_biometrics_reason
import bestenotenapp.composeapp.generated.resources.settings_biometrics_reason_macos
import bestenotenapp.composeapp.generated.resources.settings_blur_effect
import bestenotenapp.composeapp.generated.resources.settings_calculate_averages
import bestenotenapp.composeapp.generated.resources.settings_category_abitur
import bestenotenapp.composeapp.generated.resources.settings_category_about
import bestenotenapp.composeapp.generated.resources.settings_category_account
import bestenotenapp.composeapp.generated.resources.settings_category_backup
import bestenotenapp.composeapp.generated.resources.settings_category_general
import bestenotenapp.composeapp.generated.resources.settings_category_notifications
import bestenotenapp.composeapp.generated.resources.settings_category_personalization
import bestenotenapp.composeapp.generated.resources.settings_category_security
import bestenotenapp.composeapp.generated.resources.settings_category_storage
import bestenotenapp.composeapp.generated.resources.settings_category_website
import bestenotenapp.composeapp.generated.resources.settings_check_interval
import bestenotenapp.composeapp.generated.resources.settings_check_interval_current
import bestenotenapp.composeapp.generated.resources.settings_clear_offline_data
import bestenotenapp.composeapp.generated.resources.settings_dark_mode
import bestenotenapp.composeapp.generated.resources.settings_dark_mode_dark
import bestenotenapp.composeapp.generated.resources.settings_dark_mode_light
import bestenotenapp.composeapp.generated.resources.settings_dark_mode_system
import bestenotenapp.composeapp.generated.resources.settings_device_sync
import bestenotenapp.composeapp.generated.resources.settings_device_sync_categories
import bestenotenapp.composeapp.generated.resources.settings_device_sync_delete
import bestenotenapp.composeapp.generated.resources.settings_disabled_in_system_settings
import bestenotenapp.composeapp.generated.resources.settings_enable_homework
import bestenotenapp.composeapp.generated.resources.settings_export
import bestenotenapp.composeapp.generated.resources.settings_google_calendar_app
import bestenotenapp.composeapp.generated.resources.settings_google_calendar_open
import bestenotenapp.composeapp.generated.resources.settings_google_calendar_sync
import bestenotenapp.composeapp.generated.resources.settings_grade_notifications
import bestenotenapp.composeapp.generated.resources.settings_haptic_feedback
import bestenotenapp.composeapp.generated.resources.settings_import
import bestenotenapp.composeapp.generated.resources.settings_licenses
import bestenotenapp.composeapp.generated.resources.settings_logged_in_as
import bestenotenapp.composeapp.generated.resources.settings_logged_in_as_unknown
import bestenotenapp.composeapp.generated.resources.settings_login_saved
import bestenotenapp.composeapp.generated.resources.settings_login_temporary
import bestenotenapp.composeapp.generated.resources.settings_menu
import bestenotenapp.composeapp.generated.resources.settings_merge_school_day_lessons
import bestenotenapp.composeapp.generated.resources.settings_newest_grades_count
import bestenotenapp.composeapp.generated.resources.settings_newest_grades_count_slider
import bestenotenapp.composeapp.generated.resources.settings_notification_delay_info
import bestenotenapp.composeapp.generated.resources.settings_notification_delay_message_ios
import bestenotenapp.composeapp.generated.resources.settings_notification_delay_message_ipados
import bestenotenapp.composeapp.generated.resources.settings_notification_delay_title
import bestenotenapp.composeapp.generated.resources.settings_notification_permission_link
import bestenotenapp.composeapp.generated.resources.settings_notification_permission_message
import bestenotenapp.composeapp.generated.resources.settings_notification_permission_title
import bestenotenapp.composeapp.generated.resources.settings_notification_student
import bestenotenapp.composeapp.generated.resources.settings_notifications_show_grades
import bestenotenapp.composeapp.generated.resources.settings_notifications_show_points
import bestenotenapp.composeapp.generated.resources.settings_notifications_wifi_only
import bestenotenapp.composeapp.generated.resources.settings_offline_data_size
import bestenotenapp.composeapp.generated.resources.settings_offline_data_size_loading
import bestenotenapp.composeapp.generated.resources.settings_open_system_settings
import bestenotenapp.composeapp.generated.resources.settings_privacy_policy
import bestenotenapp.composeapp.generated.resources.settings_rate_app
import bestenotenapp.composeapp.generated.resources.settings_reminder_info_mobile
import bestenotenapp.composeapp.generated.resources.settings_reminder_info_other
import bestenotenapp.composeapp.generated.resources.settings_reminder_info_title
import bestenotenapp.composeapp.generated.resources.settings_require_biometrics
import bestenotenapp.composeapp.generated.resources.settings_scroll_zoom_animation
import bestenotenapp.composeapp.generated.resources.settings_show_abitur_calculator
import bestenotenapp.composeapp.generated.resources.settings_show_abitur_card
import bestenotenapp.composeapp.generated.resources.settings_show_absences
import bestenotenapp.composeapp.generated.resources.settings_show_collections_without_grades
import bestenotenapp.composeapp.generated.resources.settings_show_current_school_day
import bestenotenapp.composeapp.generated.resources.settings_show_grade_history
import bestenotenapp.composeapp.generated.resources.settings_show_greetings
import bestenotenapp.composeapp.generated.resources.settings_show_newest_grades
import bestenotenapp.composeapp.generated.resources.settings_show_notes
import bestenotenapp.composeapp.generated.resources.settings_show_only_relevant_data
import bestenotenapp.composeapp.generated.resources.settings_show_read_marking
import bestenotenapp.composeapp.generated.resources.settings_show_teacher_first_names
import bestenotenapp.composeapp.generated.resources.settings_show_usage_hints
import bestenotenapp.composeapp.generated.resources.settings_show_website_shortcuts
import bestenotenapp.composeapp.generated.resources.settings_show_year_progress
import bestenotenapp.composeapp.generated.resources.settings_source_code
import bestenotenapp.composeapp.generated.resources.settings_sync_now
import bestenotenapp.composeapp.generated.resources.settings_system_colors
import bestenotenapp.composeapp.generated.resources.settings_timetable_detail_limit
import bestenotenapp.composeapp.generated.resources.settings_timetable_detail_limit_all
import bestenotenapp.composeapp.generated.resources.settings_timetable_detail_limit_changes
import bestenotenapp.composeapp.generated.resources.settings_timetable_detail_limit_separate
import bestenotenapp.composeapp.generated.resources.settings_timetable_detail_limit_summary
import bestenotenapp.composeapp.generated.resources.settings_timetable_lookahead
import bestenotenapp.composeapp.generated.resources.settings_timetable_lookahead_days
import bestenotenapp.composeapp.generated.resources.settings_timetable_lookahead_today
import bestenotenapp.composeapp.generated.resources.settings_timetable_lookahead_tomorrow
import bestenotenapp.composeapp.generated.resources.settings_timetable_lookahead_week
import bestenotenapp.composeapp.generated.resources.settings_timetable_next_week
import bestenotenapp.composeapp.generated.resources.settings_timetable_next_week_from
import bestenotenapp.composeapp.generated.resources.settings_timetable_next_week_never
import bestenotenapp.composeapp.generated.resources.settings_timetable_notification_types
import bestenotenapp.composeapp.generated.resources.settings_timetable_notification_types_none
import bestenotenapp.composeapp.generated.resources.settings_timetable_notifications
import bestenotenapp.composeapp.generated.resources.settings_use_block_view
import bestenotenapp.composeapp.generated.resources.settings_use_weightings
import bestenotenapp.composeapp.generated.resources.settings_version
import bestenotenapp.composeapp.generated.resources.settings_website_background
import bestenotenapp.composeapp.generated.resources.settings_website_design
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
import com.composables.icons.materialsymbols.rounded.Checklist
import com.composables.icons.materialsymbols.rounded.Dark_mode
import com.composables.icons.materialsymbols.rounded.Date_range
import com.composables.icons.materialsymbols.rounded.Delete
import com.composables.icons.materialsymbols.rounded.Delete_sweep
import com.composables.icons.materialsymbols.rounded.Density_small
import com.composables.icons.materialsymbols.rounded.Devices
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
import com.hansholz.bestenotenapp.main.LocalGradeNotificationIntervalMinutes
import com.hansholz.bestenotenapp.main.LocalGradeNotificationsEnabled
import com.hansholz.bestenotenapp.main.LocalGradeNotificationsShowGrades
import com.hansholz.bestenotenapp.main.LocalGradeNotificationsWifiOnly
import com.hansholz.bestenotenapp.main.LocalGradeWeightings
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
import com.hansholz.bestenotenapp.sync.title
import com.hansholz.bestenotenapp.theme.LocalAnimationsEnabled
import com.hansholz.bestenotenapp.theme.LocalBlurEnabled
import com.hansholz.bestenotenapp.theme.LocalIsDark
import com.hansholz.bestenotenapp.theme.LocalSupportsCustomColorScheme
import com.hansholz.bestenotenapp.theme.LocalSystemAccessibility
import com.hansholz.bestenotenapp.theme.LocalUseCustomColorScheme
import com.hansholz.bestenotenapp.theme.LocalUseSystemIsDark
import com.hansholz.bestenotenapp.utils.LocalFormats
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.formateInterval
import com.hansholz.bestenotenapp.utils.openGoogleCalendar
import com.hansholz.bestenotenapp.utils.resolve
import com.hansholz.bestenotenapp.utils.roundToDecimals
import com.hansholz.bestenotenapp.utils.secondaryStage
import dev.chrisbanes.haze.blur.HazeBlurDefaults
import dev.chrisbanes.haze.hazeSource
import eu.anifantakis.lib.ksafe.biometrics.KSafeBiometrics
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun Settings(
    viewModel: ViewModel,
    onNavigateToLogin: suspend () -> Unit,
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
    var gradeWeightings by LocalGradeWeightings.current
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
    val deviceSyncEnabled = viewModel.deviceSync.state.enabled
    val nativeComponentsEnabled = LocalNativeComponentsEnabled.current.value
    val biometricAuthentificationAvailable = LocalBiometricAuthenticationAvailable.current
    val authToken by secureMutableStateOf("", "authToken")
    val gradeAverageCalculator = remember { GradeAverageCalculator() }
    val showReminderInfoDialog = remember { mutableStateOf(false) }
    val showNotificationPermissionDialog = remember { mutableStateOf(false) }
    val multipleStudents =
        viewModel.user.value
            ?.students
            .orEmpty()
            .size > 1
    val hasNotificationInfo = getPlatform() == Platform.IOS || multipleStudents
    val notificationInfoKey = if (multipleStudents) "studentNotificationInfoSeen" else "iosNotificationInfoSeen"
    val showNotificationInfoDialog = remember { mutableStateOf(false) }
    var notificationInfoSeen by remember(notificationInfoKey) { mutableStateOf(get(notificationInfoKey, false)) }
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
        title = stringResource(Res.string.nav_settings),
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
                    contentDescription = stringResource(Res.string.settings_menu),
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
        val formats = LocalFormats.current
        val disabledInSystemSettingsLabel = stringResource(Res.string.settings_disabled_in_system_settings)
        val newestGradesCountLabel = stringResource(Res.string.settings_newest_grades_count, newestGradesCount)
        val biometricsReason =
            stringResource(if (getExactPlatform() == ExactPlatform.MACOS) Res.string.settings_biometrics_reason_macos else Res.string.settings_biometrics_reason)
        LazyColumn(
            state = listState,
            modifier = Modifier.hazeSource(viewModel.hazeBackgroundState, key = currentHazeSourceKey()).hazeSourceTopFade().stagedHeight(),
            contentPadding = innerPadding,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                PreferenceCategory(stringResource(Res.string.settings_category_personalization), Modifier.padding(horizontal = 15.dp))
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = stringResource(Res.string.settings_dark_mode),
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
                                    contentDescription = stringResource(Res.string.settings_dark_mode_system),
                                )
                            }
                            FilledIconToggleButton(
                                checked = selectedAppearance == 1,
                                onCheckedChange = { appearanceActions[1]() },
                                shapes = IconButtonDefaults.toggleableShapes(),
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Light_mode,
                                    contentDescription = stringResource(Res.string.settings_dark_mode_light),
                                )
                            }
                            FilledIconToggleButton(
                                checked = selectedAppearance == 2,
                                onCheckedChange = { appearanceActions[2]() },
                                shapes = IconButtonDefaults.toggleableShapes(),
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Dark_mode,
                                    contentDescription = stringResource(Res.string.settings_dark_mode_dark),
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
                    text = Res.string.settings_system_colors,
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
                    text = Res.string.settings_animations,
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
                text = Res.string.settings_scroll_zoom_animation,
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
                        text = Res.string.settings_blur_effect,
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
                text = Res.string.settings_background_graphics,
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
                    text = Res.string.settings_haptic_feedback,
                    subtitle = disabledInSystemSettingsLabel.takeIf { !systemHapticsEnabled },
                    icon = MaterialSymbols.Rounded.Vibration,
                    enabled = systemHapticsEnabled,
                    position = PreferencePosition.Bottom,
                    hapticsEnabled = false,
                )
            }
            if (GradeNotifications.isSupported) {
                item {
                    PreferenceCategory(stringResource(Res.string.settings_category_notifications), Modifier.padding(horizontal = 15.dp))
                }
                settingsToggleItem(
                    checked = notificationsEnabled,
                    onCheckedChange = {
                        scope.launch {
                            val enabled = it && GradeNotifications.requestPermission()
                            notificationsEnabled = enabled
                            if (it && !enabled) showNotificationPermissionDialog.value = true
                            if (enabled && hasNotificationInfo) showNotificationInfoDialog.value = true
                            if (!viewModel.isDemoAccount.value) {
                                put("gradeNotificationsEnabled", enabled)
                                GradeNotifications.onSettingsUpdated()
                            }
                        }
                    },
                    text = Res.string.settings_grade_notifications,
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
                    text =
                        if (viewModel.level.value?.secondaryStage() == SecondaryStage.TWO) {
                            Res.string.settings_notifications_show_points
                        } else {
                            Res.string.settings_notifications_show_grades
                        },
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
                                if (enabled && hasNotificationInfo) showNotificationInfoDialog.value = true
                                if (!viewModel.isDemoAccount.value) {
                                    put("timetableNotificationsEnabled", enabled)
                                    if (!enabled) TimetableNotificationEngine.clear()
                                    GradeNotifications.onSettingsUpdated()
                                }
                            }
                        },
                        text = Res.string.settings_timetable_notifications,
                        subtitle = disabledInSystemSettingsLabel.takeIf { timetableNotificationsEnabled && !timetableNotificationChannelEnabled },
                        icon = MaterialSymbols.Rounded.Edit_notifications,
                        onIconClick = GradeNotifications::openSystemSettings.takeIf { timetableNotificationsEnabled && !timetableNotificationChannelEnabled },
                        iconContentDescription = Res.string.settings_open_system_settings.takeIf { timetableNotificationsEnabled && !timetableNotificationChannelEnabled },
                        position = PreferencePosition.Middle,
                    )
                    item {
                        PreferenceItem(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            title = stringResource(Res.string.settings_timetable_notification_types),
                            subtitle =
                                TimetableNotificationEngine.selectableTypes
                                    .filter { it.name in timetableNotificationsTypes }
                                    .map { stringResource(it.label) }
                                    .joinToString()
                                    .ifEmpty { stringResource(Res.string.settings_timetable_notification_types_none) },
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
                        optionLabel = {
                            when (it) {
                                0 -> stringResource(Res.string.settings_timetable_lookahead_today)
                                1 -> stringResource(Res.string.settings_timetable_lookahead_tomorrow)
                                5 -> stringResource(Res.string.settings_timetable_lookahead_week)
                                else -> pluralStringResource(Res.plurals.settings_timetable_lookahead_days, it, it)
                            }
                        },
                        text = Res.string.settings_timetable_lookahead,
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
                        optionLabel = {
                            if (it == 0) {
                                stringResource(Res.string.settings_timetable_next_week_never)
                            } else {
                                stringResource(Res.string.settings_timetable_next_week_from, formats.weekday(DayOfWeek(it)))
                            }
                        },
                        text = Res.string.settings_timetable_next_week,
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
                                -1 -> stringResource(Res.string.settings_timetable_detail_limit_separate)
                                0 -> stringResource(Res.string.settings_timetable_detail_limit_summary)
                                Int.MAX_VALUE -> stringResource(Res.string.settings_timetable_detail_limit_all)
                                else -> pluralStringResource(Res.plurals.settings_timetable_detail_limit_changes, it, it)
                            }
                        },
                        text = Res.string.settings_timetable_detail_limit,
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
                    text = Res.string.settings_notifications_wifi_only,
                    icon = MaterialSymbols.Rounded.Wifi,
                    enabled = notificationsEnabled || timetableNotificationsEnabled,
                    position = PreferencePosition.Middle,
                )
                item {
                    val intervalOptions = listOf(15L, 30L, 60L, 120L, 360L, 720L, 1440L)
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = stringResource(Res.string.settings_check_interval),
                        subtitle = stringResource(Res.string.settings_check_interval_current, formateInterval(notificationIntervalMinutes)),
                        icon = MaterialSymbols.Rounded.Update,
                        enabled = notificationsEnabled || timetableNotificationsEnabled,
                        position = PreferencePosition.Bottom,
                        trailingContent = {
                            val warningColor by animateColorAsState(if (notificationInfoSeen) colorScheme.onSurfaceVariant else colorScheme.error)
                            EnhancedAnimatedVisibility(hasNotificationInfo && (notificationsEnabled || timetableNotificationsEnabled)) {
                                EnhancedIconButton(
                                    onClick = {
                                        showNotificationInfoDialog.value = true
                                        notificationInfoSeen = true
                                        put(notificationInfoKey, true)
                                    },
                                ) {
                                    Icon(
                                        imageVector = MaterialSymbols.Rounded.Warning,
                                        contentDescription = stringResource(Res.string.settings_notification_delay_info),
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
                                contentDescription = stringResource(Res.string.settings_check_interval),
                                stateDescription = formateInterval(notificationIntervalMinutes),
                                modifier = Modifier.fillMaxWidth().padding(start = 56.dp, end = 16.dp, bottom = 12.dp),
                                enabled = notificationsEnabled || timetableNotificationsEnabled,
                            )
                        },
                    )
                }
            }
            item {
                PreferenceCategory(stringResource(Res.string.nav_home), Modifier.padding(horizontal = 15.dp))
            }
            settingsToggleItem(
                checked = showGreetings,
                onCheckedChange = {
                    showGreetings = it
                    put("showGreetings", it)

                    viewModel.viewModelScope.launch {
                        if (it) viewModel.loadIntervals()
                    }
                },
                text = Res.string.settings_show_greetings,
                icon = MaterialSymbols.Rounded.Waving_hand,
                position = PreferencePosition.Top,
            )
            settingsToggleItem(
                checked = showNewestGrades,
                onCheckedChange = {
                    showNewestGrades = it
                    put("showNewestGrades", it)

                    viewModel.viewModelScope.launch {
                        if (it) viewModel.loadGradeCollections()
                    }
                },
                text = Res.string.settings_show_newest_grades,
                icon = MaterialSymbols.Rounded.Fiber_new,
                position = PreferencePosition.Middle,
                subtitle = newestGradesCountLabel,
                bottomContent = {
                    EnhancedSlider(
                        value = newestGradesCount,
                        onValueChange = {
                            newestGradesCount = it
                            put("newestGradesCount", it)
                        },
                        valueRange = 1..10,
                        contentDescription = stringResource(Res.string.settings_newest_grades_count_slider),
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
                    text = Res.string.settings_show_abitur_card,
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

                    viewModel.viewModelScope.launch {
                        if (it && viewModel.currentJournalDay.value == null) {
                            viewModel.getJournalWeek()
                        }
                    }
                },
                text = Res.string.settings_show_current_school_day,
                icon = MaterialSymbols.Rounded.Format_list_bulleted,
                position = PreferencePosition.Middle,
            )
            settingsToggleItem(
                checked = mergeSchoolDayLessons,
                onCheckedChange = {
                    mergeSchoolDayLessons = it
                    put("mergeSchoolDayLessons", it)
                },
                text = Res.string.settings_merge_school_day_lessons,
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

                        viewModel.viewModelScope.launch {
                            if (it) viewModel.loadIntervals()
                        }
                    },
                    text = Res.string.settings_show_year_progress,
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
                    text = Res.string.settings_show_website_shortcuts,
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
                text = Res.string.settings_show_usage_hints,
                icon = MaterialSymbols.Rounded.Touch_app,
                position = PreferencePosition.Bottom,
            )
            item {
                PreferenceCategory(stringResource(Res.string.nav_grades), Modifier.padding(horizontal = 15.dp))
            }
            settingsToggleItem(
                checked = gradeAverageEnabled,
                onCheckedChange = {
                    gradeAverageEnabled = it
                    put("gradeAverageEnabled", it)
                },
                text = Res.string.settings_calculate_averages,
                icon = MathAvg,
                position = PreferencePosition.Top,
            )
            settingsToggleItem(
                checked = gradeWeightings.useWeighting == true,
                onCheckedChange = {
                    gradeWeightings = gradeAverageCalculator.convertMode(gradeWeightings, it)
                    gradeAverageCalculator.saveStore(kSafe, gradeWeightings)
                },
                text = Res.string.settings_use_weightings,
                icon = MaterialSymbols.Rounded.Balance,
                position = PreferencePosition.Middle,
            )
            settingsToggleItem(
                checked = showGradeHistory,
                onCheckedChange = {
                    showGradeHistory = it
                    put("showGradeHistory", it)
                },
                text = Res.string.settings_show_grade_history,
                icon = MaterialSymbols.Rounded.History,
                position = if (viewModel.isDemoAccount.value) PreferencePosition.Bottom else PreferencePosition.Middle,
            )
            if (viewModel.canMarkGradesAsRead) {
                settingsToggleItem(
                    checked = showReadMarking,
                    onCheckedChange = {
                        showReadMarking = it
                        put("showReadMarking", it)
                    },
                    text = Res.string.settings_show_read_marking,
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
                    text = Res.string.settings_show_collections_without_grades,
                    icon = MaterialSymbols.Rounded.Disabled_visible,
                    position = PreferencePosition.Bottom,
                )
            }
            if (hasSecondaryTwo(viewModel)) {
                item(key = "abitur-settings") {
                    PreferenceCategory(stringResource(Res.string.settings_category_abitur), Modifier.padding(horizontal = 15.dp))
                }
                settingsToggleItem(
                    checked = abiturEnabled,
                    onCheckedChange = {
                        abiturEnabled = it
                        put("abiturEnabled", it)
                        if (it && showAbiturCard) viewModel.viewModelScope.launch { loadAbiData(viewModel) }
                    },
                    text = Res.string.settings_show_abitur_calculator,
                    icon = MaterialSymbols.Rounded.School,
                    position = PreferencePosition.Top,
                )
                val abiRules = currentAbiRuleSet(viewModel, abiConfig)
                item {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = stringResource(Res.string.settings_abitur_rule_set),
                        subtitle =
                            abiRules.name.resolve().let {
                                if (abiConfig.ruleSetId == null) stringResource(Res.string.settings_abitur_rule_set_automatic, it) else it
                            },
                        icon = MaterialSymbols.Rounded.Gavel,
                        enabled = abiturEnabled,
                        onClick = {
                            settingsViewModel.showAbiRuleSetDialog = true
                            vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                        },
                        position = PreferencePosition.Middle,
                    )
                }
                if (abiRules.thirteenYearTypes.isNotEmpty()) {
                    settingsToggleItem(
                        checked = abiRules.qStartGrade == 12,
                        onCheckedChange = {
                            abiConfig = abiConfig.copy(thirteenYears = it, planned = emptyMap(), included = emptySet(), excluded = emptySet())
                            if (!viewModel.isDemoAccount.value) put("abiConfig_${viewModel.studentId.value}", abiConfig)
                        },
                        text = Res.string.settings_abitur_thirteen_years,
                        icon = MaterialSymbols.Rounded.Date_range,
                        enabled = abiturEnabled,
                        position = PreferencePosition.Middle,
                    )
                }
                item {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = stringResource(Res.string.settings_abitur_advanced_courses),
                        subtitle =
                            abiSubjectNames(viewModel, abiConfig.leistungskurse.orEmpty()).joinToString().ifEmpty {
                                stringResource(Res.string.settings_abitur_advanced_courses_none)
                            },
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
                    text = Res.string.settings_abitur_round_semesters,
                    icon = MaterialSymbols.Rounded.Calculate,
                    enabled = abiturEnabled,
                    position = PreferencePosition.Middle,
                )
                item {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = stringResource(Res.string.settings_abitur_assign_subjects),
                        subtitle = stringResource(Res.string.settings_abitur_assign_subjects_description),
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
                        title = stringResource(Res.string.settings_abitur_reset),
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
                PreferenceCategory(stringResource(Res.string.nav_timetable), Modifier.padding(horizontal = 15.dp))
            }
            settingsToggleItem(
                checked = timetableBlockViewEnabled,
                onCheckedChange = {
                    timetableBlockViewEnabled = it
                    put("timetableBlockViewEnabled", it)
                },
                text = Res.string.settings_use_block_view,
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
                    text = Res.string.settings_show_only_relevant_data,
                    icon = MaterialSymbols.Rounded.Filter_alt,
                    position = PreferencePosition.Middle,
                )
                settingsToggleItem(
                    checked = showAbsences,
                    onCheckedChange = {
                        showAbsences = it
                        put("showAbsences", it)

                        viewModel.viewModelScope.launch {
                            if (it && viewModel.absences.isEmpty()) {
                                viewModel.loadYears()
                                viewModel.years.lastOrNull()?.let { year -> viewModel.loadAbsences(year.id.toString()) }
                            }
                        }
                    },
                    text = Res.string.settings_show_absences,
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
                text = Res.string.settings_show_notes,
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
                text = Res.string.settings_enable_homework,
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
                                homeworkGoogleSyncEnabled = false
                                viewModel.disconnectGoogleCalendarForHomework()
                            }
                            put("homeworkGoogleSyncEnabled", homeworkGoogleSyncEnabled)
                        } finally {
                            settingsViewModel.homeworkSyncInProgress = false
                        }
                    }
                },
                text = Res.string.settings_google_calendar_sync,
                icon = GoogleCalendar,
                onIconClick = { openGoogleCalendar() },
                iconContentDescription = Res.string.settings_google_calendar_open,
                enabled = homeworkEnabled || homeworkGoogleSyncEnabled,
                position = if (homeworkGoogleSyncEnabled) PreferencePosition.Middle else PreferencePosition.Bottom,
            )
            item {
                EnhancedAnimatedVisibility(
                    visible = homeworkGoogleSyncEnabled,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = stringResource(Res.string.settings_sync_now),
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
                        trailingContent = {
                            EnhancedAnimatedVisibility(settingsViewModel.homeworkSyncInProgress) {
                                CircularWavyProgressIndicator(Modifier.size(24.dp))
                            }
                        },
                    )
                }
            }
            if (isBesteSchuleWebViewSupported && !viewModel.isDemoAccount.value) {
                item {
                    PreferenceCategory(stringResource(Res.string.settings_category_website), Modifier.padding(horizontal = 15.dp))
                }
                settingsToggleItem(
                    checked = websiteDesignEnabled,
                    onCheckedChange = {
                        websiteDesignEnabled = it
                        put("websiteDesignEnabled", it)
                    },
                    text = Res.string.settings_website_design,
                    icon = MaterialSymbols.Rounded.Palette,
                    position = PreferencePosition.Top,
                )
                settingsToggleItem(
                    checked = websiteBackgroundEnabled,
                    onCheckedChange = {
                        websiteBackgroundEnabled = it
                        put("websiteBackgroundEnabled", it)
                    },
                    text = Res.string.settings_website_background,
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
                    PreferenceCategory(stringResource(Res.string.settings_category_general), Modifier.padding(horizontal = 15.dp))
                }
                settingsToggleItem(
                    checked = showTeachersWithFirstname,
                    onCheckedChange = {
                        showTeachersWithFirstname = it
                        put("showTeachersWithFirstname", it)
                    },
                    text = Res.string.settings_show_teacher_first_names,
                    icon = MaterialSymbols.Rounded.Title,
                )
            }
            if (biometricAuthentificationAvailable) {
                item {
                    PreferenceCategory(stringResource(Res.string.settings_category_security), Modifier.padding(horizontal = 15.dp))
                }
                settingsToggleItem(
                    checked = requireBiometricAuthentification,
                    onCheckedChange = {
                        if (it) {
                            KSafeBiometrics.verifyBiometricDirect(biometricsReason) { isSuccessful ->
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
                    text = Res.string.settings_require_biometrics,
                    icon = MaterialSymbols.Rounded.Lock,
                )
            }
            if (!viewModel.isDemoAccount.value && viewModel.offlineCacheAvailable) {
                item {
                    PreferenceCategory(stringResource(Res.string.settings_category_storage), Modifier.padding(horizontal = 15.dp))
                }
                item {
                    PreferenceItem(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        title = stringResource(Res.string.settings_clear_offline_data),
                        subtitle =
                            offlineCacheSize?.let {
                                stringResource(Res.string.settings_offline_data_size, formats.decimal((it / 1_000_000f).roundToDecimals(2)))
                            } ?: stringResource(Res.string.settings_offline_data_size_loading),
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
                PreferenceCategory(stringResource(Res.string.settings_category_backup), Modifier.padding(horizontal = 15.dp))
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = stringResource(Res.string.settings_export),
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
                    title = stringResource(Res.string.settings_import),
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
                                applyGradeWeights = { gradeWeights, useWeighting ->
                                    if (gradeWeights != null && useWeighting == null && gradeWeights.subjects.isNotEmpty()) {
                                        settingsViewModel.importedGradeWeights = gradeWeights
                                    } else {
                                        gradeWeightings =
                                            gradeWeights?.copy(useWeighting = useWeighting ?: gradeWeightings.useWeighting)
                                                ?: gradeAverageCalculator.convertMode(gradeWeightings, useWeighting == true)
                                        gradeAverageCalculator.saveStore(kSafe, gradeWeightings)
                                    }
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
                                if (showGreetings || showYearProgress) viewModel.viewModelScope.launch { viewModel.loadIntervals() }
                                if (showNewestGrades) viewModel.viewModelScope.launch { viewModel.loadGradeCollections() }
                                if (showCurrentLesson && viewModel.currentJournalDay.value == null) viewModel.viewModelScope.launch { viewModel.getJournalWeek() }
                                if (abiturEnabled && showAbiturCard && hasSecondaryTwo(viewModel)) viewModel.viewModelScope.launch { loadAbiData(viewModel) }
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
                            viewModel.deviceSync.trackChanges()
                        }
                    },
                    position = if (viewModel.isDemoAccount.value) PreferencePosition.Bottom else PreferencePosition.Middle,
                )
            }
            if (!viewModel.isDemoAccount.value) {
                settingsToggleItem(
                    checked = deviceSyncEnabled,
                    onCheckedChange = {
                        if (it) {
                            settingsViewModel.showDeviceSyncCategoriesDialog = true
                        } else {
                            scope.launch { viewModel.disconnectDeviceSync() }
                        }
                    },
                    text = Res.string.settings_device_sync,
                    icon = MaterialSymbols.Rounded.Devices,
                    position = if (deviceSyncEnabled) PreferencePosition.Middle else PreferencePosition.Bottom,
                )
                item {
                    EnhancedAnimatedVisibility(
                        visible = deviceSyncEnabled,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            PreferenceItem(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                title = stringResource(Res.string.settings_device_sync_categories),
                                subtitle =
                                    viewModel.deviceSync.state.categories
                                        .sorted()
                                        .map { stringResource(it.title) }
                                        .joinToString(", "),
                                icon = MaterialSymbols.Rounded.Checklist,
                                onClick = {
                                    settingsViewModel.showDeviceSyncCategoriesDialog = true
                                    vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                                },
                                position = PreferencePosition.Middle,
                            )
                            PreferenceItem(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                title = stringResource(Res.string.settings_sync_now),
                                icon = MaterialSymbols.Rounded.Sync,
                                enabled = !settingsViewModel.deviceSyncInProgress,
                                onClick = {
                                    viewModel.viewModelScope.launch {
                                        settingsViewModel.deviceSyncInProgress = true
                                        try {
                                            viewModel.syncDevices(ask = true, showToast = true)
                                        } finally {
                                            settingsViewModel.deviceSyncInProgress = false
                                        }
                                    }
                                    vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                                },
                                position = PreferencePosition.Middle,
                                trailingContent = {
                                    EnhancedAnimatedVisibility(settingsViewModel.deviceSyncInProgress) {
                                        CircularWavyProgressIndicator(Modifier.size(24.dp))
                                    }
                                },
                            )
                            PreferenceItem(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                title = stringResource(Res.string.settings_device_sync_delete),
                                icon = MaterialSymbols.Rounded.Delete,
                                enabled = !settingsViewModel.deviceSyncInProgress,
                                onClick = {
                                    settingsViewModel.showDeviceSyncDeleteDialog = true
                                    vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                                },
                                position = PreferencePosition.Bottom,
                            )
                        }
                    }
                }
            }
            item {
                PreferenceCategory(stringResource(Res.string.settings_category_account), Modifier.padding(horizontal = 15.dp))
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title =
                        viewModel.user.value
                            ?.username
                            ?.let { stringResource(Res.string.settings_logged_in_as, it) }
                            ?: stringResource(Res.string.settings_logged_in_as_unknown),
                    subtitle = stringResource(remember { if (authToken.isEmpty()) Res.string.settings_login_temporary else Res.string.settings_login_saved }),
                    icon = MaterialSymbols.Rounded.Account_circle,
                    position = PreferencePosition.Top,
                )
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = stringResource(Res.string.action_log_out),
                    icon = MaterialSymbols.Rounded.Logout,
                    onClick = {
                        if (settingsViewModel.logoutInProgress) return@PreferenceItem
                        settingsViewModel.logoutInProgress = true
                        hideNativeInterop()
                        viewModel.viewModelScope.launch {
                            viewModel.logout(onNavigateToLogin) { uriHandler.openUri("https://beste.schule/me/passport") }
                        }
                        vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                    },
                    position = PreferencePosition.Bottom,
                )
            }
            item {
                PreferenceCategory(stringResource(Res.string.settings_category_about), Modifier.padding(horizontal = 15.dp))
            }
            item {
                PreferenceItem(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    title = stringResource(Res.string.settings_source_code),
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
                        title = stringResource(Res.string.settings_rate_app),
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
                    title = stringResource(Res.string.settings_licenses),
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
                    title = stringResource(Res.string.settings_privacy_policy),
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
                    subtitle = stringResource(Res.string.settings_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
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
    BackupDialogs(settingsViewModel, viewModel)
    LibrariesDialog(settingsViewModel)
    TimetableNotificationTypesDialog(settingsViewModel, viewModel)
    if (globalEasterEgg == null) ConfettiEasterEgg(settingsViewModel)
    InfoDialog(
        visible = showReminderInfoDialog,
        title = stringResource(Res.string.settings_reminder_info_title),
        message =
            buildAnnotatedString {
                if (getPlatform() in listOf(Platform.ANDROID, Platform.IOS)) {
                    val linkText = stringResource(Res.string.settings_google_calendar_app)
                    val text = stringResource(Res.string.settings_reminder_info_mobile, linkText)
                    append(text.substringBefore(linkText))
                    withLink(
                        LinkAnnotation.Clickable("open_google_calendar") {
                            vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                            openGoogleCalendar()
                        },
                    ) {
                        append(linkText)
                    }
                    append(text.substringAfter(linkText))
                } else {
                    append(stringResource(Res.string.settings_reminder_info_other))
                }
            },
    )
    InfoDialog(
        visible = showNotificationInfoDialog,
        title = stringResource(if (multipleStudents) Res.string.settings_notification_delay_info else Res.string.settings_notification_delay_title),
        message =
            buildAnnotatedString {
                if (multipleStudents) append(stringResource(Res.string.settings_notification_student))
                if (getPlatform() == Platform.IOS) {
                    if (multipleStudents) append("\n\n")
                    append(
                        stringResource(
                            if (getExactPlatform() == ExactPlatform.IPADOS) {
                                Res.string.settings_notification_delay_message_ipados
                            } else {
                                Res.string.settings_notification_delay_message_ios
                            },
                        ),
                    )
                }
            },
    )
    InfoDialog(
        visible = showNotificationPermissionDialog,
        title = stringResource(Res.string.settings_notification_permission_title),
        message =
            buildAnnotatedString {
                val linkText = stringResource(Res.string.settings_notification_permission_link)
                val text = stringResource(Res.string.settings_notification_permission_message, linkText)
                append(text.substringBefore(linkText))
                withLink(
                    LinkAnnotation.Clickable("open_notification_settings") {
                        vibrator.enhancedVibrate(EnhancedVibrations.CLICK)
                        GradeNotifications.openSystemSettings()
                    },
                ) {
                    append(linkText)
                }
                append(text.substringAfter(linkText))
            },
    )
}
