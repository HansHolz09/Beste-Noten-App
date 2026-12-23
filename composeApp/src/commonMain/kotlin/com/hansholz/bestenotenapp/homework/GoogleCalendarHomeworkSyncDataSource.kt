package com.hansholz.bestenotenapp.homework

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.message_homework_calendar_description
import bestenotenapp.composeapp.generated.resources.message_homework_calendar_name
import com.hansholz.bestenotenapp.google.GoogleApiException
import com.hansholz.bestenotenapp.google.GoogleCalendar
import com.hansholz.bestenotenapp.google.GoogleCalendarApi
import com.hansholz.bestenotenapp.google.GoogleCalendarEvent
import com.hansholz.bestenotenapp.google.GoogleCalendarExtendedProperties
import com.hansholz.bestenotenapp.google.GoogleCalendarListEntry
import com.hansholz.bestenotenapp.google.RemoteCalendarEvents
import io.ktor.http.HttpStatusCode
import org.jetbrains.compose.resources.getString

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
            } catch (e: GoogleApiException) {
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
                ?: return api.createCalendar(
                    summary = getString(Res.string.message_homework_calendar_name),
                    description = getString(Res.string.message_homework_calendar_description),
                )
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
