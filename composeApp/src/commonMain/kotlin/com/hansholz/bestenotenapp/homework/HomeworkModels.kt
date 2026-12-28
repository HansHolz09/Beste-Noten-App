package com.hansholz.bestenotenapp.homework

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.homework_type_appointment
import bestenotenapp.composeapp.generated.resources.homework_type_homework
import bestenotenapp.composeapp.generated.resources.homework_type_note
import bestenotenapp.composeapp.generated.resources.homework_type_test
import com.hansholz.bestenotenapp.utils.LocalizedText
import com.hansholz.bestenotenapp.utils.localizedText
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Instant

internal const val HOMEWORK_SYNC_SCHEMA_VERSION = 3
internal const val MAX_HOMEWORK_REMINDERS = 5

@Serializable
data class HomeworkEntry(
    val localId: String,
    val title: String,
    val description: String?,
    val type: HomeworkType,
    val status: HomeworkStatus,
    val placement: HomeworkPlacement,
    val dueDate: LocalDate,
    val dueDateTime: LocalDateTime?,
    val subjectId: String?,
    val subjectName: String?,
    val teacherId: String?,
    val roomId: String?,
    val timetableId: String?,
    val timetableTimeId: String?,
    val timetableTimeLessonId: String?,
    val lessonNumber: Int?,
    val weekday: Int?,
    val sourceDate: LocalDate?,
    val source: HomeworkSource,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
    val reminderAt: LocalDateTime? = null,
    val color: Int? = null,
    val additionalReminders: List<LocalDateTime> = emptyList(),
    val studentId: String? = null,
)

@Serializable
@JvmInline
value class HomeworkType(
    val value: String,
) {
    val label: LocalizedText
        get() =
            when (value) {
                HOMEWORK.value -> localizedText(Res.string.homework_type_homework)
                TEST.value -> localizedText(Res.string.homework_type_test)
                APPOINTMENT.value -> localizedText(Res.string.homework_type_appointment)
                NOTE.value -> localizedText(Res.string.homework_type_note)
                else -> LocalizedText.Raw(value)
            }

    companion object {
        val HOMEWORK = HomeworkType("HOMEWORK")
        val TEST = HomeworkType("TEST")
        val APPOINTMENT = HomeworkType("APPOINTMENT")
        val NOTE = HomeworkType("NOTE")

        val defaults = listOf(HOMEWORK, TEST, APPOINTMENT, NOTE)
    }
}

@Serializable
enum class HomeworkStatus {
    OPEN,
    DONE,
    DELETED,
}

@Serializable
enum class HomeworkPlacement {
    DAY,
    LESSON,
}

@Serializable
enum class HomeworkSource {
    USER,
}

@Serializable
data class CalendarSyncMapping(
    val localId: String,
    val googleCalendarId: String,
    val googleEventId: String?,
    val googleEtag: String?,
    val googleUpdatedAt: Instant?,
    val syncState: SyncState,
    val lastSyncedHash: String?,
)

@Serializable
data class SyncOutboxItem(
    val id: String,
    val localId: String,
    val operation: SyncOperation,
    val createdAt: Instant,
    val retryCount: Int,
)

@Serializable
enum class SyncOperation {
    CREATE,
    UPDATE,
    DELETE,
}

@Serializable
enum class SyncState {
    SYNCED,
    ERROR,
}

fun newHomeworkId(): String = "hw-${Clock.System.now().toEpochMilliseconds()}-${Random.nextInt(100_000, 999_999)}"

fun newOutboxId(): String = "outbox-${Clock.System.now().toEpochMilliseconds()}-${Random.nextInt(100_000, 999_999)}"

fun HomeworkEntry.hasManualOrigin(): Boolean = source == HomeworkSource.USER && status != HomeworkStatus.DELETED

fun HomeworkEntry.stableSyncHash(): String =
    listOf(
        localId,
        studentId.orEmpty(),
        title,
        description.orEmpty(),
        type.value,
        status.name,
        placement.name,
        dueDate.toString(),
        dueDateTime?.toString().orEmpty(),
        subjectId.orEmpty(),
        subjectName.orEmpty(),
        teacherId.orEmpty(),
        roomId.orEmpty(),
        timetableId.orEmpty(),
        timetableTimeId.orEmpty(),
        timetableTimeLessonId.orEmpty(),
        lessonNumber?.toString().orEmpty(),
        weekday?.toString().orEmpty(),
        sourceDate?.toString().orEmpty(),
        source.name,
        updatedAt.toString(),
        deletedAt?.toString().orEmpty(),
        reminderAt?.toString().orEmpty(),
    ).plus(listOfNotNull(color?.toString())).plus(additionalReminders.map(LocalDateTime::toString)).joinToString("|")

val HomeworkEntry.reminders: List<LocalDateTime>
    get() = listOfNotNull(reminderAt) + additionalReminders

// Default titles in all languages, as entries keep the one from when they were created
val HomeworkEntry.hasTypeAsTitle: Boolean
    get() =
        title in
            when (type) {
                HomeworkType.HOMEWORK -> listOf("Hausaufgabe", "Homework")
                HomeworkType.TEST -> listOf("Test")
                HomeworkType.APPOINTMENT -> listOf("Termin", "Appointment")
                HomeworkType.NOTE -> listOf("Notiz", "Untitled note")
                else -> listOf(type.value)
            }

val HomeworkEntry.displayTitle: LocalizedText
    get() = if (hasTypeAsTitle) type.label else LocalizedText.Raw(title)
