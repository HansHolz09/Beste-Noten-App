package com.hansholz.bestenotenapp.google

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.message_google_sync_token_invalid
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlinx.coroutines.withTimeout
import org.jetbrains.compose.resources.getString

class GoogleCalendarApi(
    private val httpClient: HttpClient,
    authProvider: GoogleAuthProvider,
) : GoogleApi(authProvider, "Google Calendar") {
    private val baseUrl = "https://www.googleapis.com/calendar/v3"

    suspend fun createCalendar(
        summary: String,
        description: String? = null,
    ): GoogleCalendar =
        withTimeout(requestTimeout) {
            authorizedRequest { forceRefresh ->
                httpClient.post("$baseUrl/calendars") {
                    authorize(forceRefresh)
                    contentType(ContentType.Application.Json)
                    setBody(GoogleCalendarCreateRequest(summary, description))
                }
            }.orThrow().body()
        }

    suspend fun listCalendars(pageToken: String? = null): GoogleCalendarListResponse =
        withTimeout(requestTimeout) {
            authorizedRequest { forceRefresh ->
                httpClient.get("$baseUrl/users/me/calendarList") {
                    authorize(forceRefresh)
                    parameter("maxResults", 250)
                    parameter("showHidden", true)
                    pageToken?.let { parameter("pageToken", it) }
                }
            }.orThrow().body()
        }

    suspend fun createEvent(
        calendarId: String,
        event: GoogleCalendarEvent,
    ): GoogleCalendarEvent =
        withTimeout(requestTimeout) {
            authorizedRequest { forceRefresh ->
                httpClient.post("$baseUrl/calendars/${calendarId.encodeURLPathPart()}/events") {
                    authorize(forceRefresh)
                    contentType(ContentType.Application.Json)
                    setBody(event)
                }
            }.orThrow().body()
        }

    suspend fun patchEvent(
        calendarId: String,
        eventId: String,
        event: GoogleCalendarEvent,
    ): GoogleCalendarEvent =
        withTimeout(requestTimeout) {
            authorizedRequest { forceRefresh ->
                httpClient.patch("$baseUrl/calendars/${calendarId.encodeURLPathPart()}/events/${eventId.encodeURLPathPart()}") {
                    authorize(forceRefresh)
                    contentType(ContentType.Application.Json)
                    setBody(event)
                }
            }.orThrow().body()
        }

    suspend fun deleteEvent(
        calendarId: String,
        eventId: String,
    ) {
        withTimeout(requestTimeout) {
            val response =
                authorizedRequest { forceRefresh ->
                    httpClient.delete("$baseUrl/calendars/${calendarId.encodeURLPathPart()}/events/${eventId.encodeURLPathPart()}") {
                        authorize(forceRefresh)
                    }
                }
            if (response.status !in listOf(HttpStatusCode.NotFound, HttpStatusCode.Gone)) response.orThrow()
        }
    }

    suspend fun listEvents(
        calendarId: String,
        syncToken: String?,
        pageToken: String? = null,
        privateExtendedProperties: List<String> = emptyList(),
    ): GoogleCalendarEventsResponse =
        withTimeout(requestTimeout) {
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
            response.orThrow().body()
        }
}

class InvalidGoogleCalendarSyncTokenException(
    message: String,
) : IllegalStateException(message)
