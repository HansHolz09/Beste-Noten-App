package com.hansholz.bestenotenapp.notifications

import androidx.compose.runtime.mutableStateOf
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.notifications_grade_given
import bestenotenapp.composeapp.generated.resources.notifications_grade_points_given
import bestenotenapp.composeapp.generated.resources.notifications_grade_points_received
import bestenotenapp.composeapp.generated.resources.notifications_grade_received
import bestenotenapp.composeapp.generated.resources.notifications_grade_title
import bestenotenapp.composeapp.generated.resources.notifications_grade_title_subject
import bestenotenapp.composeapp.generated.resources.notifications_grade_unknown_assessment
import bestenotenapp.composeapp.generated.resources.notifications_grade_value_given
import bestenotenapp.composeapp.generated.resources.notifications_grade_value_received
import com.hansholz.bestenotenapp.api.BesteSchuleApi
import com.hansholz.bestenotenapp.api.BesteSchuleAuth
import com.hansholz.bestenotenapp.api.createHttpClient
import com.hansholz.bestenotenapp.api.models.Grade
import com.hansholz.bestenotenapp.api.models.GradeCollection
import com.hansholz.bestenotenapp.api.models.Level
import com.hansholz.bestenotenapp.api.oidcClient
import com.hansholz.bestenotenapp.main.Platform
import com.hansholz.bestenotenapp.main.getPlatform
import com.hansholz.bestenotenapp.security.kSafe
import com.hansholz.bestenotenapp.security.kSafeProvider
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.secondaryStage
import eu.anifantakis.lib.ksafe.KSafeWriteMode
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.todayIn
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.publicvalue.multiplatform.oidc.DefaultOpenIdConnectClient
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

internal enum class GradeNotificationOutcome {
    Success,
    Retry,
}

internal object GradeNotificationEngine {
    private const val KEY_KNOWN_GRADE_IDS = "gradeNotificationsKnownGradeIds"
    private const val KEY_SEEN_GRADE_IDS = "gradeNotificationsSeenGradeIds"
    private const val KEY_LAST_CHECK = "gradeNotificationsLastCheck"

    private val json = Json { ignoreUnknownKeys = true }
    internal val kSafe = kSafe().also { it.deleteDirect("gradeNotificationDiagnostics") }
    private val checkMutex = Mutex()
    private val seenMutex = Mutex()
    internal val cacheJson =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun isEnabled(): Boolean =
        kSafeProvider(kSafe) { get("gradeNotificationsEnabled", false) } &&
            listOf(
                Platform.ANDROID,
                Platform.IOS,
            ).contains(getPlatform())

    fun getIntervalMinutes(): Long = kSafeProvider(kSafe) { get("gradeNotificationsIntervalMinutes", 60L) }

    fun getNextCheckDelayMillis(): Long =
        kSafeProvider(kSafe) {
            val interval = getIntervalMinutes().coerceAtLeast(15L) * 60_000
            val lastCheck = get(KEY_LAST_CHECK, 0L)
            val remaining = lastCheck + interval - Clock.System.now().toEpochMilliseconds()
            return if (lastCheck > 0L && remaining in 1..interval) remaining else interval
        }

    fun isWifiOnlyEnabled(): Boolean = kSafeProvider(kSafe) { get("gradeNotificationsWifiOnly", false) }

    fun shouldSchedule(): Boolean = (isEnabled() || TimetableNotificationEngine.isEnabled()) && hasCredentials()

    fun disable() =
        kSafeProvider(kSafe) {
            put("gradeNotificationsEnabled", false)
            put("timetableNotificationsEnabled", false)
        }

    fun clearKnownGrades() {
        kSafe.deleteDirect(KEY_KNOWN_GRADE_IDS)
        kSafe.deleteDirect(KEY_SEEN_GRADE_IDS)
        kSafe.deleteDirect(KEY_LAST_CHECK)
        TimetableNotificationEngine.clear()
    }

    fun hasBaseline(): Boolean = loadKnownGradeIds() != null

    suspend fun markGradesAsSeen(
        ids: Set<Int>,
        studentId: String,
    ) {
        seenMutex.withLock {
            kSafeProvider(kSafe) {
                if (!GradeNotifications.isSupported || get<String?>("studentId", null) != studentId) return@withLock
                val seenIds = loadGradeIds(KEY_SEEN_GRADE_IDS).orEmpty()
                if (!seenIds.containsAll(ids)) storeGradeIds(KEY_SEEN_GRADE_IDS, seenIds + ids)
            }
        }
    }

    suspend fun runCheck(
        grades: Boolean = true,
        timetable: Boolean = false,
    ): GradeNotificationOutcome = checkMutex.withLock { checkGrades(grades && isEnabled(), timetable && TimetableNotificationEngine.isEnabled()) }

    private suspend fun checkGrades(
        checkGrades: Boolean,
        checkTimetable: Boolean,
    ): GradeNotificationOutcome =
        kSafeProvider(kSafe) {
            if (!shouldSchedule()) return GradeNotificationOutcome.Success

            val now = Clock.System.now().toEpochMilliseconds()
            val lastCheck = get(KEY_LAST_CHECK, 0L)
            val interval = getIntervalMinutes().coerceAtLeast(15L) * 60_000
            val tolerance = (interval / 10).coerceAtMost(5 * 60_000L)
            if (now >= lastCheck && now - lastCheck < interval - tolerance && !(checkTimetable && TimetableNotificationEngine.needsBaseline()) &&
                !(checkGrades && !hasBaseline())
            ) {
                return GradeNotificationOutcome.Success
            }

            val studentId = get<String?>("studentId", null) ?: return GradeNotificationOutcome.Success
            val token = get<String?>("authToken", null) ?: return GradeNotificationOutcome.Success
            if (!checkGrades && !checkTimetable) return GradeNotificationOutcome.Success

            val httpClient = createHttpClient()
            return try {
                val authState = mutableStateOf<String?>(token)
                val studentState = mutableStateOf<String?>(studentId)
                val authClient = DefaultOpenIdConnectClient(httpClient, oidcClient.config)
                val auth = BesteSchuleAuth(authClient, kSafe, authState).also { it.restore() }
                val api = BesteSchuleApi(httpClient, authState, studentState, auth::getValidAccessToken)
                val collections = if (checkGrades) fetchLatestCollections(api) else emptyList()
                val currentIds = collections.flatMap { it.grades.orEmpty() }.map { it.id }.toSet()

                val knownIds = loadKnownGradeIds()
                val newIds = knownIds?.let { currentIds - it - loadGradeIds(KEY_SEEN_GRADE_IDS).orEmpty() }.orEmpty()

                if (newIds.isNotEmpty()) {
                    val showGreetings = get<Boolean?>("showGreetings", null) ?: (api.user().data.role == "student")
                    val showGrades = get("gradeNotificationsShowGrades", false)
                    val newGrades =
                        collections
                            .flatMap { collection ->
                                collection.grades
                                    .orEmpty()
                                    .filter { it.id in newIds }
                                    .map { it to collection }
                            }.sortedBy { it.second.givenAt }
                    val levelsByYear =
                        try {
                            withTimeoutOrNull(5.seconds) { loadLevelsFor(api, newGrades) } ?: emptyMap()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            e.printStackTrace()
                            emptyMap()
                        }
                    val processedIds = knownIds.orEmpty().toMutableSet()
                    for (entry in newGrades) {
                        val submitted =
                            seenMutex.withLock {
                                if (get<String?>("studentId", null) != studentId || get<String?>("authToken", null) != authState.value || !shouldSchedule()) {
                                    return GradeNotificationOutcome.Retry
                                }
                                if (entry.first.id in loadGradeIds(KEY_SEEN_GRADE_IDS).orEmpty()) {
                                    true
                                } else {
                                    notifyNewGrades(listOf(entry), levelsByYear, showGreetings, showGrades)
                                }
                            }
                        if (!submitted) return GradeNotificationOutcome.Retry
                        processedIds += entry.first.id
                        storeKnownGradeIds(processedIds)
                    }
                }

                if (get<String?>("studentId", null) != studentId || get<String?>("authToken", null) != authState.value || !shouldSchedule()) {
                    return GradeNotificationOutcome.Retry
                }
                if (checkGrades) storeKnownGradeIds(knownIds.orEmpty() + currentIds)
                if (checkTimetable && !TimetableNotificationEngine.check(api, studentId)) return GradeNotificationOutcome.Retry
                kSafe.put(KEY_LAST_CHECK, Clock.System.now().toEpochMilliseconds(), KSafeWriteMode.Plain)
                GradeNotificationOutcome.Success
            } catch (e: CancellationException) {
                throw e
            } catch (e: ClientRequestException) {
                if (e.response.status.value == 401 && getPlatform() != Platform.IOS) {
                    GradeNotificationOutcome.Success
                } else {
                    GradeNotificationOutcome.Retry
                }
            } catch (e: Exception) {
                e.printStackTrace()
                GradeNotificationOutcome.Retry
            } finally {
                httpClient.close()
            }
        }

    private fun hasCredentials(): Boolean =
        kSafeProvider(kSafe) {
            val studentId = get<String?>("studentId", null)
            val token = get<String?>("authToken", null)
            return !studentId.isNullOrBlank() && !token.isNullOrBlank()
        }

    private suspend fun fetchLatestCollections(api: BesteSchuleApi): List<GradeCollection> {
        val today = Clock.System.todayIn(TimeZoneContext.System.currentTimeZone())
        val includes = listOf("grades", "interval")
        return api.collectionsIndex(include = includes, page = 1).data.filter { it.isCurrent(today) }
    }

    private fun GradeCollection.isCurrent(today: LocalDate): Boolean =
        try {
            interval?.let { today in LocalDate.parse(it.from)..LocalDate.parse(it.to) } ?: true
        } catch (_: IllegalArgumentException) {
            true
        }

    private suspend fun loadLevelsFor(
        api: BesteSchuleApi,
        entries: List<Pair<Grade, GradeCollection>>,
    ): Map<Int, Level> {
        val yearIds = entries.mapNotNull { it.second.interval?.yearId }.distinct()
        if (yearIds.isEmpty()) return emptyMap()

        val groups = api.groupsIndex(include = listOf("level"), filterMeta = true, filterYear = yearIds.joinToString(",")).data
        val levels = mutableMapOf<Int, Level>()
        for (yearId in yearIds) {
            val group = groups.firstOrNull { it.yearId == yearId } ?: continue
            (group.level ?: api.groupsShow(group.id, listOf("level"), yearId).data.level)?.let { levels[yearId] = it }
        }
        return levels
    }

    private suspend fun notifyNewGrades(
        entries: List<Pair<Grade, GradeCollection>>,
        levelsByYear: Map<Int, Level>,
        showGreetings: Boolean,
        showGrades: Boolean,
    ): Boolean {
        if (entries.isEmpty()) return true

        val notifications =
            entries.map { [grade, collection] ->
                val title =
                    collection.subject?.name?.let { getString(Res.string.notifications_grade_title_subject, it) }
                        ?: getString(Res.string.notifications_grade_title)
                val isSecondaryTwo = collection.interval?.yearId?.let { levelsByYear[it]?.secondaryStage() } == SecondaryStage.TWO
                val name = collection.name ?: getString(Res.string.notifications_grade_unknown_assessment)
                val body =
                    if (showGrades && isSecondaryTwo) {
                        getPluralString(
                            if (showGreetings) Res.plurals.notifications_grade_points_received else Res.plurals.notifications_grade_points_given,
                            if (grade.value == "1") 1 else 0,
                            name,
                            grade.value,
                        )
                    } else if (showGrades) {
                        getString(
                            if (showGreetings) Res.string.notifications_grade_value_received else Res.string.notifications_grade_value_given,
                            name,
                            grade.value,
                        )
                    } else {
                        getString(if (showGreetings) Res.string.notifications_grade_received else Res.string.notifications_grade_given, name)
                    }
                GradeNotificationPayload(
                    id = grade.id.toString(),
                    title = title,
                    body = body,
                )
            }

        return GradeNotificationNotifier.notifyNewGrades(notifications)
    }

    private fun loadKnownGradeIds(): Set<Int>? = loadGradeIds(KEY_KNOWN_GRADE_IDS)

    private fun loadGradeIds(key: String): Set<Int>? =
        kSafeProvider(kSafe) {
            val raw = get<String?>(key, null) ?: return null
            return runCatching { json.decodeFromString<KnownGrades>(raw).ids.toSet() }.getOrNull()
        }

    private suspend fun storeKnownGradeIds(ids: Set<Int>) = storeGradeIds(KEY_KNOWN_GRADE_IDS, ids)

    private suspend fun storeGradeIds(
        key: String,
        ids: Set<Int>,
    ) = kSafeProvider(kSafe) {
        val payload = json.encodeToString(KnownGrades(ids.toList()))
        kSafe.put(key, payload, KSafeWriteMode.Plain)
    }

    @Serializable
    private data class KnownGrades(
        val ids: List<Int>,
    )
}
