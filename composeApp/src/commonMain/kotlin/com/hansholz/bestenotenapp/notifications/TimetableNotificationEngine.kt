package com.hansholz.bestenotenapp.notifications

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.notifications_added_count
import bestenotenapp.composeapp.generated.resources.notifications_added_description
import bestenotenapp.composeapp.generated.resources.notifications_added_label
import bestenotenapp.composeapp.generated.resources.notifications_added_title
import bestenotenapp.composeapp.generated.resources.notifications_canceled_count
import bestenotenapp.composeapp.generated.resources.notifications_canceled_description
import bestenotenapp.composeapp.generated.resources.notifications_canceled_label
import bestenotenapp.composeapp.generated.resources.notifications_canceled_title
import bestenotenapp.composeapp.generated.resources.notifications_change_added
import bestenotenapp.composeapp.generated.resources.notifications_change_canceled
import bestenotenapp.composeapp.generated.resources.notifications_change_restored
import bestenotenapp.composeapp.generated.resources.notifications_change_restored_canceled
import bestenotenapp.composeapp.generated.resources.notifications_change_room
import bestenotenapp.composeapp.generated.resources.notifications_change_subject
import bestenotenapp.composeapp.generated.resources.notifications_change_subject_room
import bestenotenapp.composeapp.generated.resources.notifications_change_subject_teacher
import bestenotenapp.composeapp.generated.resources.notifications_change_subject_teacher_room
import bestenotenapp.composeapp.generated.resources.notifications_change_teacher
import bestenotenapp.composeapp.generated.resources.notifications_change_teacher_room
import bestenotenapp.composeapp.generated.resources.notifications_lesson_count
import bestenotenapp.composeapp.generated.resources.notifications_lesson_label
import bestenotenapp.composeapp.generated.resources.notifications_lesson_number
import bestenotenapp.composeapp.generated.resources.notifications_lesson_numbers
import bestenotenapp.composeapp.generated.resources.notifications_lesson_title
import bestenotenapp.composeapp.generated.resources.notifications_line_lesson
import bestenotenapp.composeapp.generated.resources.notifications_line_lessons
import bestenotenapp.composeapp.generated.resources.notifications_next_week
import bestenotenapp.composeapp.generated.resources.notifications_next_week_day
import bestenotenapp.composeapp.generated.resources.notifications_note_count
import bestenotenapp.composeapp.generated.resources.notifications_note_description
import bestenotenapp.composeapp.generated.resources.notifications_note_label
import bestenotenapp.composeapp.generated.resources.notifications_note_title
import bestenotenapp.composeapp.generated.resources.notifications_restored_count
import bestenotenapp.composeapp.generated.resources.notifications_restored_description
import bestenotenapp.composeapp.generated.resources.notifications_restored_label
import bestenotenapp.composeapp.generated.resources.notifications_restored_title
import bestenotenapp.composeapp.generated.resources.notifications_room_count
import bestenotenapp.composeapp.generated.resources.notifications_room_description
import bestenotenapp.composeapp.generated.resources.notifications_room_label
import bestenotenapp.composeapp.generated.resources.notifications_room_title
import bestenotenapp.composeapp.generated.resources.notifications_subject_count
import bestenotenapp.composeapp.generated.resources.notifications_subject_description
import bestenotenapp.composeapp.generated.resources.notifications_subject_label
import bestenotenapp.composeapp.generated.resources.notifications_subject_title
import bestenotenapp.composeapp.generated.resources.notifications_teacher_count
import bestenotenapp.composeapp.generated.resources.notifications_teacher_description
import bestenotenapp.composeapp.generated.resources.notifications_teacher_label
import bestenotenapp.composeapp.generated.resources.notifications_teacher_title
import bestenotenapp.composeapp.generated.resources.notifications_this_week
import bestenotenapp.composeapp.generated.resources.notifications_today
import bestenotenapp.composeapp.generated.resources.notifications_tomorrow
import bestenotenapp.composeapp.generated.resources.notifications_unknown_room
import bestenotenapp.composeapp.generated.resources.notifications_unknown_subject
import bestenotenapp.composeapp.generated.resources.notifications_unknown_teacher
import bestenotenapp.composeapp.generated.resources.notifications_week_changes
import bestenotenapp.composeapp.generated.resources.notifications_week_of
import bestenotenapp.composeapp.generated.resources.unknown_subject
import bestenotenapp.composeapp.generated.resources.weekdays_short
import com.hansholz.bestenotenapp.api.BesteSchuleApi
import com.hansholz.bestenotenapp.api.models.Group
import com.hansholz.bestenotenapp.api.models.JournalDay
import com.hansholz.bestenotenapp.api.models.JournalLesson
import com.hansholz.bestenotenapp.api.models.JournalWeek
import com.hansholz.bestenotenapp.api.models.Room
import com.hansholz.bestenotenapp.api.models.Subject
import com.hansholz.bestenotenapp.api.models.Teacher
import com.hansholz.bestenotenapp.api.models.TimeTable
import com.hansholz.bestenotenapp.api.models.TimeTableLesson
import com.hansholz.bestenotenapp.data.writeBesteSchuleCache
import com.hansholz.bestenotenapp.security.kSafeProvider
import com.hansholz.bestenotenapp.utils.SimpleTime
import com.hansholz.bestenotenapp.utils.createTimetableLessonBlocks
import com.hansholz.bestenotenapp.utils.currentTimeZone
import com.hansholz.bestenotenapp.utils.isRelevant
import com.hansholz.bestenotenapp.utils.loadLocalizedFormats
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.runIgnoringErrors
import com.hansholz.bestenotenapp.utils.weekNr
import com.hansholz.bestenotenapp.utils.weekOfYear
import com.hansholz.bestenotenapp.utils.withRelevantLessons
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getStringArray
import kotlin.time.Clock

internal enum class TimetableChangeType(
    val title: StringResource,
    val label: StringResource,
    val count: PluralStringResource,
    val description: StringResource? = null,
) {
    Canceled(
        Res.string.notifications_canceled_title,
        Res.string.notifications_canceled_label,
        Res.plurals.notifications_canceled_count,
        Res.string.notifications_canceled_description,
    ),
    Teacher(
        Res.string.notifications_teacher_title,
        Res.string.notifications_teacher_label,
        Res.plurals.notifications_teacher_count,
        Res.string.notifications_teacher_description,
    ),
    Subject(
        Res.string.notifications_subject_title,
        Res.string.notifications_subject_label,
        Res.plurals.notifications_subject_count,
        Res.string.notifications_subject_description,
    ),
    Room(
        Res.string.notifications_room_title,
        Res.string.notifications_room_label,
        Res.plurals.notifications_room_count,
        Res.string.notifications_room_description,
    ),
    Lesson(
        Res.string.notifications_lesson_title,
        Res.string.notifications_lesson_label,
        Res.plurals.notifications_lesson_count,
    ),
    Added(
        Res.string.notifications_added_title,
        Res.string.notifications_added_label,
        Res.plurals.notifications_added_count,
        Res.string.notifications_added_description,
    ),
    Restored(
        Res.string.notifications_restored_title,
        Res.string.notifications_restored_label,
        Res.plurals.notifications_restored_count,
        Res.string.notifications_restored_description,
    ),
    Note(
        Res.string.notifications_note_title,
        Res.string.notifications_note_label,
        Res.plurals.notifications_note_count,
        Res.string.notifications_note_description,
    ),
}

internal object TimetableNotificationEngine {
    private const val KEY_STATE = "timetableNotificationsState"
    private const val KEY_TIMETABLES = "timetableNotificationsTimetables"
    private const val KEY_GROUPS = "timetableNotificationsGroups"
    private const val KEY_WEEK_END = "timetableNotificationsWeekEnd"
    private const val KEY_TIMETABLE_RELOADS = "timetableNotificationsTimetableReloads"

    val defaultTypes =
        listOf(
            TimetableChangeType.Canceled,
            TimetableChangeType.Teacher,
            TimetableChangeType.Subject,
            TimetableChangeType.Room,
            TimetableChangeType.Added,
            TimetableChangeType.Restored,
        ).map { it.name }
    val selectableTypes = TimetableChangeType.entries - TimetableChangeType.Lesson

    private val json = Json { ignoreUnknownKeys = true }
    private val kSafe get() = GradeNotificationEngine.kSafe
    private val mutex = Mutex()
    val freshWeeks = MutableSharedFlow<Pair<String, Map<String, JournalWeek>>>(extraBufferCapacity = 1)

    fun isEnabled(): Boolean = TimetableNotificationNotifier.isSupported && kSafeProvider(kSafe) { get("timetableNotificationsEnabled", false) }

    fun needsBaseline(): Boolean = isEnabled() && kSafeProvider(kSafe) { get<String?>(KEY_STATE, null) == null }

    fun clear() = listOf(KEY_STATE, KEY_TIMETABLES, KEY_GROUPS, KEY_WEEK_END, KEY_TIMETABLE_RELOADS).forEach(kSafe::deleteDirect)

    suspend fun check(
        api: BesteSchuleApi,
        studentId: String,
    ): Boolean =
        kSafeProvider(kSafe) {
            val now = Clock.System.now().toLocalDateTime(currentTimeZone)
            val today = now.date
            val monday = today.monday
            val weekEnd = get<String?>(KEY_WEEK_END, null)?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() }
            val nextWeekFrom = get("timetableNotificationsNextWeekFrom", 5)
            val mondays =
                buildList {
                    if (today.dayOfWeek.isoDayNumber <= 5 && (weekEnd == null || weekEnd.date.monday != monday || weekEnd > now)) add(monday)
                    if (nextWeekFrom in 1..today.dayOfWeek.isoDayNumber) add(monday.plus(7, DateTimeUnit.DAY))
                }

            var weeks = mondays.associateWith { api.journalWeekShow(it.weekNr, null, true, "days.lessons").data }
            shareWeeks(studentId, weeks)
            val groups =
                if (get("showOnlyRelevantData", get("showOnlyGroupRelevantData", true))) {
                    val yearIds =
                        weeks.values.flatMapTo(mutableSetOf()) { week ->
                            listOfNotNull(week.yearId?.toIntOrNull()) +
                                week.days
                                    .orEmpty()
                                    .flatMap { it.lessons.orEmpty() }
                                    .mapNotNull { it.group?.yearId }
                        }
                    val storedGroups = loadGroups()
                    val missingYearIds = yearIds - storedGroups.keys
                    if (missingYearIds.isEmpty()) {
                        storedGroups
                    } else {
                        val loadedGroups = api.groupsIndex(filterStudent = studentId, filterYear = missingYearIds.joinToString(",")).data.groupBy(Group::yearId)
                        (storedGroups + missingYearIds.associateWith { loadedGroups[it].orEmpty() }).also { put(KEY_GROUPS, json.encodeToString(it)) }
                    }
                } else {
                    null
                }
            if (groups != null) weeks = weeks.mapValues { it.value.withRelevantLessons(groups) }

            weeks[monday]
                ?.days
                .orEmpty()
                .flatMap { day -> day.lessons.orEmpty().mapNotNull { lesson -> lesson.time?.to?.let { parseDateOrNull(day.date)?.at(it) } } }
                .maxOrNull()
                ?.let { put(KEY_WEEK_END, it.toString()) }

            val days = weeks.values.flatMap { it.days.orEmpty() }.mapNotNull { day -> parseDateOrNull(day.date)?.let { it to day.lessons.orEmpty().withoutReplacedLessons() } }
            val storedTimetables = loadTimetables()
            val reloads =
                get(KEY_TIMETABLE_RELOADS, "")
                    .split("|")
                    .takeIf { it.first() == today.toString() }
                    ?.getOrNull(1)
                    ?.toIntOrNull() ?: 0
            val timetableChanged =
                storedTimetables != null && reloads < 3 &&
                    days.any { [date, lessons] -> lessons.any { it.status == "initial" && !storedTimetables.isRegular(date, it) } }
            val timetables =
                if (storedTimetables == null || timetableChanged) {
                    val allTimetables = api.timeTablesIndex().data
                    allTimetables
                        .filter { (parseDateOrNull(it.validFrom) ?: today) <= today.plus(14, DateTimeUnit.DAY) && (parseDateOrNull(it.validTo) ?: today) >= today }
                        .ifEmpty { listOfNotNull(allTimetables.lastOrNull()) }
                        .map { api.timeTablesShow(it.id).data }
                        .also {
                            put(KEY_TIMETABLES, json.encodeToString(it))
                            if (timetableChanged) put(KEY_TIMETABLE_RELOADS, "$today|${reloads + 1}")
                        }
                } else {
                    storedTimetables
                }

            val types = types()
            val firstname = get("showTeachersWithFirstname", false)
            val lookahead = get("timetableNotificationsLookahead", 5)
            val limit = get("timetableNotificationsDetailLimit", 3)
            val checkedAt = Clock.System.now().toEpochMilliseconds()
            mutex.withLock {
                if (!isEnabled()) return true
                if (get<String?>("studentId", null) != studentId) return false
                val state = loadState()
                val known =
                    state
                        ?.known
                        .orEmpty()
                        .filterKeys { (parseDateOrNull(it) ?: today) >= today }
                        .toMutableMap()
                val shown =
                    state
                        ?.shown
                        .orEmpty()
                        .filterKeys { (parseDateOrNull(it) ?: monday) >= monday }
                        .toMutableMap()
                days.groupBy { it.first.monday }.forEach { [weekMonday, weekDays] ->
                    val schoolDays = weekDays.filter { [date, lessons] -> date >= today && lessons.isNotEmpty() }.map { it.first }.sorted()
                    val allowedDays =
                        if (weekMonday != monday || lookahead >= 5) {
                            schoolDays
                        } else {
                            schoolDays.take(if (schoolDays.firstOrNull() == today) lookahead + 1 else lookahead)
                        }
                    val newItems =
                        weekDays.filter { it.first in allowedDays }.sortedBy { it.first }.flatMap { [date, lessons] ->
                            val changes = mutableMapOf<String, Pair<List<TimetableChangeType>, TimetableChangeText>>()
                            detect(date, lessons, timetables, groups, types, firstname)
                                .filter { it.lesson.isAfter(date, now) }
                                .forEach { result ->
                                    val previous = known[result.key]
                                    if (result.fingerprint != null) {
                                        if (previous?.fingerprint != result.fingerprint) {
                                            changes[result.key] = result.types to result.text
                                            known[result.key] = KnownTimetableChange(result.fingerprint, checkedAt)
                                        }
                                    } else if (previous != null && !result.changed) {
                                        known.remove(result.key)
                                        val previousTypes = previous.fingerprint.substringBefore("|").split(",")
                                        if (TimetableChangeType.Restored in types && previousTypes.any { it != TimetableChangeType.Note.name }) {
                                            changes[result.key] =
                                                listOf(TimetableChangeType.Restored) to
                                                TimetableChangeText(
                                                    if (TimetableChangeType.Canceled.name in previousTypes) {
                                                        TimetableChangeSentence.RestoredCanceled
                                                    } else {
                                                        TimetableChangeSentence.Restored
                                                    },
                                                    listOf(result.lesson.subject.label()),
                                                )
                                        }
                                    }
                                }
                            if (state == null) emptyList() else items(date, lessons, changes)
                        }
                    if (newItems.isNotEmpty()) {
                        val tag = weekMonday.toString()
                        val shownIds = TimetableNotificationNotifier.shownIds(tag)
                        val newKeys = newItems.flatMapTo(mutableSetOf()) { it.keys }
                        val items =
                            (
                                shown[tag].orEmpty().filter { item ->
                                    (if (limit < 0) item.id in shownIds else 0 in shownIds) &&
                                        (parseDateOrNull(item.date) ?: today) >= today &&
                                        item.keys.none(newKeys::contains)
                                } + newItems
                            ).sortedWith(compareBy({ it.date }, { it.from }))
                        if (!post(weekMonday, items, newItems, shownIds, limit, today)) return false
                        shown[tag] = items
                    }
                }
                put(KEY_STATE, json.encodeToString(TimetableNotificationState(known, shown)))
            }
            true
        }

    suspend fun markSeen(
        days: List<JournalDay>,
        loadedAt: Long,
    ) {
        if (!isEnabled()) return
        mutex.withLock {
            kSafeProvider(kSafe) {
                val state = loadState() ?: return
                val now = Clock.System.now().toLocalDateTime(currentTimeZone)
                val timetables = loadTimetables().orEmpty()
                val groups = loadGroups().takeIf { get("showOnlyRelevantData", get("showOnlyGroupRelevantData", true)) }
                val types = types()
                val firstname = get("showTeachersWithFirstname", false)
                val known = state.known.toMutableMap()
                val seenKeys = mutableSetOf<String>()
                days.forEach { day ->
                    val date = parseDateOrNull(day.date) ?: return@forEach
                    detect(date, day.lessons.orEmpty().withoutReplacedLessons(), timetables, groups, types, firstname)
                        .filter { it.lesson.isAfter(date, now) }
                        .forEach { result ->
                            if ((known[result.key]?.at ?: 0L) > loadedAt) return@forEach
                            if (result.fingerprint != null) {
                                known[result.key] = KnownTimetableChange(result.fingerprint, loadedAt)
                            } else {
                                known.remove(result.key)
                            }
                            seenKeys += result.key
                        }
                }
                val limit = get("timetableNotificationsDetailLimit", 3)
                val shown =
                    state.shown.mapValues { [tag, items] ->
                        val remaining = items.filter { item -> item.keys.none(seenKeys::contains) }
                        if (remaining.size != items.size) {
                            parseDateOrNull(tag)?.let { post(it, remaining, emptyList(), TimetableNotificationNotifier.shownIds(tag), limit, now.date) }
                        }
                        remaining
                    }
                if (known != state.known || shown != state.shown) put(KEY_STATE, json.encodeToString(TimetableNotificationState(known, shown)))
            }
        }
    }

    private suspend fun post(
        monday: LocalDate,
        items: List<TimetableNotificationItem>,
        newItems: List<TimetableNotificationItem>,
        shownIds: Set<Int>,
        limit: Int,
        today: LocalDate,
    ): Boolean {
        val tag = monday.toString()
        val separate = limit < 0
        val keptIds =
            when {
                items.isEmpty() -> emptySet()
                separate -> items.mapTo(mutableSetOf()) { it.id }.apply { if (items.size > 1) add(0) }
                else -> setOf(0)
            }
        TimetableNotificationNotifier.cancel(tag, shownIds - keptIds)
        val update = newItems.isNotEmpty() || 0 in shownIds
        val title = getPluralString(Res.plurals.notifications_week_changes, items.size, weekLabel(monday, today), items.size)
        val payloads =
            if (separate) {
                newItems.map { it.payload(it.id, today) } +
                    listOfNotNull(TimetableNotificationPayload(0, title, items.counts(), summary = true).takeIf { items.size > 1 && update })
            } else {
                listOfNotNull(
                    when {
                        items.isEmpty() || !update -> {
                            null
                        }

                        items.size == 1 && limit > 0 -> {
                            items.single().payload(0, today)
                        }

                        else -> {
                            TimetableNotificationPayload(
                                id = 0,
                                title = title,
                                body = items.counts(),
                                bigText =
                                    if (items.size <= limit) {
                                        items
                                            .map {
                                                val day = dayLabel(it.localDate, today, false)
                                                if (it.firstNr == it.lastNr) {
                                                    getString(Res.string.notifications_line_lesson, day, it.firstNr, it.loadText())
                                                } else {
                                                    getString(Res.string.notifications_line_lessons, day, it.firstNr, it.lastNr, it.loadText())
                                                }
                                            }.joinToString("\n")
                                    } else {
                                        items.groupBy { it.localDate }.map { [date, dayItems] -> "${dayLabel(date, today, false)}: ${dayItems.counts()}" }.joinToString("\n")
                                    },
                            )
                        }
                    },
                )
            }
        return payloads.isEmpty() || TimetableNotificationNotifier.show(tag, tag, payloads, newItems.isNotEmpty())
    }

    private suspend fun shareWeeks(
        studentId: String,
        weeks: Map<LocalDate, JournalWeek>,
    ) {
        val weeksByNr = weeks.mapKeys { it.key.weekNr }
        freshWeeks.tryEmit(studentId to weeksByNr)
        weeksByNr.forEach { [nr, week] ->
            runIgnoringErrors { writeBesteSchuleCache(studentId, "journalWeek_$nr", GradeNotificationEngine.cacheJson.encodeToString(week)) }
        }
    }

    private suspend fun TimetableNotificationItem.payload(
        id: Int,
        today: LocalDate,
    ) = TimetableNotificationPayload(
        id = id,
        title = "${getString(types.min().title)} · ${dayLabel(localDate, today, true)}",
        body =
            getString(if (firstNr == lastNr) Res.string.notifications_lesson_number else Res.string.notifications_lesson_numbers, firstNr, lastNr) +
                "${from?.let { from -> to?.let { " ($from-$it)" } }.orEmpty()}: ${loadText()}",
    )

    private suspend fun TimetableNotificationItem.loadText(): String {
        if (change == null) return text.orEmpty()
        val unknown =
            listOf(
                Res.string.unknown_subject,
                Res.string.notifications_unknown_teacher,
                Res.string.notifications_unknown_room,
                Res.string.notifications_unknown_subject,
                Res.string.notifications_unknown_teacher,
                Res.string.notifications_unknown_room,
            )
        val args = change.args.mapIndexed { index, arg -> arg ?: getString(unknown[index]) }
        return listOfNotNull(change.sentence?.let { getString(it.resource, *args.toTypedArray()) } ?: args.first(), change.notes).joinToString(": ")
    }

    private suspend fun List<TimetableNotificationItem>.counts() =
        groupingBy { it.types.min() }
            .eachCount()
            .entries
            .sortedBy { it.key }
            .map { [type, count] -> getPluralString(type.count, count, count) }
            .joinToString(", ")

    private suspend fun dayLabel(
        date: LocalDate,
        today: LocalDate,
        withWeek: Boolean,
    ) = when (date) {
        today -> {
            getString(Res.string.notifications_today)
        }

        today.plus(1, DateTimeUnit.DAY) -> {
            getString(Res.string.notifications_tomorrow)
        }

        else -> {
            val weekday = getStringArray(Res.array.weekdays_short)[date.dayOfWeek.isoDayNumber - 1]
            if (withWeek && date.monday != today.monday) getString(Res.string.notifications_next_week_day, weekday) else weekday
        }
    }

    private suspend fun weekLabel(
        monday: LocalDate,
        today: LocalDate,
    ) = when (monday) {
        today.monday -> getString(Res.string.notifications_this_week)
        today.monday.plus(7, DateTimeUnit.DAY) -> getString(Res.string.notifications_next_week)
        else -> getString(Res.string.notifications_week_of, loadLocalizedFormats().shortDate(monday))
    }

    private fun items(
        date: LocalDate,
        lessons: List<JournalLesson>,
        changes: Map<String, Pair<List<TimetableChangeType>, TimetableChangeText>>,
    ): List<TimetableNotificationItem> =
        createTimetableLessonBlocks(lessons, true).flatMap { block ->
            val groups = mutableListOf<MutableList<JournalLesson>>()
            var previous: Pair<List<TimetableChangeType>, TimetableChangeText>? = null
            block.sourceLessons.forEach { lesson ->
                val change = changes[lesson.key(date)]
                if (change != null && change == previous) {
                    groups.last() += lesson
                } else if (change != null) {
                    groups += mutableListOf(lesson)
                }
                previous = change
            }
            groups.map { group ->
                val [types, text] = changes.getValue(group.first().key(date))
                val firstTime = group.first().time
                val lastTime = group.last().time
                TimetableNotificationItem(
                    date = date.toString(),
                    nrs = if (group.size == 1) "${group.first().nr}." else "${group.first().nr}.-${group.last().nr}.",
                    from = firstTime?.from?.take(5),
                    to = lastTime?.to?.take(5),
                    types = types,
                    change = text,
                    keys = group.map { it.key(date) },
                )
            }
        }

    private fun detect(
        date: LocalDate,
        lessons: List<JournalLesson>,
        timetables: List<TimeTable>,
        groups: Map<Int, List<Group>>?,
        enabledTypes: Set<TimetableChangeType>,
        firstname: Boolean,
    ): List<TimetableLessonChange> {
        val timetableLessons = timetables.lessonsOn(date)
        return lessons.map { lesson ->
            val regular =
                if (lesson.status == "planned") {
                    val candidates =
                        timetableLessons.filter { it.nr == lesson.nr && (groups == null || it.group.isRelevant(groups)) }
                    candidates.firstOrNull { it.group?.id == lesson.group?.id && it.subject?.id == lesson.subject?.id }
                        ?: candidates.firstOrNull { it.group?.id == lesson.group?.id }
                        ?: candidates.singleOrNull()
                } else {
                    null
                }
            val notes = lesson.notes.orEmpty().mapNotNull { it.description?.trim()?.ifEmpty { null } }
            val allTypes =
                buildSet {
                    when {
                        lesson.status == "canceled" -> {
                            add(TimetableChangeType.Canceled)
                        }

                        lesson.status != "planned" -> {}

                        regular == null -> {
                            add(TimetableChangeType.Added)
                        }

                        else -> {
                            if (lesson.subject?.id != regular.subject?.id) add(TimetableChangeType.Subject)
                            if (lesson.teachers.teacherIds() != regular.teachers.teacherIds()) add(TimetableChangeType.Teacher)
                            if (lesson.rooms.roomIds() != regular.rooms.roomIds()) add(TimetableChangeType.Room)
                        }
                    }
                    if (notes.isNotEmpty()) add(TimetableChangeType.Note)
                }
            val changes = allTypes intersect enabledTypes
            val lessonChanges = changes.filter { it == TimetableChangeType.Teacher || it == TimetableChangeType.Subject || it == TimetableChangeType.Room }
            val types = (if (lessonChanges.size > 1) changes - lessonChanges.toSet() + TimetableChangeType.Lesson else changes).sorted()
            val subjectChanged = TimetableChangeType.Subject in lessonChanges
            val teacherChanged = TimetableChangeType.Teacher in lessonChanges
            val roomChanged = TimetableChangeType.Room in lessonChanges
            val added = TimetableChangeType.Added in types
            val text =
                TimetableChangeText(
                    sentence =
                        when {
                            TimetableChangeType.Canceled in types -> TimetableChangeSentence.Canceled
                            added -> TimetableChangeSentence.Added
                            subjectChanged && teacherChanged && roomChanged -> TimetableChangeSentence.SubjectTeacherRoom
                            subjectChanged && teacherChanged -> TimetableChangeSentence.SubjectTeacher
                            subjectChanged && roomChanged -> TimetableChangeSentence.SubjectRoom
                            teacherChanged && roomChanged -> TimetableChangeSentence.TeacherRoom
                            subjectChanged -> TimetableChangeSentence.Subject
                            teacherChanged -> TimetableChangeSentence.Teacher
                            roomChanged -> TimetableChangeSentence.Room
                            else -> null
                        },
                    args =
                        listOf(
                            lesson.subject.label(),
                            lesson.teachers.teachersLabel(firstname).takeIf { teacherChanged || added },
                            lesson.rooms.roomsLabel().takeIf { roomChanged || added },
                            regular?.subject.label().takeIf { subjectChanged },
                            regular?.teachers.teachersLabel(firstname).takeIf { teacherChanged },
                            regular?.rooms.roomsLabel().takeIf { roomChanged },
                        ),
                    notes = notes.joinToString(" · ").takeIf { TimetableChangeType.Note in types },
                )
            TimetableLessonChange(
                key = lesson.key(date),
                lesson = lesson,
                types = types,
                fingerprint =
                    types.takeIf { it.isNotEmpty() }?.let {
                        listOf(
                            it.joinToString(",") { type -> type.name },
                            lesson.status,
                            lesson.subject?.id,
                            lesson.teachers.teacherIds(),
                            lesson.rooms.roomIds(),
                            notes.takeIf { TimetableChangeType.Note in types },
                        ).joinToString("|")
                    },
                changed = allTypes.any { it != TimetableChangeType.Note },
                text = text,
            )
        }
    }

    private fun List<TimeTable>.lessonsOn(date: LocalDate): List<TimeTableLesson> {
        val timetable =
            firstOrNull { (parseDateOrNull(it.validFrom)?.let { from -> date >= from } ?: true) && (parseDateOrNull(it.validTo)?.let { to -> date <= to } ?: true) }
                ?: lastOrNull()
        val weekTypes =
            timetable
                ?.weeks
                ?.find {
                    it.nr == date.weekOfYear && it.year ==
                        date.monday
                            .plus(3, DateTimeUnit.DAY)
                            .year
                            .toString()
                }?.types
        return timetable?.lessons.orEmpty().filter {
            it.weekday == date.dayOfWeek.isoDayNumber && (weekTypes.isNullOrEmpty() || it.weeks.isNullOrEmpty() || it.weeks.any(weekTypes::contains))
        }
    }

    private fun List<TimeTable>.isRegular(
        date: LocalDate,
        lesson: JournalLesson,
    ) = lessonsOn(date).any {
        it.nr == lesson.nr &&
            it.group?.id == lesson.group?.id &&
            it.subject?.id == lesson.subject?.id &&
            it.teachers.teacherIds() == lesson.teachers.teacherIds() &&
            it.rooms.roomIds() == lesson.rooms.roomIds()
    }

    private fun List<JournalLesson>.withoutReplacedLessons() =
        filterNot { lesson -> lesson.status == "canceled" && any { it.status != "canceled" && it.nr == lesson.nr && it.group?.id == lesson.group?.id } }

    private fun JournalLesson.key(date: LocalDate) = "$date|$nr|${group?.id}"

    private fun JournalLesson.isAfter(
        date: LocalDate,
        now: LocalDateTime,
    ) = (time ?: times?.firstOrNull())?.from?.let { date.at(it) > now } ?: (date > now.date)

    private fun LocalDate.at(time: String) = SimpleTime.parse(time).let { LocalDateTime(this, LocalTime(it.hour, it.minute)) }

    private val LocalDate.monday get() = minus(dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)

    private fun List<Teacher>?.teacherIds() = orEmpty().map { it.id?.toString() ?: it.localId ?: "${it.forename} ${it.name}" }.toSet()

    private fun List<Room>?.roomIds() = orEmpty().map { it.id }.toSet()

    private fun Subject?.label() = this?.name ?: this?.localId

    private fun List<Teacher>?.teachersLabel(firstname: Boolean) =
        orEmpty()
            .joinToString {
                listOfNotNull(if (firstname) it.forename else it.forename?.take(1)?.plus("."), it.name).joinToString(" ").ifEmpty { it.localId ?: "?" }
            }.ifEmpty { null }

    private fun List<Room>?.roomsLabel() = orEmpty().joinToString { it.localId }.ifEmpty { null }

    private fun types() =
        kSafeProvider(kSafe) {
            get("timetableNotificationsTypes", defaultTypes).mapNotNullTo(mutableSetOf()) { name -> TimetableChangeType.entries.firstOrNull { it.name == name } }
        }

    private fun loadState() = kSafeProvider(kSafe) { get<String?>(KEY_STATE, null)?.let { runCatching { json.decodeFromString<TimetableNotificationState>(it) }.getOrNull() } }

    private fun loadTimetables() = kSafeProvider(kSafe) { get<String?>(KEY_TIMETABLES, null)?.let { runCatching { json.decodeFromString<List<TimeTable>>(it) }.getOrNull() } }

    private fun loadGroups() =
        kSafeProvider(kSafe) { get<String?>(KEY_GROUPS, null)?.let { runCatching { json.decodeFromString<Map<Int, List<Group>>>(it) }.getOrNull() }.orEmpty() }

    private class TimetableLessonChange(
        val key: String,
        val lesson: JournalLesson,
        val types: List<TimetableChangeType>,
        val fingerprint: String?,
        val changed: Boolean,
        val text: TimetableChangeText,
    )

    private enum class TimetableChangeSentence(
        val resource: StringResource,
    ) {
        Canceled(Res.string.notifications_change_canceled),
        Added(Res.string.notifications_change_added),
        Subject(Res.string.notifications_change_subject),
        Teacher(Res.string.notifications_change_teacher),
        Room(Res.string.notifications_change_room),
        SubjectTeacher(Res.string.notifications_change_subject_teacher),
        SubjectRoom(Res.string.notifications_change_subject_room),
        TeacherRoom(Res.string.notifications_change_teacher_room),
        SubjectTeacherRoom(Res.string.notifications_change_subject_teacher_room),
        RestoredCanceled(Res.string.notifications_change_restored_canceled),
        Restored(Res.string.notifications_change_restored),
    }

    @Serializable
    private data class TimetableChangeText(
        val sentence: TimetableChangeSentence?,
        val args: List<String?>,
        val notes: String? = null,
    )

    @Serializable
    private data class KnownTimetableChange(
        val fingerprint: String,
        val at: Long,
    )

    @Serializable
    private data class TimetableNotificationItem(
        val date: String,
        val nrs: String,
        val from: String?,
        val to: String?,
        val types: List<TimetableChangeType>,
        val change: TimetableChangeText? = null,
        val keys: List<String>,
        val text: String? = null, // Only set by older versions
    ) {
        val firstNr get() = nrs.substringBefore("-").removeSuffix(".")
        val lastNr get() = nrs.substringAfter("-").removeSuffix(".")
        val id get() = keys.first().hashCode().takeIf { it != 0 } ?: 1
        val localDate get() = LocalDate.parse(date)
    }

    @Serializable
    private data class TimetableNotificationState(
        val known: Map<String, KnownTimetableChange> = emptyMap(),
        val shown: Map<String, List<TimetableNotificationItem>> = emptyMap(),
    )
}
