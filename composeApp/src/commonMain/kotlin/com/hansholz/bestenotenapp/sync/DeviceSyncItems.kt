package com.hansholz.bestenotenapp.sync

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.lifecycle.viewModelScope
import com.hansholz.bestenotenapp.components.enhanced.rememberEnhancedVibrator
import com.hansholz.bestenotenapp.homework.HomeworkType
import com.hansholz.bestenotenapp.main.LocalAbiConfig
import com.hansholz.bestenotenapp.main.LocalAbiturEnabled
import com.hansholz.bestenotenapp.main.LocalBackgroundEnabled
import com.hansholz.bestenotenapp.main.LocalGradeAverageEnabled
import com.hansholz.bestenotenapp.main.LocalGradeNotificationIntervalMinutes
import com.hansholz.bestenotenapp.main.LocalGradeNotificationsShowGrades
import com.hansholz.bestenotenapp.main.LocalGradeNotificationsWifiOnly
import com.hansholz.bestenotenapp.main.LocalGradeWeightings
import com.hansholz.bestenotenapp.main.LocalHapticsEnabled
import com.hansholz.bestenotenapp.main.LocalHomeCardOrder
import com.hansholz.bestenotenapp.main.LocalHomeworkEnabled
import com.hansholz.bestenotenapp.main.LocalHomeworkTypeColors
import com.hansholz.bestenotenapp.main.LocalHomeworkTypes
import com.hansholz.bestenotenapp.main.LocalMergeSchoolDayLessons
import com.hansholz.bestenotenapp.main.LocalNativeComponentsEnabled
import com.hansholz.bestenotenapp.main.LocalNewestGradesCount
import com.hansholz.bestenotenapp.main.LocalScrollZoomAnimationEnabled
import com.hansholz.bestenotenapp.main.LocalShowAbiturCard
import com.hansholz.bestenotenapp.main.LocalShowAbsences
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
import com.hansholz.bestenotenapp.main.LocalTimetableNotificationsLookahead
import com.hansholz.bestenotenapp.main.LocalTimetableNotificationsNextWeekFrom
import com.hansholz.bestenotenapp.main.LocalTimetableNotificationsTypes
import com.hansholz.bestenotenapp.main.LocalWebsiteBackgroundEnabled
import com.hansholz.bestenotenapp.main.LocalWebsiteDesignEnabled
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.notifications.GradeNotifications
import com.hansholz.bestenotenapp.notifications.TimetableNotificationNotifier
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiConfig
import com.hansholz.bestenotenapp.screens.grades.abitur.hasSecondaryTwo
import com.hansholz.bestenotenapp.screens.grades.abitur.loadAbiData
import com.hansholz.bestenotenapp.screens.home.resolveHomeCardOrder
import com.hansholz.bestenotenapp.screens.website.isBesteSchuleWebViewSupported
import com.hansholz.bestenotenapp.security.KSafeProvider
import com.hansholz.bestenotenapp.theme.LocalAnimationsEnabled
import com.hansholz.bestenotenapp.theme.LocalBlurEnabled
import com.hansholz.bestenotenapp.theme.LocalIsDark
import com.hansholz.bestenotenapp.theme.LocalSupportsCustomColorScheme
import com.hansholz.bestenotenapp.theme.LocalSystemAccessibility
import com.hansholz.bestenotenapp.theme.LocalUseCustomColorScheme
import com.hansholz.bestenotenapp.theme.LocalUseSystemIsDark
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.secondaryStage
import dev.chrisbanes.haze.blur.HazeBlurDefaults
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.encodeToJsonElement

private val json = Json { ignoreUnknownKeys = true }

private inline fun <reified T> KSafeProvider.syncItem(
    key: String,
    state: MutableState<T>,
    available: Boolean? = true,
    default: JsonElement? = null,
    crossinline onAdopt: (T) -> Unit = {},
) = SyncItem(key, available, default, { json.encodeToJsonElement(state.value) }) {
    state.value = json.decodeFromJsonElement(it)
    put(key, state.value)
    onAdopt(state.value)
}

@Composable
fun KSafeProvider.deviceSyncItems(viewModel: ViewModel): List<SyncItem> {
    val user = viewModel.user.value
    val studentId = viewModel.studentId.value
    val nativeComponentsEnabled = LocalNativeComponentsEnabled.current.value
    val systemAccessibility = LocalSystemAccessibility.current
    val hasSecondaryTwo = if (hasSecondaryTwo(viewModel)) true else false.takeIf { viewModel.level.value != null && viewModel.years.isNotEmpty() }
    val useSystemIsDark = LocalUseSystemIsDark.current
    val isDark = LocalIsDark.current
    val homeCardOrder = LocalHomeCardOrder.current
    val showAbiturCard = LocalShowAbiturCard.current
    val timetableBlockViewEnabled = LocalTimetableBlockViewEnabled.current
    val abiConfig = LocalAbiConfig.current
    val homeworkTypes = LocalHomeworkTypes.current
    val homeworkTypeColors = LocalHomeworkTypeColors.current

    return listOfNotNull(
        SyncItem(
            key = "useSystemIsDark",
            available = true,
            read = { json.encodeToJsonElement(useSystemIsDark.value to (!useSystemIsDark.value && isDark.value)) },
            write = {
                val [newUseSystemIsDark, newIsDark] = json.decodeFromJsonElement<Pair<Boolean, Boolean>>(it)
                useSystemIsDark.value = newUseSystemIsDark
                isDark.value = newIsDark
                put("useSystemIsDark", newUseSystemIsDark)
                put("isDark", newIsDark)
            },
        ),
        syncItem("useCustomColorScheme", LocalUseCustomColorScheme.current, LocalSupportsCustomColorScheme.current.value),
        syncItem("animationsEnabled", LocalAnimationsEnabled.current, if (nativeComponentsEnabled) false else true.takeIf { !systemAccessibility.reduceMotion }),
        syncItem("scrollZoomAnimationEnabled", LocalScrollZoomAnimationEnabled.current),
        syncItem(
            "blurEnabled",
            LocalBlurEnabled.current,
            if (nativeComponentsEnabled || !HazeBlurDefaults.isBlurEnabledByDefault()) false else true.takeIf { !systemAccessibility.reduceTransparency },
        ),
        syncItem("backgroundEnabled", LocalBackgroundEnabled.current),
        syncItem("hapticsEnabled", LocalHapticsEnabled.current, rememberEnhancedVibrator().isVibrationSupported),
        syncItem("gradeNotificationsIntervalMinutes", LocalGradeNotificationIntervalMinutes.current, GradeNotifications.isSupported),
        syncItem("gradeNotificationsWifiOnly", LocalGradeNotificationsWifiOnly.current, GradeNotifications.isSupported),
        syncItem("gradeNotificationsShowGrades", LocalGradeNotificationsShowGrades.current, GradeNotifications.isSupported),
        syncItem("timetableNotificationsTypes", LocalTimetableNotificationsTypes.current, TimetableNotificationNotifier.isSupported),
        syncItem("timetableNotificationsLookahead", LocalTimetableNotificationsLookahead.current, TimetableNotificationNotifier.isSupported),
        syncItem("timetableNotificationsNextWeekFrom", LocalTimetableNotificationsNextWeekFrom.current, TimetableNotificationNotifier.isSupported),
        syncItem("timetableNotificationsDetailLimit", LocalTimetableNotificationsDetailLimit.current, TimetableNotificationNotifier.isSupported),
        syncItem("showGreetings", LocalShowGreetings.current) { if (it) viewModel.viewModelScope.launch { viewModel.loadIntervals() } },
        syncItem("showNewestGrades", LocalShowNewestGrades.current) { if (it) viewModel.viewModelScope.launch { viewModel.loadGradeCollections() } },
        syncItem("newestGradesCount", LocalNewestGradesCount.current),
        syncItem("showCurrentLesson", LocalShowCurrentLesson.current) {
            if (it && viewModel.currentJournalDay.value == null) viewModel.viewModelScope.launch { viewModel.getJournalWeek() }
        },
        syncItem("mergeSchoolDayLessons", LocalMergeSchoolDayLessons.current),
        syncItem("showYearProgress", LocalShowYearProgress.current) { if (it) viewModel.viewModelScope.launch { viewModel.loadIntervals() } },
        syncItem("showUsageHints", LocalShowUsageHints.current),
        syncItem("showAbiturCard", showAbiturCard, hasSecondaryTwo) { if (it) viewModel.viewModelScope.launch { loadAbiData(viewModel) } },
        syncItem("showWebsiteShortcuts", LocalShowWebsiteShortcuts.current, isBesteSchuleWebViewSupported),
        syncItem("homeCardOrder", homeCardOrder) { homeCardOrder.value = resolveHomeCardOrder(it) },
        syncItem("gradeAverageEnabled", LocalGradeAverageEnabled.current),
        syncItem("showGradeHistory", LocalShowGradeHistory.current),
        syncItem("showReadMarking", LocalShowReadMarking.current, user?.role == "guardian"),
        syncItem("showCollectionsWithoutGrades", LocalShowCollectionsWithoutGrades.current),
        syncItem("abiturEnabled", LocalAbiturEnabled.current, hasSecondaryTwo) {
            if (it && showAbiturCard.value) viewModel.viewModelScope.launch { loadAbiData(viewModel) }
        },
        // Older versions stored a default at login without marking it, in secondary stage two its origin is unknown
        syncItem(
            key = "timetableBlockViewEnabled",
            state = timetableBlockViewEnabled,
            available = true.takeIf { viewModel.level.value != null || viewModel.years.isNotEmpty() },
            default = JsonPrimitive(timetableBlockViewEnabled.value && viewModel.level.value?.secondaryStage() == SecondaryStage.TWO),
        ),
        syncItem("showOnlyRelevantData", LocalShowOnlyRelevantData.current),
        syncItem("showAbsences", LocalShowAbsences.current) {
            if (it && viewModel.absences.isEmpty()) {
                viewModel.viewModelScope.launch {
                    viewModel.loadYears()
                    viewModel.years.lastOrNull()?.let { year -> viewModel.loadAbsences(year.id.toString()) }
                }
            }
        },
        syncItem("showNotes", LocalShowNotes.current),
        syncItem("homeworkEnabled", LocalHomeworkEnabled.current) { viewModel.homeworkSyncSettings.homeworkEnabled = it },
        syncItem("websiteDesignEnabled", LocalWebsiteDesignEnabled.current, isBesteSchuleWebViewSupported),
        syncItem("websiteBackgroundEnabled", LocalWebsiteBackgroundEnabled.current, isBesteSchuleWebViewSupported),
        syncItem("showTeachersWithFirstname", LocalShowTeachersWithFirstname.current),
        syncItem("gradeWeightingData", LocalGradeWeightings.current),
        SyncItem(
            key = "homeworkTypes",
            available = true,
            read = { json.encodeToJsonElement(homeworkTypes.value to homeworkTypeColors.value) },
            write = {
                val [types, colors] = json.decodeFromJsonElement<Pair<List<HomeworkType>, Map<String, Int>>>(it)
                homeworkTypes.value = types
                homeworkTypeColors.value = colors
                put("homeworkTypes", types.map(HomeworkType::value))
                put("homeworkTypeColors", colors)
            },
        ),
        studentId?.let { id ->
            SyncItem(
                key = "abiConfig_$id",
                available = true.takeIf { hasSecondaryTwo == true },
                // Both flags are set by merely opening the page and must not count as a change
                read = { json.encodeToJsonElement(abiConfig.value.copy(setupDone = false, introSeen = false)) },
                write = {
                    val config = json.decodeFromJsonElement<AbiConfig>(it)
                    abiConfig.value =
                        config.copy(
                            setupDone = abiConfig.value.setupDone || config.leistungskurse != null,
                            introSeen = abiConfig.value.introSeen,
                        )
                    put("abiConfig_$id", abiConfig.value)
                },
            )
        },
    )
}
