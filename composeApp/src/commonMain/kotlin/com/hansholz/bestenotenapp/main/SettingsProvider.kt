package com.hansholz.bestenotenapp.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import com.hansholz.bestenotenapp.components.enhanced.hapticsEnabledByDefault
import com.hansholz.bestenotenapp.homework.HomeworkType
import com.hansholz.bestenotenapp.notifications.TimetableNotificationEngine
import com.hansholz.bestenotenapp.screens.grades.GradeAverageCalculator
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiConfig
import com.hansholz.bestenotenapp.screens.home.HomeCardOrder
import com.hansholz.bestenotenapp.screens.home.resolveHomeCardOrder
import com.hansholz.bestenotenapp.security.kSafeProviderCompose
import com.hansholz.bestenotenapp.utils.LocalFormats
import com.hansholz.bestenotenapp.utils.rememberLocalizedFormats
import dev.chrisbanes.haze.HazeState

internal val LocalBackgroundEnabled = compositionLocalOf { mutableStateOf(false) }
internal val LocalScrollZoomAnimationEnabled = compositionLocalOf { mutableStateOf(false) }
internal val LocalHapticsEnabled = compositionLocalOf { mutableStateOf(false) }
internal val LocalShowGreetings = compositionLocalOf { mutableStateOf(false) }
internal val LocalShowNewestGrades = compositionLocalOf { mutableStateOf(false) }
internal val LocalNewestGradesCount = compositionLocalOf { mutableStateOf(5) }
internal val LocalShowCurrentLesson = compositionLocalOf { mutableStateOf(false) }
internal val LocalMergeSchoolDayLessons = compositionLocalOf { mutableStateOf(false) }
internal val LocalShowYearProgress = compositionLocalOf { mutableStateOf(false) }
internal val LocalShowUsageHints = compositionLocalOf { mutableStateOf(true) }
internal val LocalShowGradeHistory = compositionLocalOf { mutableStateOf(false) }
internal val LocalShowReadMarking = compositionLocalOf { mutableStateOf(true) }
internal val LocalGradeAverageEnabled = compositionLocalOf { mutableStateOf(true) }
internal val LocalGradeWeightings = compositionLocalOf { mutableStateOf(GradeAverageCalculator.GradeWeightingStore()) }
internal val LocalShowAllSubjects = compositionLocalOf { mutableStateOf(false) }
internal val LocalShowCollectionsWithoutGrades = compositionLocalOf { mutableStateOf(false) }
internal val LocalAbiturEnabled = compositionLocalOf { mutableStateOf(true) }
internal val LocalShowAbiturCard = compositionLocalOf { mutableStateOf(false) }
internal val LocalAbiConfig = compositionLocalOf { mutableStateOf(AbiConfig()) }
internal val LocalShowAbsences = compositionLocalOf { mutableStateOf(false) }
internal val LocalShowNotes = compositionLocalOf { mutableStateOf(false) }
internal val LocalTimetableBlockViewEnabled = compositionLocalOf { mutableStateOf(false) }
internal val LocalHomeworkEnabled = compositionLocalOf { mutableStateOf(true) }
internal val LocalHomeworkGoogleSyncEnabled = compositionLocalOf { mutableStateOf(false) }
internal val LocalHomeworkTypeColors = compositionLocalOf { mutableStateOf(emptyMap<String, Int>()) }
internal val LocalHomeworkTypes = compositionLocalOf { mutableStateOf(HomeworkType.defaults) }
internal val LocalHomeCardOrder = compositionLocalOf { mutableStateOf(HomeCardOrder) }
internal val LocalShowWebsiteShortcuts = compositionLocalOf { mutableStateOf(true) }
internal val LocalWebsiteDesignEnabled = compositionLocalOf { mutableStateOf(true) }
internal val LocalWebsiteBackgroundEnabled = compositionLocalOf { mutableStateOf(true) }
internal val LocalShowTeachersWithFirstname = compositionLocalOf { mutableStateOf(false) }
internal val LocalShowOnlyRelevantData = compositionLocalOf { mutableStateOf(true) }
internal val LocalGradeNotificationsEnabled = compositionLocalOf { mutableStateOf(false) }
internal val LocalGradeNotificationIntervalMinutes = compositionLocalOf { mutableStateOf(60L) }
internal val LocalGradeNotificationsWifiOnly = compositionLocalOf { mutableStateOf(false) }
internal val LocalGradeNotificationsShowGrades = compositionLocalOf { mutableStateOf(false) }
internal val LocalTimetableNotificationsEnabled = compositionLocalOf { mutableStateOf(false) }
internal val LocalTimetableNotificationsLookahead = compositionLocalOf { mutableStateOf(5) }
internal val LocalTimetableNotificationsNextWeekFrom = compositionLocalOf { mutableStateOf(5) }
internal val LocalTimetableNotificationsTypes = compositionLocalOf { mutableStateOf(TimetableNotificationEngine.defaultTypes) }
internal val LocalTimetableNotificationsDetailLimit = compositionLocalOf { mutableStateOf(3) }
internal val LocalUsingOfflineCache = compositionLocalOf { mutableStateOf(false) }

internal val LocalRequireBiometricAuthentification = compositionLocalOf { mutableStateOf(false) }

internal val LocalAppHazeState = compositionLocalOf { mutableStateOf(HazeState()) }
internal val LocalDropdownHazeState = compositionLocalOf<HazeState?> { null }

val LocalBiometricAuthenticationAvailable = compositionLocalOf { false }

@Composable
fun SettingsProvider(
    viewModel: ViewModel,
    content: @Composable () -> Unit,
) = kSafeProviderCompose {
    val role = (viewModel.user.value ?: viewModel.cachedUser.value)?.role
    val backgroundEnabledState = remember { mutableStateOf(get("backgroundEnabled", true)) }
    val scrollZoomAnimationEnabledState = remember { mutableStateOf(get("scrollZoomAnimationEnabled", getPlatform() == Platform.ANDROID)) }
    val hapticsEnabledState = remember { mutableStateOf(get("hapticsEnabled", hapticsEnabledByDefault())) }
    val showGreetingsState = remember(role) { mutableStateOf(get("showGreetings", role == "student")) }
    val showNewestGradesState = remember { mutableStateOf(get("showNewestGrades", true)) }
    val newestGradesCountState = remember { mutableStateOf(get("newestGradesCount", 5).coerceIn(1, 10)) }
    val showCurrentLessonState = remember { mutableStateOf(get("showCurrentLesson", true)) }
    val mergeSchoolDayLessonsState = remember { mutableStateOf(get("mergeSchoolDayLessons", true)) }
    val showYearProgress = remember { mutableStateOf(get("showYearProgress", true)) }
    val showUsageHints = remember { mutableStateOf(get("showUsageHints", true)) }
    val showGradeHistoryState = remember { mutableStateOf(get("showGradeHistory", false)) }
    val showReadMarkingState = remember { mutableStateOf(get("showReadMarking", true)) }
    val gradeAverageEnabledState = remember { mutableStateOf(get("gradeAverageEnabled", true)) }
    val gradeWeightingsState = remember { mutableStateOf(GradeAverageCalculator().loadStore(kSafe)) }
    val showAllSubjectsState = remember { mutableStateOf(get("showAllSubjects", false)) }
    val showCollectionsWithoutGradesState = remember { mutableStateOf(get("showCollectionsWithoutGrades", false)) }
    val abiturEnabledState = remember { mutableStateOf(get("abiturEnabled", true)) }
    val showAbiturCardState = remember { mutableStateOf(get("showAbiturCard", false)) }
    val studentId = viewModel.studentId.value
    val isDemoAccount = viewModel.isDemoAccount.value
    val abiConfigState = remember(studentId, isDemoAccount) { mutableStateOf(if (isDemoAccount) AbiConfig() else get("abiConfig_$studentId", AbiConfig())) }
    val showNotes = remember { mutableStateOf(get("showNotes", true)) }
    val timetableBlockViewEnabled = retain { mutableStateOf(get("timetableBlockViewEnabled", false)) }
    val homeworkEnabled = remember { mutableStateOf(get("homeworkEnabled", true)) }
    val homeworkGoogleSyncEnabled = remember { mutableStateOf(get("homeworkGoogleSyncEnabled", false)) }
    val homeworkTypeColors = remember { mutableStateOf(get("homeworkTypeColors", emptyMap<String, Int>())) }
    val homeworkTypes = remember { mutableStateOf(get("homeworkTypes", HomeworkType.defaults.map(HomeworkType::value)).map(::HomeworkType).distinct()) }
    val homeCardOrderState = remember { mutableStateOf(resolveHomeCardOrder(get("homeCardOrder", emptyList()))) }
    val showWebsiteShortcutsState = remember { mutableStateOf(get("showWebsiteShortcuts", true)) }
    val websiteDesignEnabledState = remember { mutableStateOf(get("websiteDesignEnabled", true)) }
    val websiteBackgroundEnabledState = remember { mutableStateOf(get("websiteBackgroundEnabled", true)) }
    val showTeachersWithFirstnameState = remember { mutableStateOf(get("showTeachersWithFirstname", false)) }
    val showOnlyRelevantDataState = remember { mutableStateOf(get("showOnlyRelevantData", get("showOnlyGroupRelevantData", true))) }
    val gradeNotificationsEnabledState = remember(isDemoAccount) { mutableStateOf(get("gradeNotificationsEnabled", false)) }
    val gradeNotificationIntervalState = remember(isDemoAccount) { mutableStateOf(get("gradeNotificationsIntervalMinutes", 60L)) }
    val gradeNotificationsWifiOnlyState = remember(isDemoAccount) { mutableStateOf(get("gradeNotificationsWifiOnly", false)) }
    val gradeNotificationsShowGradesState = remember(isDemoAccount) { mutableStateOf(get("gradeNotificationsShowGrades", false)) }
    val timetableNotificationsEnabledState = remember(isDemoAccount) { mutableStateOf(get("timetableNotificationsEnabled", false)) }
    val timetableNotificationsLookaheadState = remember(isDemoAccount) { mutableStateOf(get("timetableNotificationsLookahead", 5)) }
    val timetableNotificationsNextWeekFromState = remember(isDemoAccount) { mutableStateOf(get("timetableNotificationsNextWeekFrom", 5)) }
    val timetableNotificationsTypesState = remember(isDemoAccount) { mutableStateOf(get("timetableNotificationsTypes", TimetableNotificationEngine.defaultTypes)) }
    val timetableNotificationsDetailLimitState = remember(isDemoAccount) { mutableStateOf(get("timetableNotificationsDetailLimit", 3)) }
    val requireBiometricAuthentificationState = remember { mutableStateOf(get("requireBiometricAuthentification", false)) }
    CompositionLocalProvider(
        LocalFormats provides rememberLocalizedFormats(),
        LocalBackgroundEnabled provides backgroundEnabledState,
        LocalScrollZoomAnimationEnabled provides scrollZoomAnimationEnabledState,
        LocalHapticsEnabled provides hapticsEnabledState,
        LocalShowGreetings provides showGreetingsState,
        LocalShowNewestGrades provides showNewestGradesState,
        LocalNewestGradesCount provides newestGradesCountState,
        LocalShowCurrentLesson provides showCurrentLessonState,
        LocalMergeSchoolDayLessons provides mergeSchoolDayLessonsState,
        LocalShowYearProgress provides showYearProgress,
        LocalShowUsageHints provides showUsageHints,
        LocalShowGradeHistory provides showGradeHistoryState,
        LocalShowReadMarking provides showReadMarkingState,
        LocalGradeAverageEnabled provides gradeAverageEnabledState,
        LocalGradeWeightings provides gradeWeightingsState,
        LocalShowAllSubjects provides showAllSubjectsState,
        LocalShowCollectionsWithoutGrades provides showCollectionsWithoutGradesState,
        LocalAbiturEnabled provides abiturEnabledState,
        LocalShowAbiturCard provides showAbiturCardState,
        LocalAbiConfig provides abiConfigState,
        LocalShowAbsences provides viewModel.showAbsences,
        LocalShowNotes provides showNotes,
        LocalTimetableBlockViewEnabled provides timetableBlockViewEnabled,
        LocalHomeworkEnabled provides homeworkEnabled,
        LocalHomeworkGoogleSyncEnabled provides homeworkGoogleSyncEnabled,
        LocalHomeworkTypes provides homeworkTypes,
        LocalHomeworkTypeColors provides homeworkTypeColors,
        LocalHomeCardOrder provides homeCardOrderState,
        LocalShowWebsiteShortcuts provides showWebsiteShortcutsState,
        LocalWebsiteDesignEnabled provides websiteDesignEnabledState,
        LocalWebsiteBackgroundEnabled provides websiteBackgroundEnabledState,
        LocalShowTeachersWithFirstname provides showTeachersWithFirstnameState,
        LocalShowOnlyRelevantData provides showOnlyRelevantDataState,
        LocalGradeNotificationsEnabled provides gradeNotificationsEnabledState,
        LocalGradeNotificationIntervalMinutes provides gradeNotificationIntervalState,
        LocalGradeNotificationsWifiOnly provides gradeNotificationsWifiOnlyState,
        LocalGradeNotificationsShowGrades provides gradeNotificationsShowGradesState,
        LocalTimetableNotificationsEnabled provides timetableNotificationsEnabledState,
        LocalTimetableNotificationsLookahead provides timetableNotificationsLookaheadState,
        LocalTimetableNotificationsNextWeekFrom provides timetableNotificationsNextWeekFromState,
        LocalTimetableNotificationsTypes provides timetableNotificationsTypesState,
        LocalTimetableNotificationsDetailLimit provides timetableNotificationsDetailLimitState,
        LocalRequireBiometricAuthentification provides requireBiometricAuthentificationState,
    ) {
        content()
    }
}
