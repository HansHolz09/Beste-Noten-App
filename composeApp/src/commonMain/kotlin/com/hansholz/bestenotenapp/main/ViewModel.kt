package com.hansholz.bestenotenapp.main

import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bestenotenapp.composeApp.BuildConfig
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.message_beste_schule_unreachable
import bestenotenapp.composeapp.generated.resources.message_beste_schule_unreachable_check_connection
import bestenotenapp.composeapp.generated.resources.message_change_year_failed
import bestenotenapp.composeapp.generated.resources.message_choose_grades_json
import bestenotenapp.composeapp.generated.resources.message_data_load_failed
import bestenotenapp.composeapp.generated.resources.message_demo_account_activated
import bestenotenapp.composeapp.generated.resources.message_device_sync_deleted
import bestenotenapp.composeapp.generated.resources.message_device_sync_failed
import bestenotenapp.composeapp.generated.resources.message_device_synced
import bestenotenapp.composeapp.generated.resources.message_google_connect_failed
import bestenotenapp.composeapp.generated.resources.message_google_synced
import bestenotenapp.composeapp.generated.resources.message_initialization_failed
import bestenotenapp.composeapp.generated.resources.message_json_without_grades
import bestenotenapp.composeapp.generated.resources.message_logged_in_as
import bestenotenapp.composeapp.generated.resources.message_logged_out_token_remains
import bestenotenapp.composeapp.generated.resources.message_login_expired
import bestenotenapp.composeapp.generated.resources.message_login_failed
import bestenotenapp.composeapp.generated.resources.message_login_incomplete_token_remains
import bestenotenapp.composeapp.generated.resources.message_login_unsupported_role
import bestenotenapp.composeapp.generated.resources.message_mark_as_read_failed
import bestenotenapp.composeapp.generated.resources.message_offline_data_clear_failed
import bestenotenapp.composeapp.generated.resources.message_offline_data_cleared
import bestenotenapp.composeapp.generated.resources.message_open_failed
import bestenotenapp.composeapp.generated.resources.message_token_management
import com.dokar.sonner.TextToastAction
import com.dokar.sonner.Toast
import com.dokar.sonner.ToastType
import com.dokar.sonner.ToasterDefaults
import com.dokar.sonner.ToasterState
import com.hansholz.bestenotenapp.api.BesteSchuleApi
import com.hansholz.bestenotenapp.api.BesteSchuleAuth
import com.hansholz.bestenotenapp.api.BesteSchulePasswordLogin
import com.hansholz.bestenotenapp.api.BesteSchuleUnavailableException
import com.hansholz.bestenotenapp.api.ManagedPersonalAccessToken
import com.hansholz.bestenotenapp.api.codeAuthFlowFactory
import com.hansholz.bestenotenapp.api.createHttpClient
import com.hansholz.bestenotenapp.api.models.Absence
import com.hansholz.bestenotenapp.api.models.Grade
import com.hansholz.bestenotenapp.api.models.GradeCollection
import com.hansholz.bestenotenapp.api.models.Group
import com.hansholz.bestenotenapp.api.models.Interval
import com.hansholz.bestenotenapp.api.models.JournalDay
import com.hansholz.bestenotenapp.api.models.JournalDayStudentCount
import com.hansholz.bestenotenapp.api.models.JournalLessonStudentBySlot
import com.hansholz.bestenotenapp.api.models.JournalLessonStudentCount
import com.hansholz.bestenotenapp.api.models.JournalWeek
import com.hansholz.bestenotenapp.api.models.Level
import com.hansholz.bestenotenapp.api.models.SetCurrentYearRequest
import com.hansholz.bestenotenapp.api.models.SiteStatusResponse
import com.hansholz.bestenotenapp.api.models.Student
import com.hansholz.bestenotenapp.api.models.Subject
import com.hansholz.bestenotenapp.api.models.Teacher
import com.hansholz.bestenotenapp.api.models.TimeTable
import com.hansholz.bestenotenapp.api.models.TimeTableTime
import com.hansholz.bestenotenapp.api.models.User
import com.hansholz.bestenotenapp.api.models.Year
import com.hansholz.bestenotenapp.api.oidcClient
import com.hansholz.bestenotenapp.data.DemoDataGenerator
import com.hansholz.bestenotenapp.data.DemoOptions
import com.hansholz.bestenotenapp.data.ExportData
import com.hansholz.bestenotenapp.data.besteSchuleCacheSize
import com.hansholz.bestenotenapp.data.clearBesteSchuleCache
import com.hansholz.bestenotenapp.google.GoogleApiException
import com.hansholz.bestenotenapp.google.GoogleCalendarApi
import com.hansholz.bestenotenapp.google.GoogleDriveApi
import com.hansholz.bestenotenapp.google.GoogleFeature
import com.hansholz.bestenotenapp.google.KSafeGoogleAuthProvider
import com.hansholz.bestenotenapp.google.MissingGoogleAuthException
import com.hansholz.bestenotenapp.homework.GoogleCalendarHomeworkSyncDataSource
import com.hansholz.bestenotenapp.homework.HomeworkEntry
import com.hansholz.bestenotenapp.homework.KSafeHomeworkRepository
import com.hansholz.bestenotenapp.homework.KSafeHomeworkSyncSettings
import com.hansholz.bestenotenapp.notifications.GradeNotificationEngine
import com.hansholz.bestenotenapp.notifications.GradeNotifications
import com.hansholz.bestenotenapp.notifications.TimetableNotificationEngine
import com.hansholz.bestenotenapp.screens.website.BesteSchuleWebsite
import com.hansholz.bestenotenapp.security.kSafeProvider
import com.hansholz.bestenotenapp.sync.DeviceSync
import com.hansholz.bestenotenapp.utils.IO
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.currentTimeZone
import com.hansholz.bestenotenapp.utils.defaultFileKitDialogSettings
import com.hansholz.bestenotenapp.utils.isSchoolDay
import com.hansholz.bestenotenapp.utils.localizedText
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.parseGradeValue
import com.hansholz.bestenotenapp.utils.runIgnoringErrors
import com.hansholz.bestenotenapp.utils.secondaryStage
import com.hansholz.bestenotenapp.utils.weekNr
import dev.chrisbanes.haze.HazeState
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.readString
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.head
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.utils.io.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.getString
import org.publicvalue.multiplatform.oidc.DefaultOpenIdConnectClient
import org.publicvalue.multiplatform.oidc.OpenIdConnectException
import org.publicvalue.multiplatform.oidc.types.remote.AccessTokenResponse
import kotlin.coroutines.CoroutineContext
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import com.hansholz.bestenotenapp.data.readBesteSchuleCache as readStoredBesteSchuleCache
import com.hansholz.bestenotenapp.data.writeBesteSchuleCache as writeStoredBesteSchuleCache

class ViewModel : ViewModel() {
    val toaster = ToasterState(viewModelScope)
    val kSafe = GradeNotificationEngine.kSafe

    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    private val cacheJson =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    val offlineCacheAvailable = getPlatform() != Platform.WEB

    private val httpClient = createHttpClient()

    val authToken = mutableStateOf<String?>(null)
    private val authClient = DefaultOpenIdConnectClient(httpClient, oidcClient.config)
    private val authFlow = codeAuthFlowFactory.createAuthFlow(authClient)
    private val besteSchuleAuth = BesteSchuleAuth(authClient, kSafe, authToken)

    val studentId = mutableStateOf<String?>(null)
    private val readOnlyToken = mutableStateOf(kSafeProvider(kSafe) { get("readOnlyToken", false) })
    val canWrite get() = !readOnlyToken.value
    val canMarkGradesAsRead get() = canWrite && user.value?.role == "guardian"
    val isBesteSchuleNotReachable = mutableStateOf(false)
    val isUsingOfflineCache = mutableStateOf(false)
    val isBesteSchuleDown = mutableStateOf(false)
    private val api = BesteSchuleApi(httpClient, authToken, studentId) { withContext(Dispatchers.Main) { besteSchuleAuth.getValidAccessToken() } }
    val homeworkSyncSettings = KSafeHomeworkSyncSettings(kSafe)
    val homeworkRevision = mutableIntStateOf(0)
    private val googleAuthProvider = KSafeGoogleAuthProvider(kSafe, httpClient)
    val deviceSync = DeviceSync(kSafe, GoogleDriveApi(httpClient, googleAuthProvider))
    private val homeworkRepository =
        KSafeHomeworkRepository(
            kSafe,
            GoogleCalendarHomeworkSyncDataSource(GoogleCalendarApi(httpClient, googleAuthProvider)),
            homeworkSyncSettings,
            studentId = { if (isDemoAccount.value) "demo" else studentId.value },
            canAutoSync = { !isUsingOfflineCache.value },
        )

    val hazeBackgroundState = HazeState()
    val hazeBackgroundState1 = HazeState()
    val hazeBackgroundState2 = HazeState()
    val hazeBackgroundState3 = HazeState()

    val compactDrawerState = mutableStateOf(DrawerState(DrawerValue.Closed))
    val mediumExpandedDrawerState = mutableStateOf(DrawerState(DrawerValue.Open))

    val user = mutableStateOf<User?>(null)
    val cachedUser = mutableStateOf<User?>(null)
    val level = mutableStateOf<Level?>(null)
    val levelsByYear = mutableStateMapOf<Int, Level>()
    val studentGroupsByYear = mutableStateMapOf<Int, List<Group>>()
    val currentJournalDay = mutableStateOf<JournalDay?>(null)
    val journalWeeks = mutableStateListOf<Pair<String, JournalWeek>>()
    val journalWeekLoadedAt = mutableMapOf<String, Long>()
    val currentTimetable = mutableStateOf<TimeTable?>(null)
    val absences = mutableStateListOf<Pair<String, List<Absence>>>()
    val showAbsences = mutableStateOf(kSafeProvider(kSafe) { get("showAbsences", true) })
    val isAbsenceInfoAvailable = mutableStateOf(true)
    val subjectsAndTeachers = mutableStateListOf<Pair<Subject?, List<Teacher>?>>()
    val teachersAndSubjects = mutableStateListOf<Pair<Teacher?, List<Subject?>>>()
    val subjects = mutableStateListOf<Subject>()

    val gradeCollections = mutableStateListOf<GradeCollection>()
    val gradesBeingMarkedAsRead = mutableStateListOf<Int>()
    val allGradeCollectionsLoaded = mutableStateOf(false)
    val openAbiturTab = mutableStateOf(false)
    val gradesSharedKey = mutableStateOf("grades-card")
    val scrollToAbiturSettings = mutableStateOf(false)
    val years = mutableStateListOf<Year>()
    val intervals = mutableStateListOf<Interval>()
    val noSchoolDates = mutableStateOf<List<LocalDate>?>(null)
    val isNoSchoolDatesLoading = mutableStateOf(false)
    val times = mutableStateListOf<TimeTableTime>()
    val dayStudentCount = mutableStateOf<JournalDayStudentCount?>(null)
    val lessonStudentCount = mutableStateOf<JournalLessonStudentCount?>(null)
    val lessonStudentBySlot = mutableStateListOf<JournalLessonStudentBySlot>()
    val currentDayStudentCount = mutableStateOf<JournalDayStudentCount?>(null)
    val currentLessonStudentCount = mutableStateOf<JournalLessonStudentCount?>(null)
    val currentLessonStudentBySlot = mutableStateListOf<JournalLessonStudentBySlot>()

    private var dataGeneration = 0
    private val loadYearsMutex = Mutex()
    private val loadIntervalsMutex = Mutex()
    private val loadGradeCollectionsMutex = Mutex()
    private val loadAbsencesMutex = Mutex()
    private val loadStudentGroupsMutex = Mutex()
    private val loadCurrentTimetableMutex = Mutex()
    private val journalWeekRequests = mutableMapOf<String, Deferred<JournalWeek?>>()

    val isDemoAccount = mutableStateOf(false)
    var isFirstLogin = false
    private var demoWeekPlan: List<List<Subject>> = emptyList()
    private var demoIntervalsByYear: Map<Int, List<Interval>> = emptyMap()
    private var demoAbsencesByYear: Map<Int, List<Absence>> = emptyMap()
    private var demoDayStudentCountsByYear: Map<Int, JournalDayStudentCount> = emptyMap()
    private var demoLessonStudentCountsByYear: Map<Int, JournalLessonStudentCount> = emptyMap()
    private var demoTotalDayStudentCount: JournalDayStudentCount? = null
    private var demoTotalLessonStudentCount: JournalLessonStudentCount? = null
    private var demoLessonStudentBySlotByYear: Map<Int, List<JournalLessonStudentBySlot>> = emptyMap()
    private var demoTotalLessonStudentBySlot: List<JournalLessonStudentBySlot> = emptyList()

    suspend fun getHomeworkForDate(date: LocalDate): List<HomeworkEntry> = homeworkRepository.getHomeworkForDate(date)

    suspend fun getHomeworkForLesson(
        timetableTimeLessonId: String,
        sourceDate: LocalDate,
    ): List<HomeworkEntry> = homeworkRepository.getHomeworkForLesson(timetableTimeLessonId, sourceDate)

    suspend fun createHomework(entry: HomeworkEntry) {
        homeworkRepository.createHomework(entry)
        homeworkRevision.intValue++
    }

    suspend fun updateHomework(entry: HomeworkEntry) {
        homeworkRepository.updateHomework(entry)
        homeworkRevision.intValue++
    }

    suspend fun markHomeworkDone(
        localId: String,
        done: Boolean,
    ) {
        homeworkRepository.markHomeworkDone(localId, done)
        homeworkRevision.intValue++
    }

    suspend fun deleteHomework(localId: String) {
        homeworkRepository.deleteHomework(localId)
        homeworkRevision.intValue++
    }

    private var foregroundHomeworkSyncJob: Job? = null

    fun onForeground() {
        viewModelScope.launch { syncDevices() }
        if (studentId.value == null ||
            !homeworkSyncSettings.homeworkEnabled || !homeworkSyncSettings.googleSyncEnabled ||
            foregroundHomeworkSyncJob?.isActive == true
        ) {
            return
        }
        foregroundHomeworkSyncJob =
            viewModelScope.launch {
                syncHomeworkNow(showSuccessToast = false, showErrorToast = false)
            }
    }

    suspend fun syncHomeworkNow(
        showSuccessToast: Boolean = true,
        showErrorToast: Boolean = true,
    ) {
        if (!homeworkSyncSettings.googleSyncEnabled) {
            homeworkSyncSettings.lastSyncError = null
            return
        }
        if (!homeworkSyncSettings.homeworkEnabled) return
        homeworkRepository.syncNow()
        homeworkRevision.intValue++
        if (!homeworkSyncSettings.googleSyncEnabled) {
            homeworkSyncSettings.lastSyncError = null
            return
        }
        homeworkSyncSettings.lastSyncError?.let {
            if (showErrorToast) {
                toaster.show(
                    Toast(
                        message = it,
                        type = ToastType.Error,
                        duration = ToasterDefaults.DurationLong,
                    ),
                )
            }
        } ?: run {
            if (showSuccessToast) {
                toaster.show(
                    Toast(
                        message = localizedText(Res.string.message_google_synced),
                        type = ToastType.Success,
                    ),
                )
            }
        }
    }

    private var googleConnection: Job? = null

    private suspend fun connectGoogle(feature: GoogleFeature): Boolean {
        while (googleConnection?.isCompleted == false) googleConnection?.cancelAndJoin()
        try {
            coroutineScope {
                val otherActiveFeature =
                    when (feature) {
                        GoogleFeature.CALENDAR -> GoogleFeature.DEVICE_SYNC.takeIf { deviceSync.state.enabled }
                        GoogleFeature.DEVICE_SYNC -> GoogleFeature.CALENDAR.takeIf { homeworkSyncSettings.googleSyncEnabled }
                    }
                val connection = async { googleAuthProvider.connect(feature, otherActiveFeature) }
                googleConnection = connection
                connection.await()
            }
            return true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            toaster.show(
                Toast(
                    message = e.message ?: localizedText(Res.string.message_google_connect_failed),
                    type = ToastType.Error,
                    duration = ToasterDefaults.DurationLong,
                ),
            )
            return false
        }
    }

    suspend fun connectGoogleCalendarForHomework(): Boolean {
        if (!connectGoogle(GoogleFeature.CALENDAR)) return false
        homeworkSyncSettings.lastSyncError = null
        homeworkSyncSettings.googleSyncEnabled = true
        return true
    }

    suspend fun disconnectGoogleCalendarForHomework() {
        googleConnection?.cancel()
        homeworkSyncSettings.googleSyncEnabled = false
        homeworkSyncSettings.googleCalendarId = null
        homeworkSyncSettings.googleCalendarResolved = false
        homeworkSyncSettings.nextSyncToken = null
        homeworkSyncSettings.lastSyncError = null
        if (!deviceSync.state.enabled) googleAuthProvider.signOut()
    }

    suspend fun connectDeviceSync() {
        if (connectGoogle(GoogleFeature.DEVICE_SYNC)) deviceSync.setEnabled(true)
    }

    suspend fun disconnectDeviceSync() {
        googleConnection?.cancel()
        deviceSync.setEnabled(false)
        if (!homeworkSyncSettings.googleSyncEnabled) googleAuthProvider.signOut()
    }

    suspend fun syncDevices(
        ask: Boolean = false,
        showToast: Boolean = false,
    ) {
        if (user.value == null || isDemoAccount.value) return
        try {
            deviceSync.sync(ask)
            if (showToast && !deviceSync.showConflictDialog) {
                toaster.show(
                    Toast(
                        message = localizedText(Res.string.message_device_synced),
                        type = ToastType.Success,
                    ),
                )
            }
        } catch (e: Exception) {
            if (e is CancellationException && e !is TimeoutCancellationException) throw e
            e.printStackTrace()
            if (showToast || (ask && e is MissingGoogleAuthException)) showDeviceSyncError(e)
        }
    }

    suspend fun deleteSyncedData() {
        try {
            deviceSync.deleteAll()
            disconnectDeviceSync()
            toaster.show(
                Toast(
                    message = localizedText(Res.string.message_device_sync_deleted),
                    type = ToastType.Success,
                ),
            )
        } catch (e: Exception) {
            if (e is CancellationException && e !is TimeoutCancellationException) throw e
            e.printStackTrace()
            showDeviceSyncError(e)
        }
    }

    private fun showDeviceSyncError(e: Exception) {
        toaster.show(
            Toast(
                message = e.message?.takeIf { e is MissingGoogleAuthException || e is GoogleApiException } ?: localizedText(Res.string.message_device_sync_failed),
                type = ToastType.Error,
                duration = ToasterDefaults.DurationLong,
            ),
        )
    }

    private fun couldReachBesteSchule() {
        isBesteSchuleNotReachable.value = false
        isUsingOfflineCache.value = false
        isBesteSchuleDown.value = false
    }

    private var besteSchuleRetryJob: Job? = null

    private fun useOfflineCache(besteSchuleDown: Boolean = false) {
        isBesteSchuleNotReachable.value = false
        isUsingOfflineCache.value = true
        isBesteSchuleDown.value = besteSchuleDown
        if (besteSchuleRetryJob?.isActive == true) return
        besteSchuleRetryJob =
            viewModelScope.launch {
                while (isUsingOfflineCache.value && !authToken.value.isNullOrEmpty()) {
                    delay(5.seconds)
                    try {
                        user.value = fetchUser()
                        user.value?.let { runIgnoringErrors { writeBesteSchuleCache("user", it) } }
                        couldReachBesteSchule()
                        if (homeworkSyncSettings.googleSyncEnabled) {
                            homeworkRepository.syncNow()
                            homeworkRevision.intValue++
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        if (!e.isConnectionFailure()) {
                            besteSchuleRequestFailed(e)
                            return@launch
                        }
                    }
                }
            }
    }

    private fun couldNotReachBesteSchule() {
        isUsingOfflineCache.value = false
        isBesteSchuleDown.value = false
        if (isBesteSchuleNotReachable.value) return
        isBesteSchuleNotReachable.value = true
        toaster.show(
            Toast(
                message = localizedText(Res.string.message_beste_schule_unreachable),
                type = ToastType.Error,
            ),
        )
    }

    private var hasShownBesteSchuleError = false

    private fun besteSchuleRequestFailed(e: Exception) {
        couldReachBesteSchule()
        if (hasShownBesteSchuleError || studentId.value == null) return
        hasShownBesteSchuleError = true
        val unauthorized = e is ClientRequestException && e.response.status == HttpStatusCode.Unauthorized
        toaster.show(
            Toast(
                message = localizedText(if (unauthorized) Res.string.message_login_expired else Res.string.message_data_load_failed),
                type = ToastType.Error,
            ),
        )
    }

    private suspend fun fetchUser(): User {
        var me: User? = null
        val userId =
            user.value?.id ?: readBesteSchuleCache<User>("user")?.id ?: api
                .user()
                .data
                .also { me = it }
                .id
        return try {
            api.usersShow(userId).data
        } catch (e: ClientRequestException) {
            if (e.response.status == HttpStatusCode.Unauthorized) throw e
            e.printStackTrace()
            me ?: api.user().data
        }
    }

    private suspend inline fun <reified T> readBesteSchuleCache(key: String): T? {
        if (!offlineCacheAvailable) return null
        val student = studentId.value ?: return null
        val generation = dataGeneration
        return withContext(Dispatchers.Default) {
            readStoredBesteSchuleCache(student, key)?.let {
                runCatching { cacheJson.decodeFromString<T>(it) }.getOrNull()
            }
        }?.takeIf { generation == dataGeneration }
    }

    private suspend inline fun <reified T> writeBesteSchuleCache(
        key: String,
        value: T,
    ) {
        if (!offlineCacheAvailable) return
        val student = studentId.value ?: return
        withContext(Dispatchers.Default) {
            writeStoredBesteSchuleCache(student, key, cacheJson.encodeToString(value))
        }
    }

    private suspend inline fun <reified T> loadBesteSchuleData(
        key: String,
        crossinline request: suspend () -> T,
    ): T? {
        if (isUsingOfflineCache.value) return readBesteSchuleCache(key)
        val generation = dataGeneration
        val optional = currentCoroutineContext()[OptionalRequest] != null
        return try {
            val result = withTimeout(10.seconds) { withContext(Dispatchers.Default) { request() } }
            if (generation != dataGeneration) return null
            if (result != null) runIgnoringErrors { writeBesteSchuleCache(key, result) }
            if (generation != dataGeneration) return null
            if (!optional && !isUsingOfflineCache.value) couldReachBesteSchule()
            result
        } catch (e: Exception) {
            if (e is CancellationException && e !is TimeoutCancellationException) throw e
            if (optional || generation != dataGeneration) return null
            if (isUsingOfflineCache.value) return readBesteSchuleCache(key)
            if (e !is TimeoutCancellationException) e.printStackTrace()
            if (e is TimeoutCancellationException || e.isConnectionFailure()) {
                val cached = readBesteSchuleCache<T>(key)
                val hasCache =
                    cached != null ||
                        (offlineCacheAvailable && user.value != null) ||
                        (key != "user" && readBesteSchuleCache<User>("user") != null)
                if (generation != dataGeneration) return null
                if (hasCache) {
                    useOfflineCache(e is BesteSchuleUnavailableException)
                } else if (!isUsingOfflineCache.value) {
                    couldNotReachBesteSchule()
                }
                cached
            } else {
                besteSchuleRequestFailed(e)
                readBesteSchuleCache(key)
            }
        }
    }

    private suspend fun <T> Mutex.loadIf(
        condition: () -> Boolean,
        load: suspend () -> T?,
        store: (T) -> Unit,
    ) = withLock {
        if (!condition()) return@withLock
        val generation = dataGeneration
        load()?.let { if (generation == dataGeneration) store(it) }
    }

    suspend fun clearOfflineCache() {
        try {
            clearBesteSchuleCache()
            toaster.show(
                Toast(
                    message = localizedText(Res.string.message_offline_data_cleared),
                    type = ToastType.Success,
                ),
            )
        } catch (e: Exception) {
            e.printStackTrace()
            toaster.show(
                Toast(
                    message = localizedText(Res.string.message_offline_data_clear_failed),
                    type = ToastType.Error,
                ),
            )
        }
    }

    suspend fun offlineCacheSize() = besteSchuleCacheSize()

    suspend fun getAccessToken(): Boolean {
        // On web a closed popup never returns and cannot be canceled
        val request = viewModelScope.async { authFlow.getAccessToken() }
        try {
            besteSchuleAuth.setTokenResponse(withTimeoutOrNull(5.minutes) { request.await() } ?: return false)
            return !authToken.value.isNullOrEmpty()
        } catch (e: OpenIdConnectException.UnsuccessfulTokenRequest) {
            try {
                val withUnknownKeys = Json { ignoreUnknownKeys = true }
                besteSchuleAuth.setTokenResponse(withUnknownKeys.decodeFromString<AccessTokenResponse>(e.body ?: ""))
                return !authToken.value.isNullOrEmpty()
            } catch (e: Exception) {
                e.printStackTrace()
                return false
            }
        } finally {
            request.cancel()
        }
    }

    fun acceptManagedPat(credential: ManagedPersonalAccessToken) = besteSchuleAuth.setManagedPat(credential)

    suspend fun discardManagedPat(
        credential: ManagedPersonalAccessToken,
        openTokenManagement: () -> Unit,
    ) {
        val revoked =
            try {
                withTimeout(5.seconds) { BesteSchulePasswordLogin.revoke(credential.id, credential.sessionCookies) }
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                false
            } catch (_: Exception) {
                false
            }
        if (!revoked) {
            toaster.show(
                Toast(
                    message = localizedText(Res.string.message_login_incomplete_token_remains),
                    action = TextToastAction(getString(Res.string.message_token_management)) { openTokenManagement() },
                    type = ToastType.Warning,
                    duration = 15.seconds,
                ),
            )
        }
        besteSchuleAuth.clear()
    }

    private fun registerLogin() {
        kSafeProvider(kSafe) {
            isFirstLogin = get("greetedVersion", "").isEmpty()
            if (isFirstLogin) put("greetedVersion", BuildConfig.VERSION_NAME)
        }
    }

    suspend fun login(
        stayLoggedIn: Boolean,
        isLoading: (Boolean) -> Unit,
        applySettings: (timetableBlockViewEnabled: Boolean) -> Unit,
        onNavigateHome: () -> Unit,
        chooseStudent: suspend (List<Student>) -> String,
        handleToken: suspend () -> Unit,
    ): Boolean =
        kSafeProvider(kSafe) {
            isLoading(true)
            clearOpenedGrades()
            try {
                handleToken()
                val user = init() ?: error("User could not be loaded")
                if (user.role !in listOf("student", "guardian")) {
                    toaster.show(
                        Toast(
                            message = localizedText(Res.string.message_login_unsupported_role),
                            type = ToastType.Error,
                        ),
                    )
                    isLoading(false)
                    false
                } else {
                    val students = user.students.orEmpty()
                    val id = if (students.size > 1) chooseStudent(students) else students.first().id.toString()
                    studentId.value = id
                    put("studentId", id)
                    homeworkRepository.assignUnlinkedHomework(id)
                    readOnlyToken.value =
                        try {
                            withTimeoutOrNull(5.seconds) { api.yearSetCurrent(SetCurrentYearRequest(user.config?.yearId)) }
                            false
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            e is ClientRequestException && e.response.status == HttpStatusCode.Forbidden
                        }
                    writeBesteSchuleCache("user", user)

                    loadCurrentLevel()
                    val isSecondaryStage =
                        if (kSafe.getKeyInfo("timetableBlockViewEnabled") == null) {
                            (level.value?.secondaryStage() == SecondaryStage.TWO).also { deviceSync.setAutomaticValue("timetableBlockViewEnabled", it) }
                        } else {
                            get("timetableBlockViewEnabled", false)
                        }
                    put("timetableBlockViewEnabled", isSecondaryStage)
                    applySettings(isSecondaryStage)

                    if (stayLoggedIn) {
                        besteSchuleAuth.persist()
                        if (readOnlyToken.value) put("readOnlyToken", true)
                        GradeNotifications.onLogin()
                    }

                    registerLogin()
                    onNavigateHome()
                    toaster.show(
                        Toast(
                            message = localizedText(Res.string.message_logged_in_as, user.username.orEmpty()),
                            type = ToastType.Success,
                        ),
                    )
                    true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                toaster.show(
                    Toast(
                        message = localizedText(Res.string.message_login_failed),
                        type = ToastType.Error,
                    ),
                )
                isLoading(false)
                false
            }
        }

    fun loginDemo(
        options: DemoOptions,
        isLoading: (Boolean) -> Unit,
        applySettings: (timetableBlockViewEnabled: Boolean) -> Unit,
        onNavigateHome: () -> Unit,
    ) {
        isLoading(true)
        try {
            GradeNotifications.onLogout()
            onCleared()
            val data = DemoDataGenerator.generateInitialData(options)
            years.addAll(data.years)
            subjects.addAll(data.subjects)
            gradeCollections.addAll(data.gradeCollections)
            allGradeCollectionsLoaded.value = true
            currentTimetable.value = data.timeTable
            demoWeekPlan = data.weekPlan
            demoIntervalsByYear = data.intervalsByYear
            demoAbsencesByYear = data.absencesByYear
            demoDayStudentCountsByYear = data.dayStudentCountsByYear
            demoLessonStudentCountsByYear = data.lessonStudentCountsByYear
            demoLessonStudentBySlotByYear = data.lessonStudentBySlotByYear
            demoTotalDayStudentCount = data.totalDayStudentCount
            demoTotalLessonStudentCount = data.totalLessonStudentCount
            demoTotalLessonStudentBySlot = data.totalLessonStudentBySlot
            level.value = data.level
            levelsByYear.putAll(data.levelsByYear)
            studentGroupsByYear.putAll(data.groupsByYear)
            user.value = data.user
            studentId.value = data.student.id.toString()
            isDemoAccount.value = true
            registerLogin()
            val timetableBlockViewEnabled = data.level.secondaryStage() == SecondaryStage.TWO
            applySettings(timetableBlockViewEnabled)
            onNavigateHome()
            toaster.show(
                Toast(
                    message = localizedText(Res.string.message_demo_account_activated),
                    type = ToastType.Success,
                ),
            )
        } finally {
            isLoading(false)
        }
    }

    suspend fun openGradesFromJson(onNavigateToGrades: () -> Unit) =
        withContext(Dispatchers.IO) {
            try {
                val file =
                    FileKit.openFilePicker(
                        type = FileKitType.File("json"),
                        dialogSettings = defaultFileKitDialogSettings(getString(Res.string.message_choose_grades_json)),
                    )
                file?.let { file ->
                    val data = json.decodeFromString<ExportData>(file.readString())
                    if (data.containsGradeYears != true || data.gradeYears?.first.isNullOrEmpty()) {
                        toaster.show(
                            Toast(
                                message = localizedText(Res.string.message_json_without_grades),
                                type = ToastType.Error,
                            ),
                        )
                        return@withContext
                    }
                    gradeCollections.clear()
                    years.clear()
                    levelsByYear.clear()
                    gradeCollections.addAll(data.gradeYears.first)
                    years.addAll(data.gradeYears.second)
                    levelsByYear.putAll(data.gradeLevels ?: inferLevels(data.gradeYears.first, data.gradeYears.second))
                    level.value = levelsByYear[years.lastOrNull()?.id]
                    allGradeCollectionsLoaded.value = true
                    onNavigateToGrades()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                toaster.show(
                    Toast(
                        message = localizedText(Res.string.message_open_failed),
                        type = ToastType.Error,
                    ),
                )
            }
        }

    fun clearOpenedGrades() {
        gradeCollections.clear()
        years.clear()
        levelsByYear.clear()
        level.value = null
        allGradeCollectionsLoaded.value = false
    }

    suspend fun logout(
        onNavigateToLogin: suspend () -> Unit = {},
        openTokenManagement: () -> Unit,
    ) {
        val managedPat = besteSchuleAuth.managedPatSession()
        kSafe.deleteDirect("studentId")
        if (readOnlyToken.value) kSafe.deleteDirect("readOnlyToken")
        besteSchuleAuth.clear()
        onNavigateToLogin()
        studentId.value = null
        readOnlyToken.value = false
        deviceSync.discardConflict()
        isDemoAccount.value = false
        GradeNotifications.onLogout()
        onCleared()
        val revoked =
            managedPat?.let {
                try {
                    withTimeout(5.seconds) { BesteSchulePasswordLogin.revoke(it.id, it.cookies) }
                } catch (_: Exception) {
                    false
                }
            }
        if (revoked == false) {
            toaster.show(
                Toast(
                    message = localizedText(Res.string.message_logged_out_token_remains),
                    action = TextToastAction(getString(Res.string.message_token_management)) { openTokenManagement() },
                    type = ToastType.Warning,
                    duration = 15.seconds,
                ),
            )
        }
    }

    suspend fun getWebsiteAccessToken(): String? = if (isDemoAccount.value) null else besteSchuleAuth.getValidAccessToken()

    var websiteStartUrl: String? = null
    private var isCheckingWebsite = false

    suspend fun prepareWebsite(url: String): Boolean {
        if (isCheckingWebsite) return false
        isCheckingWebsite = true
        val reachable =
            try {
                withTimeout(6.seconds) { httpClient.head(BesteSchuleWebsite.ORIGIN) }
                true
            } catch (_: TimeoutCancellationException) {
                false
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                !e.isConnectionFailure()
            } finally {
                isCheckingWebsite = false
            }
        if (reachable) {
            websiteStartUrl = url
        } else {
            toaster.show(
                Toast(
                    message = localizedText(Res.string.message_beste_schule_unreachable_check_connection),
                    type = ToastType.Error,
                ),
            )
        }
        return reachable
    }

    suspend fun closeOrOpenDrawer(isCompactWindow: Boolean) {
        if (isCompactWindow) {
            if (compactDrawerState.value.isClosed) {
                compactDrawerState.value.open()
            } else {
                compactDrawerState.value.close()
            }
        } else {
            if (mediumExpandedDrawerState.value.isClosed) {
                mediumExpandedDrawerState.value.open()
            } else {
                mediumExpandedDrawerState.value.close()
            }
        }
    }

    suspend fun init(): User? {
        if (isDemoAccount.value) {
            return user.value
        }
        if (!authToken.value.isNullOrEmpty()) {
            user.value = loadBesteSchuleData("user") { fetchUser() }
            loadCurrentLevel()
        }
        return user.value
    }

    private suspend fun getYears(): List<Year>? {
        if (isDemoAccount.value) {
            return years.toList()
        }
        return loadBesteSchuleData<List<Year>>("years") { api.yearIndex().data }?.also { loadLevels(it) }
    }

    suspend fun loadYears(refresh: Boolean = false) =
        loadYearsMutex.loadIf({ refresh || years.isEmpty() }, ::getYears) {
            years.clear()
            years.addAll(it)
        }

    fun levelFor(collection: GradeCollection): Level? = collection.interval?.yearId?.let { levelsByYear[it] } ?: if (collection.interval == null) level.value else null

    suspend fun loadStudentGroups(yearIds: Collection<Int>) {
        if (isDemoAccount.value || yearIds.isEmpty()) return
        loadStudentGroupsMutex.withLock {
            val generation = dataGeneration
            val missingYearIds = (yearIds.toSet() - studentGroupsByYear.keys).sorted()
            if (missingYearIds.isEmpty()) return
            if (isUsingOfflineCache.value) {
                missingYearIds.forEach { yearId ->
                    readBesteSchuleCache<List<Group>>("student_groups_$yearId")?.let {
                        studentGroupsByYear[yearId] = it
                    }
                }
                return
            }
            val groups =
                loadBesteSchuleData<List<Group>>(
                    "student_groups_${missingYearIds.joinToString("-")}",
                ) {
                    api.groupsIndex(filterStudent = studentId.value, filterYear = missingYearIds.joinToString(",")).data
                } ?: return
            val groupsByYear = groups.groupBy(Group::yearId)
            missingYearIds.forEach { yearId ->
                if (generation != dataGeneration) return
                val yearGroups = groupsByYear[yearId].orEmpty()
                studentGroupsByYear[yearId] = yearGroups
                runIgnoringErrors { writeBesteSchuleCache("student_groups_$yearId", yearGroups) }
            }
        }
    }

    private suspend fun loadLevels(years: List<Year>) {
        if (years.all { it.id in levelsByYear }) return
        val yearIds = years.map { it.id }.sorted()
        val groups =
            loadBesteSchuleData("meta_groups_${yearIds.joinToString("-")}") {
                api
                    .groupsIndex(
                        include = listOf("level"),
                        filterMeta = true,
                        filterYear = yearIds.joinToString(","),
                    ).data
            } ?: return
        val yearGroups =
            years
                .filter { it.id !in levelsByYear }
                .mapNotNull { year ->
                    groups
                        .firstOrNull { group -> group.yearId == year.id }
                        ?.let { year.id to it }
                }
        coroutineScope {
            yearGroups
                .map { [yearId, group] -> async { yearId to (group.level ?: loadLevel(group.id, yearId)) } }
                .awaitAll()
                .forEach { [yearId, loadedLevel] -> loadedLevel?.let { levelsByYear[yearId] = it } }
        }
    }

    private suspend fun loadCurrentLevel() {
        val currentYear = user.value?.year
        val currentYearId = user.value?.config?.yearId ?: currentYear?.id
        user.value
            ?.students
            ?.find { it.id.toString() == studentId.value }
            ?.metaGroups
            ?.let { groups -> groups.firstOrNull { it.yearId == currentYearId } ?: groups.lastOrNull() }
            ?.let { group ->
                loadLevel(group.id)?.let {
                    currentYearId?.let { yearId -> levelsByYear[yearId] = it }
                    level.value = it
                }
            }
    }

    private suspend fun loadLevel(
        groupId: Int,
        yearId: Int? = null,
    ): Level? =
        loadBesteSchuleData("level_$groupId") {
            api.groupsShow(groupId, listOf("level"), yearId).data.level
        }

    private fun inferLevels(
        collections: List<GradeCollection>,
        years: List<Year>,
    ): Map<Int, Level> =
        years.associate { year ->
            val isSecondaryTwo =
                collections
                    .asSequence()
                    .filter { it.interval?.yearId == year.id }
                    .flatMap { it.grades.orEmpty().asSequence() }
                    .mapNotNull { parseGradeValue(it.value) }
                    .any { it == 0f || it > 6f }
            year.id to
                Level(
                    id = year.id,
                    name = year.name,
                    intervalType = if (isSecondaryTwo) "Sek 2" else "Sek 1",
                    timeType = if (isSecondaryTwo) "Sek 2" else "Sek 1",
                    bestGrade = if (isSecondaryTwo) 15 else 1,
                    worstGrade = if (isSecondaryTwo) 0 else 6,
                )
        }

    private suspend fun getIntervals(): List<Interval>? {
        if (isDemoAccount.value) {
            delay(250.milliseconds)
            return years.lastOrNull()?.let { demoIntervalsByYear[it.id] }.orEmpty()
        }
        val id = studentId.value ?: return null
        return loadBesteSchuleData("intervals") { api.studentsShow(id, listOf("intervals")).data.intervals }
    }

    suspend fun loadIntervals(refresh: Boolean = false) =
        loadIntervalsMutex.loadIf({ refresh || intervals.isEmpty() }, ::getIntervals) {
            intervals.clear()
            intervals.addAll(it)
        }

    fun loadNoSchoolDates() {
        if (noSchoolDates.value != null || isNoSchoolDatesLoading.value) return
        viewModelScope.launch {
            isNoSchoolDatesLoading.value = true
            getNoSchoolDates()?.let { noSchoolDates.value = it }
            isNoSchoolDatesLoading.value = false
        }
    }

    fun isSelectableDate(utcTimeMillis: Long) = isSchoolDay(Instant.fromEpochMilliseconds(utcTimeMillis).toLocalDateTime(TimeZone.UTC).date, noSchoolDates.value.orEmpty(), years)

    suspend fun getNoSchoolDates(): List<LocalDate>? {
        if (isDemoAccount.value) {
            delay(250.milliseconds)
            return currentTimetable.value?.noSchoolDates?.mapNotNull(::parseDateOrNull)
        }
        loadYears()
        return loadBesteSchuleData("noSchoolDates") {
            api
                .timeTablesIndex(filterYear = years.joinToString(",") { it.id.toString() })
                .data
                .groupBy { timeTable -> years.find { timeTable.validFrom in it.from..it.to } }
                .values
                .flatMap { timeTables -> timeTables.maxBy { it.validFrom }.noSchoolDates.orEmpty() }
        }?.mapNotNull(::parseDateOrNull)
    }

    suspend fun getCachedNoSchoolDates(): List<LocalDate>? =
        if (isDemoAccount.value) getNoSchoolDates() else readBesteSchuleCache<List<String>>("noSchoolDates")?.mapNotNull(::parseDateOrNull)

    suspend fun getSiteStatus(): SiteStatusResponse? {
        if (isDemoAccount.value) return null
        return try {
            api.siteStatusIndex().data
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getTimes(): List<TimeTableTime>? = loadBesteSchuleData("times") { api.timeTableTimesIndex().data }

    suspend fun getDayStudentCount(year: Year? = null): JournalDayStudentCount? {
        if (isDemoAccount.value) {
            delay(250.milliseconds)
            return year?.let { demoDayStudentCountsByYear[it.id] } ?: demoTotalDayStudentCount
        }
        return loadBesteSchuleData("dayStudentCount_${year?.id ?: "all"}") {
            api.journalDayStudentStatisticsCount(filterRange = year?.let { "${it.from},${it.to}" }).data.firstOrNull()
        }
    }

    suspend fun getLessonStudentCount(year: Year? = null): JournalLessonStudentCount? {
        if (isDemoAccount.value) {
            delay(250.milliseconds)
            return year?.let { demoLessonStudentCountsByYear[it.id] } ?: demoTotalLessonStudentCount
        }
        return loadBesteSchuleData("lessonStudentCount_${year?.id ?: "all"}") {
            api.journalLessonStudentStatisticsCount(filterYear = year?.id?.toString() ?: years.joinToString(",") { it.id.toString() }).data.firstOrNull()
        }
    }

    suspend fun getLessonStudentBySlot(year: Year? = null): List<JournalLessonStudentBySlot>? {
        if (isDemoAccount.value) {
            delay(250.milliseconds)
            return if (year == null) demoTotalLessonStudentBySlot else demoLessonStudentBySlotByYear[year.id].orEmpty()
        }
        return loadBesteSchuleData("lessonStudentBySlot_${year?.id ?: "all"}") {
            year
                ?.let {
                    api.journalLessonStudentStatisticsBySlot(filterYear = it.id.toString()).data
                }
                ?: api.journalLessonStudentStatisticsBySlot(filterYear = years.joinToString(",") { it.id.toString() }).data
        }
    }

    suspend fun getCollections(filterYears: List<Year>? = null): List<GradeCollection>? {
        if (isDemoAccount.value) {
            delay(1.seconds)
            val filterYearIds = filterYears.orEmpty().mapTo(mutableSetOf()) { it.id }
            return if (filterYears.isNullOrEmpty()) {
                gradeCollections.toList()
            } else {
                gradeCollections.filter { it.interval?.yearId in filterYearIds || it.intervalId in filterYearIds }
            }
        }
        filterYears?.let { loadLevels(it) }
        val currentStudentId = studentId.value
        return loadBesteSchuleData(
            "collections_${filterYears.orEmpty().map { it.id }.sorted().joinToString("-").ifBlank { "all" }}",
        ) {
            val includes = listOf("grades", "interval", "grades.histories", "histories")
            if (filterYears.isNullOrEmpty()) {
                getCollectionsPages(includes)
            } else {
                coroutineScope {
                    filterYears
                        .map { year ->
                            async {
                                getCollectionsPages(
                                    includes = includes,
                                    filterYear = year.id.toString(),
                                )
                            }
                        }.awaitAll()
                        .flatten()
                }
            }
        }?.also { collections ->
            currentStudentId?.let { id ->
                GradeNotificationEngine.markGradesAsSeen(collections.flatMap { it.grades.orEmpty() }.mapTo(mutableSetOf()) { it.id }, id)
            }
        }
    }

    suspend fun loadGradeCollections() =
        loadGradeCollectionsMutex.loadIf({ gradeCollections.isEmpty() }, { getCollections() }) {
            gradeCollections.addAll(it)
        }

    suspend fun loadMissingGradeCollections(filterYears: List<Year>) {
        fun missingYears() = filterYears.filter { year -> gradeCollections.none { it.interval?.yearId == year.id } }
        loadGradeCollectionsMutex.loadIf({ missingYears().isNotEmpty() }, { getCollections(missingYears()) }) {
            gradeCollections.addAll(it)
        }
    }

    suspend fun loadAllGradeCollections() =
        loadGradeCollectionsMutex.loadIf({ !allGradeCollectionsLoaded.value }, { getCollections(years) }) {
            gradeCollections.clear()
            gradeCollections.addAll(it)
            allGradeCollectionsLoaded.value = true
        }

    suspend fun reloadGradeCollections(
        filterYears: List<Year>? = null,
        replaces: (GradeCollection) -> Boolean = { true },
    ) = loadGradeCollectionsMutex.loadIf({ true }, { getCollections(filterYears) }) {
        val ids = it.mapTo(mutableSetOf()) { collection -> collection.id }
        gradeCollections.removeAll { collection -> replaces(collection) || collection.id in ids }
        gradeCollections.addAll(it)
    }

    suspend fun markGradeAsRead(grade: Grade) {
        if (!canMarkGradesAsRead || grade.id in gradesBeingMarkedAsRead) return
        val currentStudentId = studentId.value
        gradesBeingMarkedAsRead.add(grade.id)
        try {
            val response = api.gradeMarkRead(grade.id.toString())
            if (response.status.isSuccess()) {
                if (studentId.value != currentStudentId) return
                gradeCollections.indices.forEach { index ->
                    val collection = gradeCollections[index]
                    if (collection.grades?.any { it.id == grade.id } == true) {
                        gradeCollections[index] =
                            collection.copy(
                                grades =
                                    collection.grades.map {
                                        if (it.id == grade.id) it.copy(read = true) else it
                                    },
                            )
                    }
                }
            } else {
                toaster.show(Toast(message = localizedText(Res.string.message_mark_as_read_failed), type = ToastType.Error))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            toaster.show(Toast(message = localizedText(Res.string.message_mark_as_read_failed), type = ToastType.Error))
        } finally {
            gradesBeingMarkedAsRead.remove(grade.id)
        }
    }

    suspend fun getJournalWeek(
        date: LocalDate? = null,
        useCached: Boolean = true,
        getAbsences: Boolean = false,
    ): JournalWeek? {
        val today =
            Clock.System
                .now()
                .toLocalDateTime(currentTimeZone)
                .date
        if (currentJournalDay.value?.date != today.toString()) currentJournalDay.value = null
        val targetDate =
            date
                ?: when (today.dayOfWeek) {
                    DayOfWeek.SATURDAY -> today.plus(2, DateTimeUnit.DAY)
                    DayOfWeek.SUNDAY -> today.plus(1, DateTimeUnit.DAY)
                    else -> today
                }
        val currentNr = today.weekNr
        val nr = targetDate.weekNr
        if (isDemoAccount.value) {
            val cachedWeek = if (useCached) journalWeeks.firstOrNull { it.first == nr }?.second else null
            val week = cachedWeek ?: DemoDataGenerator.generateJournalWeek(targetDate, demoWeekPlan, level.value!!.id, currentTimetable.value?.noSchoolDates.orEmpty())
            if (cachedWeek == null) {
                delay(1.seconds)
                journalWeeks.removeAll { it.first == nr }
                journalWeeks.add(nr to week)
            }
            if (date == null || nr == currentNr) updateCurrentJournalDay(week)
            return week
        }
        val year =
            date?.let {
                years
                    .firstOrNull { schoolYear ->
                        val fromDate = parseDateOrNull(schoolYear.from) ?: return@firstOrNull false
                        val toDate = parseDateOrNull(schoolYear.to) ?: return@firstOrNull false
                        date in fromDate..toDate
                    }?.id
                    ?.toString()
            }
        val week =
            coroutineScope {
                if (getAbsences && year != null) launch { loadAbsences(year, refresh = !useCached) }
                val cachedWeek = if (useCached) journalWeeks.firstOrNull { it.first == nr }?.second else null
                cachedWeek ?: loadJournalWeek(nr, year)
            } ?: return null
        if (date == null || nr == currentNr) updateCurrentJournalDay(week)
        return week
    }

    private suspend fun loadJournalWeek(
        nr: String,
        year: String?,
    ): JournalWeek? =
        journalWeekRequests
            .getOrPut(nr) {
                val generation = dataGeneration
                viewModelScope.async(start = CoroutineStart.LAZY) {
                    try {
                        var isFresh = false
                        loadBesteSchuleData("journalWeek_$nr") {
                            api.journalWeekShow(nr, year, true, "days.lessons").data.also { isFresh = true }
                        }?.takeIf { generation == dataGeneration }
                            ?.also { week ->
                                journalWeeks.removeAll { it.first == nr }
                                journalWeeks.add(nr to week)
                                if (isFresh) journalWeekLoadedAt[week.id] = Clock.System.now().toEpochMilliseconds() else journalWeekLoadedAt.remove(week.id)
                            }
                    } finally {
                        if (generation == dataGeneration) journalWeekRequests.remove(nr)
                    }
                }
            }.await()

    private fun updateCurrentJournalDay(week: JournalWeek) {
        val today =
            Clock.System
                .now()
                .toLocalDateTime(currentTimeZone)
                .date
        currentJournalDay.value = week.days?.find { it.date == today.toString() }
    }

    suspend fun getSubjectsAndTeachers(): List<Pair<Subject?, List<Teacher>?>>? {
        if (isDemoAccount.value) delay(500.milliseconds)
        val timetable = getCurrentTimetable() ?: return null
        return timetable.lessons
            ?.groupBy { it.subject }
            ?.map {
                it.key to
                    it.value
                        .flatMap { lesson -> lesson.teachers.orEmpty() }
                        .toSet()
                        .toList()
            }
    }

    suspend fun getTeachersAndSubjects(): List<Pair<Teacher?, List<Subject?>>>? {
        if (isDemoAccount.value) delay(500.milliseconds)
        val timetable = getCurrentTimetable() ?: return null
        return timetable.lessons
            ?.flatMap { lesson -> lesson.teachers.orEmpty().map { it to lesson.subject } }
            ?.groupBy({ it.first }, { it.second })
            ?.map { it.key to it.value.distinct() }
            ?.sortedWith(
                compareBy(
                    {
                        it.first.name
                            ?.lowercase()
                            ?.replace('ä', 'a')
                            ?.replace('ö', 'o')
                            ?.replace('ü', 'u')
                    },
                    { it.first.forename },
                ),
            )
    }

    suspend fun getSubjects(): List<Subject>? {
        if (isDemoAccount.value) {
            delay(500.milliseconds)
            return subjects.toList()
        }
        return loadBesteSchuleData("subjects") { api.subjectsIndex().data }
    }

    suspend fun loadAbsences(
        yearId: String,
        refresh: Boolean = false,
    ) = loadAbsencesMutex.loadIf({ refresh || absences.none { it.first == yearId } }, { getAbsences(yearId) }) {
        absences.removeAll { [id, _] -> id == yearId }
        if (showAbsences.value) absences.add(yearId to it)
    }

    suspend fun getAbsences(filterYear: String? = null): List<Absence>? {
        if (isDemoAccount.value) {
            delay(500.milliseconds)
            return if (filterYear != null) {
                demoAbsencesByYear[filterYear.toIntOrNull()] ?: emptyList()
            } else {
                demoAbsencesByYear.values.flatten()
            }
        }
        return loadBesteSchuleData("absences_${filterYear ?: "all"}") {
            try {
                api.absencesIndex(filterYear = filterYear, include = listOf("teacher")).data.also { isAbsenceInfoAvailable.value = true }
            } catch (e: Exception) {
                if (e is CancellationException || e.isConnectionFailure()) throw e
                e.printStackTrace()
                isAbsenceInfoAvailable.value = false
                try {
                    api.absencesIndex(filterYear = filterYear).data
                } catch (e: Exception) {
                    if (e !is ClientRequestException || e.response.status != HttpStatusCode.Forbidden) throw e
                    e.printStackTrace()
                    withContext(Dispatchers.Main) {
                        deviceSync.setAutomaticValue("showAbsences", false)
                        showAbsences.value = false
                        kSafeProvider(kSafe) { put("showAbsences", false) }
                        absences.clear()
                    }
                    emptyList()
                }
            }
        }
    }

    suspend fun getCurrentTimetable(): TimeTable? {
        loadCurrentTimetableMutex.loadIf({ currentTimetable.value == null }, {
            loadBesteSchuleData("timetable") {
                api.timeTablesIndex().data.lastOrNull()?.id?.let {
                    api.timeTablesShow(it).data
                }
            }
        }) { currentTimetable.value = it }
        return currentTimetable.value
    }

    private suspend fun getCollectionsPages(
        includes: List<String>,
        filterYear: String? = null,
    ): List<GradeCollection> =
        coroutineScope {
            val firstPage = api.collectionsIndex(include = includes, filterYear = filterYear)
            val lastPage = (firstPage.meta?.lastPage ?: 1).coerceAtLeast(1)
            if (lastPage == 1) {
                firstPage.data
            } else {
                firstPage.data +
                    (2..lastPage)
                        .map { page ->
                            async {
                                api.collectionsIndex(include = includes, filterYear = filterYear, page = page).data
                            }
                        }.awaitAll()
                        .flatten()
            }
        }

    suspend fun switchStudent(id: String) {
        val currentUser = user.value ?: return
        if (studentId.value == id || currentUser.students.orEmpty().none { it.id.toString() == id }) return
        val offline = isUsingOfflineCache.value
        val down = isBesteSchuleDown.value
        GradeNotifications.onLogout()
        onCleared()
        kSafeProvider(kSafe) { put("studentId", id) }
        studentId.value = id
        user.value = currentUser
        if (offline) useOfflineCache(down)
        GradeNotifications.onLogin()
        runIgnoringErrors { writeBesteSchuleCache("user", currentUser) }
        if (studentId.value == id) loadCurrentLevel()
        if (studentId.value == id && !isUsingOfflineCache.value) syncHomeworkNow(false, false)
    }

    suspend fun changeCurrentYear(year: Int? = null): Boolean {
        if (!canWrite) return false
        return try {
            check(api.yearSetCurrent(SetCurrentYearRequest(year)).status.isSuccess()) { "Schuljahr konnte nicht gewechselt werden" }
            reload()
            true
        } catch (e: Exception) {
            if (e is CancellationException && e !is TimeoutCancellationException) throw e
            e.printStackTrace()
            toaster.show(Toast(message = localizedText(Res.string.message_change_year_failed), type = ToastType.Error))
            false
        }
    }

    suspend fun reload() {
        val currentUser = user.value
        onCleared()
        cachedUser.value = currentUser
        init()
        viewModelScope.launch { loadYears() }
    }

    init {
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                besteSchuleAuth.restore()
                kSafeProvider(kSafe) {
                    if (!authToken.value.isNullOrEmpty()) studentId.value = get<String?>("studentId", null)
                }
                studentId.value?.let { homeworkRepository.assignUnlinkedHomework(it) }
                init()
                GradeNotifications.onLogin()
                if (studentId.value != null && !isUsingOfflineCache.value) syncHomeworkNow(false)
            } catch (e: Exception) {
                e.printStackTrace()
                toaster.show(
                    Toast(
                        message = localizedText(Res.string.message_initialization_failed),
                        type = ToastType.Error,
                    ),
                )
            }
        }
        viewModelScope.launch {
            runIgnoringErrors { cachedUser.value = readBesteSchuleCache("user") }
        }
        viewModelScope.launch {
            TimetableNotificationEngine.freshWeeks.collect { [student, weeks] ->
                if (student != studentId.value) return@collect
                val loadedAt = Clock.System.now().toEpochMilliseconds()
                weeks.forEach { [nr, week] ->
                    journalWeeks.removeAll { it.first == nr }
                    journalWeeks.add(nr to week)
                    journalWeekLoadedAt[week.id] = loadedAt
                    if (week.days?.any { it.date == currentJournalDay.value?.date } == true) updateCurrentJournalDay(week)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        foregroundHomeworkSyncJob?.cancel()
        foregroundHomeworkSyncJob = null
        besteSchuleRetryJob?.cancel()
        besteSchuleRetryJob = null
        dataGeneration++
        journalWeekRequests.values.forEach { it.cancel() }
        journalWeekRequests.clear()
        user.value = null
        cachedUser.value = null
        subjects.clear()
        gradeCollections.clear()
        allGradeCollectionsLoaded.value = false
        years.clear()
        journalWeeks.clear()
        journalWeekLoadedAt.clear()
        currentTimetable.value = null
        absences.clear()
        isAbsenceInfoAvailable.value = true
        subjectsAndTeachers.clear()
        teachersAndSubjects.clear()
        currentJournalDay.value = null
        level.value = null
        levelsByYear.clear()
        studentGroupsByYear.clear()
        intervals.clear()
        times.clear()
        noSchoolDates.value = null
        dayStudentCount.value = null
        lessonStudentCount.value = null
        lessonStudentBySlot.clear()
        currentDayStudentCount.value = null
        currentLessonStudentCount.value = null
        currentLessonStudentBySlot.clear()
        demoWeekPlan = emptyList()
        demoIntervalsByYear = emptyMap()
        demoAbsencesByYear = emptyMap()
        demoDayStudentCountsByYear = emptyMap()
        demoLessonStudentCountsByYear = emptyMap()
        demoLessonStudentBySlotByYear = emptyMap()
        demoTotalDayStudentCount = null
        demoTotalLessonStudentCount = null
        demoTotalLessonStudentBySlot = emptyList()
        isBesteSchuleNotReachable.value = false
        hasShownBesteSchuleError = false
        isUsingOfflineCache.value = false
        isBesteSchuleDown.value = false
    }
}

// Requests in this context fail silently
object OptionalRequest : CoroutineContext.Element, CoroutineContext.Key<OptionalRequest> {
    override val key get() = this
}

private fun Throwable.isConnectionFailure(): Boolean {
    var current: Throwable? = this
    while (current != null) {
        if (
            current is HttpRequestTimeoutException ||
            current is ConnectTimeoutException ||
            current is SocketTimeoutException ||
            current is IOException
        ) {
            return true
        }
        current = current.cause
    }
    return false
}
