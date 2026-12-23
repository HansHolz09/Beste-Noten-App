package com.hansholz.bestenotenapp.data

import bestenotenapp.composeApp.BuildConfig
import com.hansholz.bestenotenapp.api.models.GradeCollection
import com.hansholz.bestenotenapp.api.models.Level
import com.hansholz.bestenotenapp.api.models.Year
import com.hansholz.bestenotenapp.homework.HomeworkType
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.getPlatform
import com.hansholz.bestenotenapp.screens.grades.GradeAverageCalculator
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiConfig
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.Serializable

@Serializable
data class ExportData(
    val appVersionCode: String? = BuildConfig.VERSION_CODE,
    val containsAppSettings: Boolean? = null,
    val containsGradeWeights: Boolean? = null,
    val containsHomeworkTypes: Boolean? = null,
    val containsGradeYears: Boolean? = null,
    val containsAbiConfig: Boolean? = null,
    val appSettings: AppSettings? = null,
    val gradeWeights: GradeAverageCalculator.GradeWeightingStore? = null,
    val gradeYears: Pair<List<GradeCollection>, List<Year>>? = null,
    val gradeLevels: Map<Int, Level>? = null,
    val homeworkTypes: List<HomeworkType>? = null,
    val homeworkTypeColors: Map<String, Int>? = null,
    val abiConfig: AbiConfig? = null,
    val abiConfigStudentId: String? = null,
)

@Serializable
data class AppSettings(
    val useSystemIsDark: Boolean = true,
    val isDark: Boolean = false,
    val useCustomColorScheme: Boolean = false,
    val animationsEnabled: Boolean = true,
    val scrollZoomAnimationEnabled: Boolean = getPlatform() == Platform.ANDROID,
    val blurEnabled: Boolean = false,
    val backgroundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = false,
    val showGreetings: Boolean = true,
    val showNewestGrades: Boolean = true,
    val newestGradesCount: Int = 5,
    val showCurrentLesson: Boolean = true,
    val mergeSchoolDayLessons: Boolean = true,
    val showYearProgress: Boolean = true,
    val showUsageHints: Boolean = true,
    val showGradeHistory: Boolean = false,
    val showReadMarking: Boolean = true,
    val gradeAverageEnabled: Boolean = true,
    // Only read from old exports, now part of gradeWeights
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val gradeAverageUseWeighting: Boolean? = null,
    val showAllSubjects: Boolean = false,
    val showCollectionsWithoutGrades: Boolean = false,
    val abiturEnabled: Boolean = true,
    val showAbiturCard: Boolean = false,
    val showAbsences: Boolean = true,
    val showNotes: Boolean = true,
    val timetableBlockViewEnabled: Boolean? = null,
    val homeworkEnabled: Boolean? = true,
    val showWebsiteShortcuts: Boolean? = true,
    val websiteDesignEnabled: Boolean? = true,
    val websiteBackgroundEnabled: Boolean? = true,
    val showTeachersWithFirstname: Boolean = false,
    val showOnlyRelevantData: Boolean = true,
    val gradeNotificationsEnabled: Boolean = false,
    val gradeNotificationsIntervalMinutes: Long = 60L,
    val gradeNotificationsWifiOnly: Boolean = false,
    val gradeNotificationsShowGrades: Boolean = false,
    val timetableNotificationsEnabled: Boolean = false,
    val timetableNotificationsLookahead: Int = 5,
    val timetableNotificationsNextWeekFrom: Int = 5,
    val timetableNotificationsTypes: List<String>? = null,
    val timetableNotificationsDetailLimit: Int = 3,
    val requireBiometricAuthentification: Boolean = false,
    val homeCardOrder: List<String> = emptyList(),
)
