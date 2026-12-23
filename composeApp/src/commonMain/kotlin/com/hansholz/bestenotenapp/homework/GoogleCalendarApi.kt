package com.hansholz.bestenotenapp.homework

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.message_google_not_connected
import bestenotenapp.composeapp.generated.resources.message_google_sync_token_invalid
import bestenotenapp.composeapp.generated.resources.message_homework_calendar_description
import bestenotenapp.composeapp.generated.resources.message_homework_calendar_name
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import io.ktor.http.isSuccess
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.compose.resources.getString
import kotlin.time.Duration.Companion.seconds

class GoogleCalendarApi(
    private val httpClient: HttpClient,
    private val authProvider: GoogleAuthProvider,
) {
    private val baseUrl = "https://www.googleapis.com/calendar/v3"

    suspend fun createHomeworkCalendar(): GoogleCalendar =
        createCalendar(
            summary = getString(Res.string.message_homework_calendar_name),
            description = getString(Res.string.message_homework_calendar_description),
        )

    suspend fun createCalendar(
        summary: String,
        description: String? = null,
    ): GoogleCalendar =
        withTimeout(5.seconds) {
            authorizedRequest { forceRefresh ->
                httpClient.post("$baseUrl/calendars") {
                    authorize(forceRefresh)
                    contentType(ContentType.Application.Json)
                    setBody(GoogleCalendarCreateRequest(summary, description))
                }
            }.bodyOrThrow()
        }

    suspend fun listCalendars(pageToken: String? = null): GoogleCalendarListResponse =
        withTimeout(5.seconds) {
            authorizedRequest { forceRefresh ->
                httpClient.get("$baseUrl/users/me/calendarList") {
                    authorize(forceRefresh)
                    parameter("maxResults", 250)
                    parameter("showHidden", true)
                    pageToken?.let { parameter("pageToken", it) }
                }
            }.bodyOrThrow()
        }

    suspend fun createEvent(
        calendarId: String,
        event: GoogleCalendarEvent,
    ): GoogleCalendarEvent =
        withTimeout(5.seconds) {
            authorizedRequest { forceRefresh ->
                httpClient.post("$baseUrl/calendars/${calendarId.encodeURLPathPart()}/events") {
                    authorize(forceRefresh)
                    contentType(ContentType.Application.Json)
                    setBody(event)
                }
            }.bodyOrThrow()
        }

    suspend fun patchEvent(
        calendarId: String,
        eventId: String,
        event: GoogleCalendarEvent,
    ): GoogleCalendarEvent =
        withTimeout(5.seconds) {
            authorizedRequest { forceRefresh ->
                httpClient.patch("$baseUrl/calendars/${calendarId.encodeURLPathPart()}/events/${eventId.encodeURLPathPart()}") {
                    authorize(forceRefresh)
                    contentType(ContentType.Application.Json)
                    setBody(event)
                }
            }.bodyOrThrow()
        }

    suspend fun deleteEvent(
        calendarId: String,
        eventId: String,
    ) {
        withTimeout(5.seconds) {
            val response =
                authorizedRequest { forceRefresh ->
                    httpClient.delete("$baseUrl/calendars/${calendarId.encodeURLPathPart()}/events/${eventId.encodeURLPathPart()}") {
                        authorize(forceRefresh)
                    }
                }
            if (!response.status.isSuccess() && response.status !in listOf(HttpStatusCode.NotFound, HttpStatusCode.Gone)) {
                response.throwGoogleError()
            }
        }
    }

    suspend fun listEvents(
        calendarId: String,
        syncToken: String?,
        pageToken: String? = null,
        privateExtendedProperties: List<String> = emptyList(),
    ): GoogleCalendarEventsResponse =
        withTimeout(5.seconds) {
            val response =
                authorizedRequest { forceRefresh ->
                    httpClient.get("$baseUrl/calendars/${calendarId.encodeURLPathPart()}/events") {
                        authorize(forceRefresh)
                        parameter("singleEvents", true)
                        parameter("showDeleted", true)
                        parameter("maxResults", 2500)
                        syncToken?.let { parameter("syncToken", it) }
                        pageToken?.let { parameter("pageToken", it) }
                        privateExtendedProperties.forEach { parameter("privateExtendedProperty", it) }
                    }
                }
            if (response.status == HttpStatusCode.Gone) {
                throw InvalidGoogleCalendarSyncTokenException(getString(Res.string.message_google_sync_token_invalid))
            }
            response.bodyOrThrow()
        }

    // A rejected token is refreshed once regardless of its stored expiry, e.g. after the device clock was changed
    private suspend fun authorizedRequest(request: suspend (forceRefresh: Boolean) -> HttpResponse): HttpResponse {
        val response = request(false)
        return if (response.status == HttpStatusCode.Unauthorized) request(true) else response
    }

    private suspend fun io.ktor.client.request.HttpRequestBuilder.authorize(forceRefresh: Boolean) {
        timeout {
            requestTimeoutMillis = 5000
            connectTimeoutMillis = 3000
            socketTimeoutMillis = 5000
        }
        val token = withTimeout(5.seconds) { authProvider.getAccessToken(forceRefresh) } ?: throw MissingGoogleAuthException(getString(Res.string.message_google_not_connected))
        bearerAuth(token)
        header(HttpHeaders.Accept, ContentType.Application.Json)
    }

    private suspend inline fun <reified T> HttpResponse.bodyOrThrow(): T {
        if (!status.isSuccess()) throwGoogleError()
        return body()
    }

    private suspend fun HttpResponse.throwGoogleError(): Nothing {
        val responseBody = bodyAsText()
        val detail =
            runCatching {
                Json
                    .parseToJsonElement(responseBody)
                    .jsonObject["error"]
                    ?.jsonObject
                    ?.get("message")
                    ?.jsonPrimitive
                    ?.content
            }.getOrNull()
        throw GoogleCalendarApiException(status.value, detail ?: responseBody.take(500))
    }
}

class InvalidGoogleCalendarSyncTokenException(
    message: String,
) : IllegalStateException(message)

class GoogleCalendarApiException(
    val status: Int,
    detail: String,
) : IllegalStateException("Google Calendar ($status): $detail")

class GoogleCalendarHomeworkSyncDataSource(
    private val api: GoogleCalendarApi,
    private val studentIdProvider: () -> String?,
) {
    suspend fun getOrCreateCalendar(preferredCalendarId: String?): GoogleCalendar {
        val calendars = mutableListOf<GoogleCalendarListEntry>()
        var pageToken: String? = null
        do {
            val response = api.listCalendars(pageToken)
            calendars += response.items
            pageToken = response.nextPageToken
        } while (pageToken != null)

        val candidates =
            calendars.filter {
                !it.deleted &&
                    it.accessRole in listOf("owner", "writer") &&
                    (
                        // message_homework_calendar_* in all languages
                        it.summary in listOf("BNA Hausaufgaben", "BNA Homework") ||
                            it.description in
                            listOf(
                                "Von der Beste-Noten-App für die Hausaufgabensynchronisierung erstellt",
                                "Created by Beste-Noten-App to sync your homework",
                            )
                    )
            }
        val candidatesWithEventCount = mutableListOf<Pair<GoogleCalendarListEntry, Int>>()
        candidates.forEach { calendar ->
            try {
                var eventPageToken: String? = null
                var eventCount = 0
                do {
                    val response =
                        api.listEvents(
                            calendarId = calendar.id,
                            syncToken = null,
                            pageToken = eventPageToken,
                            privateExtendedProperties = listOf("app=beste-noten-app"),
                        )
                    eventCount += response.items.size
                    eventPageToken = response.nextPageToken
                } while (eventPageToken != null)
                candidatesWithEventCount += calendar to eventCount
            } catch (e: GoogleCalendarApiException) {
                if (e.status != HttpStatusCode.Forbidden.value) throw e
            }
        }

        val highestEventCount = candidatesWithEventCount.maxOfOrNull { it.second }
        val calendar =
            candidatesWithEventCount
                .firstOrNull { it.second == highestEventCount && it.first.id == preferredCalendarId }
                ?.first
                ?: candidatesWithEventCount
                    .firstOrNull { it.second == highestEventCount }
                    ?.first
                ?: return api.createHomeworkCalendar()
        return GoogleCalendar(calendar.id, calendar.summary, calendar.description)
    }

    suspend fun pushEntry(
        calendarId: String,
        entry: HomeworkEntry,
        mapping: CalendarSyncMapping?,
    ): CalendarSyncMapping {
        val event = entry.toGoogleCalendarEvent(studentIdProvider())
        val eventId =
            mapping?.googleEventId
                ?: loadManagedEvents(calendarId, entry.localId)
                    .filter { it.status != "cancelled" }
                    .maxByOrNull { it.syncTimestamp() }
                    ?.id
        val saved =
            if (eventId == null) {
                val properties = event.extendedProperties?.privateProperties.orEmpty()
                api.createEvent(calendarId, event.copy(extendedProperties = GoogleCalendarExtendedProperties(properties.filterValues { it != null })))
            } else {
                api.patchEvent(calendarId, eventId, event)
            }
        return CalendarSyncMapping(
            localId = entry.localId,
            googleCalendarId = calendarId,
            googleEventId = saved.id,
            googleEtag = saved.etag,
            googleUpdatedAt = remoteUpdatedAt(saved),
            syncState = SyncState.SYNCED,
            lastSyncedHash = entry.stableSyncHash(),
        )
    }

    suspend fun deleteEntry(
        calendarId: String,
        mapping: CalendarSyncMapping?,
    ) {
        mapping?.googleEventId?.let { api.deleteEvent(calendarId, it) }
    }

    suspend fun loadEvents(
        calendarId: String,
        syncToken: String?,
    ): RemoteCalendarEvents {
        val events = mutableListOf<GoogleCalendarEvent>()
        var pageToken: String? = null
        var nextSyncToken: String? = null
        do {
            val response = api.listEvents(calendarId, syncToken, pageToken)
            events += response.items
            pageToken = response.nextPageToken
            nextSyncToken = response.nextSyncToken ?: nextSyncToken
        } while (pageToken != null)
        val newestEvents =
            events
                .filter { it.localId() != null }
                .groupBy { it.localId() }
                .values
                .mapNotNull { matchingEvents ->
                    matchingEvents
                        .filter { it.status != "cancelled" }
                        .ifEmpty { matchingEvents }
                        .maxByOrNull { it.syncTimestamp() }
                }
        return RemoteCalendarEvents(newestEvents, nextSyncToken)
    }

    suspend fun removeDuplicateEvents(calendarId: String): Boolean {
        var removedDuplicates = false
        loadManagedEvents(calendarId)
            .filter { it.status != "cancelled" && it.localId() != null }
            .groupBy { it.localId() }
            .values
            .filter { it.size > 1 }
            .forEach { duplicateEvents ->
                val retainedId = duplicateEvents.maxByOrNull { it.syncTimestamp() }?.id
                duplicateEvents.forEach { event ->
                    if (event.id != null && event.id != retainedId) {
                        api.deleteEvent(calendarId, event.id)
                        removedDuplicates = true
                    }
                }
            }
        return removedDuplicates
    }

    private suspend fun loadManagedEvents(
        calendarId: String,
        localId: String? = null,
    ): List<GoogleCalendarEvent> {
        val events = mutableListOf<GoogleCalendarEvent>()
        val properties = listOfNotNull("app=beste-noten-app", localId?.let { "localId=$it" })
        var pageToken: String? = null
        do {
            val response =
                api.listEvents(
                    calendarId = calendarId,
                    syncToken = null,
                    pageToken = pageToken,
                    privateExtendedProperties = properties,
                )
            events += response.items
            pageToken = response.nextPageToken
        } while (pageToken != null)
        return events
    }

    private fun GoogleCalendarEvent.localId() = extendedProperties?.privateProperties?.get("localId")

    private fun GoogleCalendarEvent.syncTimestamp() = extendedProperties?.privateProperties?.get("appUpdatedAt") ?: updated.orEmpty()
}
