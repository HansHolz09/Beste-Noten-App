package com.hansholz.bestenotenapp.api

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.hansholz.bestenotenapp.api.models.Absence
import com.hansholz.bestenotenapp.api.models.DataWrapper
import com.hansholz.bestenotenapp.api.models.GradeCollection
import com.hansholz.bestenotenapp.api.models.Group
import com.hansholz.bestenotenapp.api.models.JournalDayStudentCount
import com.hansholz.bestenotenapp.api.models.JournalLessonStudentBySlot
import com.hansholz.bestenotenapp.api.models.JournalLessonStudentCount
import com.hansholz.bestenotenapp.api.models.JournalWeek
import com.hansholz.bestenotenapp.api.models.ListDataWrapper
import com.hansholz.bestenotenapp.api.models.SetCurrentYearRequest
import com.hansholz.bestenotenapp.api.models.SiteStatusResponse
import com.hansholz.bestenotenapp.api.models.Student
import com.hansholz.bestenotenapp.api.models.Subject
import com.hansholz.bestenotenapp.api.models.TimeTable
import com.hansholz.bestenotenapp.api.models.TimeTableTime
import com.hansholz.bestenotenapp.api.models.User
import com.hansholz.bestenotenapp.api.models.Year
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

class BesteSchuleApi(
    httpClient: HttpClient,
    authToken: MutableState<String?>,
    studentId: MutableState<String?> = mutableStateOf(null),
    accessTokenProvider: suspend () -> String? = { authToken.value },
) {
    private val baseUrl = "https://beste.schule/api"

    private val client =
        httpClient.config {
            install(BesteSchulePlugin) {
                this.accessTokenProvider = accessTokenProvider
                studentIdProvider = { studentId.value }
            }
            defaultRequest {
                header(HttpHeaders.Accept, ContentType.Application.Json)
                header(HttpHeaders.ContentType, ContentType.Application.Json)
            }
        }

    /** Access: Any role */
    suspend fun absencesIndex(
        filterYear: String? = null,
        include: List<String>? = null,
    ): ListDataWrapper<Absence> =
        client
            .get("$baseUrl/absences") {
                parameter("filter[year]", filterYear)
                parameter("include", include?.joinToString(","))
            }.body()

    /** Access: Any role */
    suspend fun collectionsIndex(
        include: List<String>? = null,
        filterYear: String? = null,
        page: Int? = null,
    ): ListDataWrapper<GradeCollection> =
        client
            .get("$baseUrl/collections") {
                parameter("include", include?.joinToString(","))
                parameter("filter[year]", filterYear)
                parameter("page", page)
            }.body()

    /** Access: Any role */
    suspend fun groupsIndex(
        include: List<String>? = null,
        filterMeta: Boolean? = null,
        filterStudent: String? = null,
        filterYear: String? = null,
    ): ListDataWrapper<Group> =
        client
            .get("$baseUrl/groups") {
                parameter("include", include?.joinToString(","))
                filterMeta?.let { parameter("filter[meta]", it) }
                parameter("filter[student]", filterStudent)
                parameter("filter[year]", filterYear)
            }.body()

    /** Access: Any role */
    suspend fun groupsShow(
        group: Int,
        include: List<String>? = null,
        filterYear: Int? = null,
    ): DataWrapper<Group> =
        client
            .get("$baseUrl/groups/$group") {
                parameter("include", include?.joinToString(","))
                filterYear?.let { parameter("filter[year]", it) }
            }.body()

    /** Access: Any role */
    suspend fun journalWeekShow(
        nr: String,
        filterYear: String? = null,
        interpolate: Boolean? = null,
        include: String? = null,
    ): DataWrapper<JournalWeek> =
        client
            .get("$baseUrl/journal/weeks/$nr") {
                filterYear?.let { parameter("filter[year]", filterYear) }
                interpolate?.let { parameter("interpolate", interpolate) }
                parameter("include", include)
            }.body()

    /** Access: Any role */
    suspend fun siteStatusIndex(): DataWrapper<SiteStatusResponse> = client.get("$baseUrl/status").body()

    /** Access: Any role */
    suspend fun studentsShow(
        id: String,
        include: List<String>? = null,
    ): DataWrapper<Student> =
        client
            .get("$baseUrl/students/$id") {
                parameter("include", include?.joinToString(","))
            }.body()

    /** Access: Any role */
    suspend fun subjectsIndex(): ListDataWrapper<Subject> = client.get("$baseUrl/subjects").body()

    /** Access: Any role */
    suspend fun timeTablesIndex(filterYear: String? = null): ListDataWrapper<TimeTable> =
        client
            .get("$baseUrl/time-tables") {
                parameter("filter[year]", filterYear)
            }.body()

    /** Access: Any role */
    suspend fun timeTablesShow(id: String): DataWrapper<TimeTable> = client.get("$baseUrl/time-tables/$id").body()

    /** Access: Any role */
    suspend fun timeTableTimesIndex(): ListDataWrapper<TimeTableTime> = client.get("$baseUrl/time-table-times").body()

    /** Access: Any role */
    suspend fun usersShow(id: Int? = null): DataWrapper<User> = client.get("$baseUrl/users/$id").body()

    /** Access: Any role */
    suspend fun user(): DataWrapper<User> = client.get("$baseUrl/user").body()

    /** Access: Any role */
    suspend fun yearIndex(): ListDataWrapper<Year> = client.get("$baseUrl/years").body()

    /** Access: Any role */
    suspend fun yearSetCurrent(requestBody: SetCurrentYearRequest? = null) =
        client
            .post("$baseUrl/years/current") {
                contentType(ContentType.Application.Json)
                setBody(requestBody)
            }

    /** Access: Any role */
    suspend fun gradeMarkRead(grade: String) = client.post("$baseUrl/grades/$grade/read")

    /** Access: Any role */
    suspend fun journalDayStudentStatisticsCount(filterRange: String? = null): ListDataWrapper<JournalDayStudentCount> =
        client
            .get("$baseUrl/journal/day-student/count") {
                parameter("filter[range]", filterRange)
            }.body()

    /** Access: Any role */
    suspend fun journalLessonStudentStatisticsCount(filterYear: String? = null): ListDataWrapper<JournalLessonStudentCount> =
        client
            .get("$baseUrl/journal/lesson-student/count") {
                parameter("filter[year]", filterYear)
            }.body()

    /** Access: Any role */
    suspend fun journalLessonStudentStatisticsBySlot(filterYear: String? = null): ListDataWrapper<JournalLessonStudentBySlot> =
        client
            .get("$baseUrl/journal/lesson-student/by-slot") {
                parameter("filter[year]", filterYear)
            }.body()
}
