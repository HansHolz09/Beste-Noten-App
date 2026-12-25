package com.hansholz.bestenotenapp.screens.home.greetings

import com.hansholz.bestenotenapp.api.models.JournalLesson
import com.hansholz.bestenotenapp.utils.SimpleTime
import com.hansholz.bestenotenapp.utils.currentTimeZone
import com.hansholz.bestenotenapp.utils.isRelevant
import com.hansholz.bestenotenapp.utils.isSchoolDay
import com.hansholz.bestenotenapp.utils.isWeekend
import com.hansholz.bestenotenapp.utils.shortSubjectName
import com.hansholz.bestenotenapp.utils.weekNr
import com.hansholz.bestenotenapp.utils.withRelevantLessons
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

data class SchoolLesson(
    val nr: Int,
    val from: SimpleTime,
    val to: SimpleTime,
    val subject: String,
    val subjectId: Int?,
    val room: String?,
    val notes: List<String>,
) {
    val isTest = notes.any { it.equals("test", ignoreCase = true) }
    val isExam = notes.any { it.contains("klassenarbeit", ignoreCase = true) || it.contains("klausur", ignoreCase = true) }
}

data class SchoolDay(
    val date: LocalDate,
    val lessons: List<SchoolLesson>,
    val canceled: List<SchoolLesson>,
    val hasCancellations: Boolean = false,
) {
    val isFree = lessons.isEmpty() && canceled.isEmpty()
    val start = lessons.firstOrNull()?.from
    val end = lessons.lastOrNull()?.to
    val subjects = lessons.map { it.subject }.distinct()
    val rooms = lessons.mapNotNull { it.room }.distinct()
    val doubles =
        lessons
            .zipWithNext()
            .filter { [first, second] -> first.subject == second.subject && second.nr == first.nr + 1 }
            .map { it.first.subject }
}

// Null if the timetable is not up to date or it is not clear which lessons the student has
fun GreetingContext.schoolDay(date: LocalDate): SchoolDay? {
    if (date.isWeekend() || viewModel.user.value
            ?.config
            ?.yearId != null
    ) {
        return null
    }
    val week = viewModel.journalWeeks.firstOrNull { it.first == date.weekNr }?.second ?: return null
    val loadedAt = viewModel.journalWeekLoadedAt[week.id]?.let { Instant.fromEpochMilliseconds(it).toLocalDateTime(currentTimeZone).date }
    if ((loadedAt == null || loadedAt < minOf(date, today)) && !viewModel.isDemoAccount.value) return null
    val day = week.days?.find { it.date.take(10) == date.toString() }
    val allLessons = day?.lessons.orEmpty()
    if (allLessons.isEmpty()) {
        val isUnknown =
            if (freeDates != null) {
                isSchoolDay(date, freeDates, listOfNotNull(year))
            } else {
                date.month.number in 8..9 && week.days.orEmpty().all { it.lessons.isNullOrEmpty() }
            }
        return SchoolDay(date, emptyList(), emptyList()).takeIf { !isUnknown }
    }
    val groups = viewModel.studentGroupsByYear.toMap()
    if (allLessons.any { it.group != null && groups[it.group.yearId].isNullOrEmpty() }) return null
    if (!showOnlyRelevantData && allLessons.any { !it.group.isRelevant(groups) }) return null
    val relevantLessons = day!!.withRelevantLessons(groups).lessons.orEmpty()
    if (relevantLessons.isEmpty()) return null
    val [canceled, lessons] = relevantLessons.partition { it.status == "canceled" }.toList().map { list -> list.map { it.toSchoolLesson() ?: return null } }
    val lessonsByNr = lessons.groupBy { it.nr }
    if (lessonsByNr.values.any { sameTime -> sameTime.map { it.subject }.distinct().size > 1 }) return null
    return SchoolDay(
        date = date,
        lessons = lessonsByNr.values.map { it.first() }.sortedBy { it.from },
        canceled = canceled.filter { it.nr !in lessonsByNr }.distinctBy { it.nr }.sortedBy { it.from },
        hasCancellations = allLessons.any { it.status == "canceled" && it.group.isRelevant(groups) },
    )
}

private fun JournalLesson.toSchoolLesson(): SchoolLesson? {
    return SchoolLesson(
        nr = nr.toIntOrNull() ?: return null,
        from = SimpleTime.parse(time?.from ?: return null),
        to = SimpleTime.parse(time.to ?: return null),
        subject = shortSubjectName(subject ?: return null),
        subjectId = subject.id,
        room =
            rooms
                ?.singleOrNull()
                ?.localId
                ?.removePrefix("Raum ")
                ?.takeIf { it.length in 1..6 },
        notes = notes.orEmpty().mapNotNull { it.type?.name },
    )
}
