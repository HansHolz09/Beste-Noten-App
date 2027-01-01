package com.hansholz.bestenotenapp.screens.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.settings_export_failed
import bestenotenapp.composeapp.generated.resources.settings_export_file_name
import bestenotenapp.composeapp.generated.resources.settings_import_choose_file
import bestenotenapp.composeapp.generated.resources.settings_import_failed
import bestenotenapp.composeapp.generated.resources.settings_import_nothing_found
import bestenotenapp.composeapp.generated.resources.settings_import_other_account
import com.dokar.sonner.Toast
import com.dokar.sonner.ToastType
import com.hansholz.bestenotenapp.api.models.Year
import com.hansholz.bestenotenapp.components.enhanced.hapticsEnabledByDefault
import com.hansholz.bestenotenapp.data.AppSettings
import com.hansholz.bestenotenapp.data.ExportData
import com.hansholz.bestenotenapp.homework.HomeworkType
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.getPlatform
import com.hansholz.bestenotenapp.notifications.TimetableNotificationEngine
import com.hansholz.bestenotenapp.screens.grades.GradeAverageCalculator
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiConfig
import com.hansholz.bestenotenapp.security.kSafeProvider
import com.hansholz.bestenotenapp.utils.IO
import com.hansholz.bestenotenapp.utils.defaultFileKitDialogSettings
import com.hansholz.bestenotenapp.utils.localizedText
import com.hansholz.bestenotenapp.utils.saveOrDownloadBytes
import dev.chrisbanes.haze.blur.HazeBlurDefaults
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.readString
import io.ktor.utils.io.core.toByteArray
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.getString
import kotlin.time.Clock
import com.hansholz.bestenotenapp.main.ViewModel as AppViewModel

class SettingsViewModel : ViewModel() {
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    private val gradeAverageCalculator = GradeAverageCalculator()

    var showExportConfigDialog by mutableStateOf(false)
    var showAbiRuleSetDialog by mutableStateOf(false)
    var showAbiLeistungskursDialog by mutableStateOf(false)
    var showAbiSubjectGroupDialog by mutableStateOf(false)
    var showAbiResetDialog by mutableStateOf(false)
    var showLicenseDialog by mutableStateOf(false)
    var showTimetableNotificationTypesDialog by mutableStateOf(false)
    var showDeviceSyncCategoriesDialog by mutableStateOf(false)
    var showDeviceSyncDeleteDialog by mutableStateOf(false)
    var importedGradeWeights by mutableStateOf<GradeAverageCalculator.GradeWeightingStore?>(null)
    var showConfetti by mutableStateOf(false)

    var isExporting by mutableStateOf(false)
    var homeworkSyncInProgress by mutableStateOf(false)
    var deviceSyncInProgress by mutableStateOf(false)
    var logoutInProgress by mutableStateOf(false)
    var cacheClearInProgress by mutableStateOf(false)

    suspend fun exportAsJson(
        viewModel: AppViewModel,
        appSettings: Boolean,
        gradeWeights: Boolean,
        homeworkTypes: Boolean,
        abiConfig: AbiConfig?,
        gradeYears: List<Year>?,
    ) = withContext(Dispatchers.IO) {
        try {
            kSafeProvider(viewModel.kSafe) {
                val appSettingsData =
                    if (appSettings) {
                        AppSettings(
                            useSystemIsDark = get("useSystemIsDark", true),
                            isDark = get("isDark", false),
                            useCustomColorScheme = get("useCustomColorScheme", false),
                            animationsEnabled = get("animationsEnabled", true),
                            scrollZoomAnimationEnabled = get("scrollZoomAnimationEnabled", getPlatform() == Platform.ANDROID),
                            blurEnabled = get("blurEnabled", HazeBlurDefaults.isBlurEnabledByDefault() && getPlatform() != Platform.WEB),
                            backgroundEnabled = get("backgroundEnabled", true),
                            hapticsEnabled = get("hapticsEnabled", hapticsEnabledByDefault()),
                            showGreetings = get("showGreetings", viewModel.user.value?.role == "student"),
                            showNewestGrades = get("showNewestGrades", true),
                            newestGradesCount = get("newestGradesCount", 5),
                            showCurrentLesson = get("showCurrentLesson", true),
                            mergeSchoolDayLessons = get("mergeSchoolDayLessons", true),
                            showYearProgress = get("showYearProgress", true),
                            showUsageHints = get("showUsageHints", true),
                            showGradeHistory = get("showGradeHistory", false),
                            showReadMarking = get("showReadMarking", true),
                            gradeAverageEnabled = get("gradeAverageEnabled", true),
                            showAllSubjects = get("showAllSubjects", false),
                            showCollectionsWithoutGrades = get("showCollectionsWithoutGrades", false),
                            abiturEnabled = get("abiturEnabled", true),
                            showAbiturCard = get("showAbiturCard", false),
                            showAbsences = get("showAbsences", true),
                            showNotes = get("showNotes", true),
                            timetableBlockViewEnabled = get("timetableBlockViewEnabled", false),
                            homeworkEnabled = get("homeworkEnabled", true),
                            showWebsiteShortcuts = get("showWebsiteShortcuts", true),
                            websiteDesignEnabled = get("websiteDesignEnabled", true),
                            websiteBackgroundEnabled = get("websiteBackgroundEnabled", true),
                            showTeachersWithFirstname = get("showTeachersWithFirstname", false),
                            showOnlyRelevantData = get("showOnlyRelevantData", get("showOnlyGroupRelevantData", true)),
                            gradeNotificationsEnabled = get("gradeNotificationsEnabled", false),
                            gradeNotificationsIntervalMinutes = get("gradeNotificationsIntervalMinutes", 60L),
                            gradeNotificationsWifiOnly = get("gradeNotificationsWifiOnly", false),
                            gradeNotificationsShowGrades = get("gradeNotificationsShowGrades", false),
                            timetableNotificationsEnabled = get("timetableNotificationsEnabled", false),
                            timetableNotificationsLookahead = get("timetableNotificationsLookahead", 5),
                            timetableNotificationsNextWeekFrom = get("timetableNotificationsNextWeekFrom", 5),
                            timetableNotificationsTypes = get("timetableNotificationsTypes", TimetableNotificationEngine.defaultTypes),
                            timetableNotificationsDetailLimit = get("timetableNotificationsDetailLimit", 3),
                            requireBiometricAuthentification = get("requireBiometricAuthentification", false),
                            homeCardOrder = get("homeCardOrder", emptyList()),
                        )
                    } else {
                        null
                    }
                val gradeWeightsData =
                    if (gradeWeights) {
                        gradeAverageCalculator.loadStore(viewModel.kSafe)
                    } else {
                        null
                    }
                val gradeCollections =
                    if (viewModel.years.toList() == gradeYears && viewModel.allGradeCollectionsLoaded.value) {
                        viewModel.gradeCollections.toList()
                    } else if (!gradeYears.isNullOrEmpty()) {
                        viewModel.getCollections(gradeYears) ?: error("Grades could not be loaded")
                    } else {
                        null
                    }
                val gradeYearsData =
                    if (gradeCollections != null && gradeYears != null) {
                        gradeCollections to gradeYears
                    } else {
                        null
                    }
                val gradeLevelsData =
                    gradeYears
                        ?.mapNotNull { year -> viewModel.levelsByYear[year.id]?.let { year.id to it } }
                        ?.toMap()

                val fileName =
                    Clock.System.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date.let {
                        getString(
                            Res.string.settings_export_file_name,
                            it.day.toString().padStart(2, '0'),
                            it.month.number
                                .toString()
                                .padStart(2, '0'),
                            it.year.toString(),
                        )
                    }
                val exportDate =
                    ExportData(
                        containsAppSettings = appSettings,
                        containsGradeWeights = gradeWeights,
                        containsHomeworkTypes = homeworkTypes,
                        containsGradeYears = gradeYears != null,
                        containsAbiConfig = abiConfig != null,
                        appSettings = appSettingsData,
                        gradeWeights = gradeWeightsData,
                        gradeYears = gradeYearsData,
                        gradeLevels = gradeLevelsData,
                        homeworkTypes = if (homeworkTypes) get("homeworkTypes", HomeworkType.defaults.map(HomeworkType::value)).map(::HomeworkType) else null,
                        homeworkTypeColors = if (homeworkTypes) get("homeworkTypeColors", emptyMap()) else null,
                        abiConfig = abiConfig,
                        abiConfigStudentId = viewModel.studentId.value.takeIf { abiConfig != null },
                    )
                FileKit.saveOrDownloadBytes(
                    bytes = json.encodeToString(exportDate).toByteArray(),
                    suggestedName = fileName,
                    extension = "json",
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            viewModel.toaster.show(
                Toast(
                    message = localizedText(Res.string.settings_export_failed),
                    type = ToastType.Error,
                ),
            )
        }
    }

    suspend fun importJson(
        viewModel: AppViewModel,
        applyHomeworkTypes: (List<HomeworkType>, Map<String, Int>) -> Unit,
        applyAbiConfig: (AbiConfig) -> Unit,
        applyGradeWeights: (GradeAverageCalculator.GradeWeightingStore?, useWeighting: Boolean?) -> Unit,
        applySettings: (AppSettings) -> Unit,
    ) = withContext(Dispatchers.IO) {
        try {
            val file =
                FileKit.openFilePicker(
                    type = FileKitType.File("json"),
                    dialogSettings = defaultFileKitDialogSettings(getString(Res.string.settings_import_choose_file)),
                )
            file?.let { file ->
                val data = json.decodeFromString<ExportData>(file.readString())
                val abiConfig = data.abiConfig?.takeIf { data.containsAbiConfig == true && data.abiConfigStudentId == viewModel.studentId.value }
                if (data.abiConfig != null && abiConfig == null) {
                    viewModel.toaster.show(
                        Toast(
                            message = localizedText(Res.string.settings_import_other_account),
                            type = ToastType.Info,
                        ),
                    )
                }
                if (data.containsAppSettings != true && data.containsGradeWeights != true &&
                    (data.containsHomeworkTypes != true || data.homeworkTypes == null) &&
                    abiConfig == null
                ) {
                    viewModel.toaster.show(
                        Toast(
                            message = localizedText(Res.string.settings_import_nothing_found),
                            type = ToastType.Error,
                        ),
                    )
                    return@withContext
                }
                if (data.containsHomeworkTypes == true) {
                    data.homeworkTypes?.let { applyHomeworkTypes(it, data.homeworkTypeColors.orEmpty()) }
                }
                data.appSettings?.let { applySettings(it) }
                val useWeighting = data.gradeWeights?.useWeighting ?: data.appSettings?.gradeAverageUseWeighting
                if (data.gradeWeights != null || useWeighting != null) applyGradeWeights(data.gradeWeights, useWeighting)
                abiConfig?.let(applyAbiConfig)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            viewModel.toaster.show(
                Toast(
                    message = localizedText(Res.string.settings_import_failed),
                    type = ToastType.Error,
                ),
            )
        }
    }
}
