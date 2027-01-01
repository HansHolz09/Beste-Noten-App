package com.hansholz.bestenotenapp.homework

import com.hansholz.bestenotenapp.google.GoogleCalendarEvent
import com.hansholz.bestenotenapp.google.GoogleCalendarEventDateTime
import com.hansholz.bestenotenapp.google.GoogleCalendarExtendedProperties
import com.hansholz.bestenotenapp.google.GoogleCalendarReminderOverride
import com.hansholz.bestenotenapp.google.GoogleCalendarReminders
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

fun HomeworkEntry.toGoogleCalendarEvent(): GoogleCalendarEvent {
    val timeZone = TimeZoneContext.System.currentTimeZone()
    val start =
        if (dueDateTime == null) {
            GoogleCalendarEventDateTime(date = dueDate.toString())
        } else {
            GoogleCalendarEventDateTime(dateTime = LocalDateTime.Formats.ISO.format(dueDateTime), timeZone = timeZone.id)
        }
    val end =
        if (dueDateTime == null) {
            GoogleCalendarEventDateTime(date = dueDate.plus(DatePeriod(days = 1)).toString())
        } else {
            GoogleCalendarEventDateTime(dateTime = LocalDateTime.Formats.ISO.format(dueDateTime.plusOneHour(timeZone)), timeZone = timeZone.id)
        }
    return GoogleCalendarEvent(
        summary = eventSummary(),
        description = description.orEmpty(),
        start = start,
        end = end,
        transparency = "transparent",
        visibility = "private",
        reminders = toGoogleReminders(timeZone),
        extendedProperties = GoogleCalendarExtendedProperties(privateProperties = toPrivateProperties()),
    )
}

fun GoogleCalendarEvent.toHomeworkEntryOrNull(): HomeworkEntry? {
    val metadata = extendedProperties?.privateProperties ?: return null
    if (metadata["app"] != "beste-noten-app") return null

    val localId = metadata["localId"] ?: return null
    val remoteUpdatedAt = metadata["appUpdatedAt"]?.parseInstantOrNull() ?: updated?.parseInstantOrNull() ?: return null
    val dueDateTime = start?.dateTime?.parseGoogleDateTimeOrNull()
    val dueDate = start?.date?.let(LocalDate::parse) ?: dueDateTime?.date ?: metadata["dueDate"]?.let(LocalDate::parse) ?: return null
    val status =
        if (status == "cancelled") {
            HomeworkStatus.DELETED
        } else {
            metadata["status"]?.enumValueOrDefault(HomeworkStatus.OPEN) ?: HomeworkStatus.OPEN
        }
    val deletedAt = if (status == HomeworkStatus.DELETED) metadata["deletedAt"]?.parseInstantOrNull() ?: remoteUpdatedAt else null
    val reminderMetadata = metadata.takeUnless { reminders?.overrides.isNullOrEmpty() }.orEmpty()
    return HomeworkEntry(
        localId = localId,
        studentId = metadata["studentId"],
        title = metadata["title"] ?: summary.orEmpty(),
        description = description?.ifEmpty { null } ?: metadata["description"],
        type = metadata["type"]?.let(::HomeworkType) ?: HomeworkType.HOMEWORK,
        status = status,
        placement = metadata["placement"]?.enumValueOrDefault(HomeworkPlacement.DAY) ?: HomeworkPlacement.DAY,
        dueDate = dueDate,
        dueDateTime = dueDateTime,
        subjectId = metadata["subjectId"],
        subjectName = metadata["subjectName"],
        teacherId = metadata["teacherId"],
        roomId = metadata["roomId"],
        timetableId = metadata["timetableId"],
        timetableTimeId = metadata["timetableTimeId"],
        timetableTimeLessonId = metadata["timetableTimeLessonId"],
        lessonNumber = metadata["lessonNumber"]?.toIntOrNull(),
        weekday = metadata["weekday"]?.toIntOrNull(),
        sourceDate = metadata["sourceDate"]?.let(LocalDate::parse),
        source = metadata["source"]?.enumValueOrDefault(HomeworkSource.USER) ?: HomeworkSource.USER,
        createdAt = metadata["createdAt"]?.parseInstantOrNull() ?: remoteUpdatedAt,
        updatedAt = remoteUpdatedAt,
        deletedAt = deletedAt,
        reminderAt = reminderMetadata["reminderAt"]?.let(LocalDateTime::parse),
        color = metadata["color"]?.toIntOrNull(),
        additionalReminders =
            reminderMetadata["reminders"]
                ?.split(",")
                ?.drop(1)
                ?.map(LocalDateTime::parse)
                .orEmpty(),
    )
}

fun remoteUpdatedAt(event: GoogleCalendarEvent): Instant? {
    val metadata = event.extendedProperties?.privateProperties.orEmpty()
    return metadata["appUpdatedAt"]?.parseInstantOrNull() ?: event.updated?.parseInstantOrNull()
}

fun newestWins(
    local: HomeworkEntry,
    remote: GoogleCalendarEvent,
): ConflictWinner {
    val remoteUpdatedAt = remoteUpdatedAt(remote) ?: return ConflictWinner.LOCAL
    return if (remoteUpdatedAt >= local.updatedAt) ConflictWinner.REMOTE else ConflictWinner.LOCAL
}

enum class ConflictWinner {
    LOCAL,
    REMOTE,
}

private fun HomeworkEntry.eventSummary(): String =
    if (subjectName.isNullOrBlank()) {
        title
    } else {
        "$subjectName: $title"
    }

private fun HomeworkEntry.toPrivateProperties(): Map<String, String?> =
    buildMap {
        put("app", "beste-noten-app")
        put("schemaVersion", HOMEWORK_SYNC_SCHEMA_VERSION.toString())
        put("localId", localId)
        studentId?.let { put("studentId", it) }
        put("title", title)
        put("description", description)
        put("type", type.value)
        put("color", color?.toString())
        put("status", status.name)
        put("placement", placement.name)
        put("source", source.name)
        put("dueDate", dueDate.toString())
        put("dueDateTime", dueDateTime?.toString())
        put("subjectId", subjectId)
        put("subjectName", subjectName)
        put("teacherId", teacherId)
        put("roomId", roomId)
        put("timetableId", timetableId)
        put("timetableTimeId", timetableTimeId)
        put("timetableTimeLessonId", timetableTimeLessonId)
        put("lessonNumber", lessonNumber?.toString())
        put("weekday", weekday?.toString())
        put("sourceDate", sourceDate?.toString())
        put("createdAt", createdAt.toString())
        put("appUpdatedAt", updatedAt.toString())
        put("deletedAt", deletedAt?.toString())
        put("reminderAt", reminderAt?.toString())
        put("reminders", reminders.joinToString(",").ifEmpty { null })
    }

private fun HomeworkEntry.toGoogleReminders(timeZone: TimeZone): GoogleCalendarReminders {
    val start = dueDateTime ?: LocalDateTime(dueDate, LocalTime(0, 0))
    return GoogleCalendarReminders(
        useDefault = false,
        overrides =
            reminders
                .map { (start.toInstant(timeZone, TransitionHandler.USE_OFFSET_BEFORE) - it.toInstant(timeZone, TransitionHandler.USE_OFFSET_BEFORE)).inWholeMinutes }
                .filter { it in 0..40_320L }
                .map { GoogleCalendarReminderOverride(method = "popup", minutes = it.toInt()) },
    )
}

private fun String.parseInstantOrNull(): Instant? = runCatching { Instant.parse(this) }.getOrNull()

private fun String.parseGoogleDateTimeOrNull(): LocalDateTime? {
    val currentTimeZone = TimeZoneContext.System.currentTimeZone()
    return runCatching { Instant.parse(this).toLocalDateTime(currentTimeZone) }
        .getOrElse {
            runCatching { LocalDateTime.parse(this.take(16)) }.getOrNull()
        }
}

private fun LocalDateTime.plusOneHour(timeZone: TimeZone): LocalDateTime = toInstant(timeZone, TransitionHandler.USE_OFFSET_BEFORE).plus(1.hours).toLocalDateTime(timeZone)

private inline fun <reified T : Enum<T>> String.enumValueOrDefault(default: T): T = enumValues<T>().firstOrNull { it.name == this } ?: default
