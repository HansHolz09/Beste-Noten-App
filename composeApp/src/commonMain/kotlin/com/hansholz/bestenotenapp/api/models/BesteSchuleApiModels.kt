package com.hansholz.bestenotenapp.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Absence(
    val id: Int,
    val from: String,
    val to: String,
    @SerialName("recorded_at") val recordedAt: String? = null,
    val status: String? = null,
    val type: AbsenceType,
    val teacher: Teacher? = null,
    val verification: AbsenceVerification? = null,
    @SerialName("verification_note") val verificationNote: String? = null,
    @SerialName("verification_recorded_at") val verificationRecordedAt: String? = null,
)

@Serializable
data class AbsenceType(
    val name: String,
)

@Serializable
data class AbsenceVerification(
    val confirmed: Boolean? = null,
    val note: String? = null,
    @SerialName("recorded_at") val recordedAt: String? = null,
)

@Serializable
data class GradeCollection(
    val id: Int,
    val type: String,
    val weighting: Int,
    val name: String? = null,
    @SerialName("given_at") val givenAt: String,
    @SerialName("interval_id") val intervalId: Int,
    @SerialName("subject_id") val subjectId: Int,
    @SerialName("teacher_id") val teacherId: Int,
    val interval: Interval? = null,
    val subject: Subject? = null,
    val grades: List<Grade>? = null,
    val histories: List<History>? = null,
)

@Serializable
data class Grade(
    val id: Int,
    val value: String,
    @SerialName("given_at") val givenAt: String,
    val read: Boolean? = null,
    val histories: List<History>? = null,
)

@Serializable
data class Group(
    val id: Int,
    val name: String,
    val meta: Int,
    @SerialName("year_id") val yearId: Int,
    val level: Level? = null,
)

@Serializable
data class Guardian(
    val forename: String,
    val name: String,
)

@Serializable
data class History(
    val id: Int,
    @SerialName("history_entry_type") val historyEntryType: String,
    @SerialName("history_entry_id") val historyEntryId: Int,
    val body: String,
    @SerialName("conductor_type") val conductorType: String,
    val conductor: Conductor? = null,
)

@Serializable
data class Conductor(
    val id: Int,
    val forename: String?,
    val name: String?,
)

@Serializable
data class Interval(
    val id: Int,
    val name: String,
    val type: String,
    val from: String,
    val to: String,
    @SerialName("editable_to") val editableTo: String,
    @SerialName("interval_ids") val intervalIds: List<String>,
    @SerialName("year_id") val yearId: Int,
    @SerialName("certificate_date") val certificateDate: String? = null,
)

@Serializable
data class JournalDay(
    val date: String,
    val lessons: List<JournalLesson>? = null,
    val notes: List<JournalNote>? = null,
)

@Serializable
data class JournalDayStudentCount(
    val count: Int? = null,
    @SerialName("lessons_count") val lessonsCount: String? = null,
    @SerialName("not_present_count") val notPresentCount: Int? = null,
    @SerialName("not_present_with_absence_count") val notPresentWithAbsenceCount: Int? = null,
    @SerialName("not_present_without_absence_count") val notPresentWithoutAbsenceCount: Int? = null,
)

@Serializable
data class JournalLesson(
    val id: String? = null,
    val nr: String,
    val status: String,
    val ids: String? = null,
    val times: List<TimeTableTimeLesson>? = null,
    val subject: Subject? = null,
    val group: Group? = null,
    val teachers: List<Teacher>? = null,
    val rooms: List<Room>? = null,
    val notes: List<JournalNote>? = null,
    val time: TimeTableTimeLesson? = null,
)

@Serializable
data class JournalLessonStudentCount(
    val count: Int? = null,
    @SerialName("not_present_count") val notPresentCount: Int? = null,
    @SerialName("not_present_with_absence_count") val notPresentWithAbsenceCount: Int? = null,
    @SerialName("too_late_sum") val tooLateSum: Int? = null,
    @SerialName("too_early_sum") val tooEarlySum: Int? = null,
    @SerialName("missing_equipment_sum") val missingEquipmentSum: Int? = null,
    @SerialName("missing_homework_sum") val missingHomeworkSum: Int? = null,
)

@Serializable
data class JournalLessonStudentBySlot(
    val weekday: Int? = null,
    @SerialName("lesson_nr") val lessonNr: String? = null,
    val count: Int? = null,
    @SerialName("present_count") val presentCount: Int? = null,
    @SerialName("not_present_count") val notPresentCount: Int? = null,
    @SerialName("not_present_with_absence_count") val notPresentWithAbsenceCount: Int? = null,
    @SerialName("not_present_without_absence_count") val notPresentWithoutAbsenceCount: Int? = null,
)

@Serializable
data class JournalNote(
    val description: String? = null,
    val type: JournalNoteType? = null,
)

@Serializable
data class JournalNoteType(
    val name: String,
    val color: String? = null,
)

@Serializable
data class JournalWeek(
    val id: String,
    @SerialName("year_id") val yearId: String? = null,
    val days: List<JournalDay>? = null,
)

@Serializable
data class Level(
    val id: Int,
    val name: String,
    @SerialName("interval_type") val intervalType: String,
    @SerialName("time_type") val timeType: String,
    @SerialName("best_grade") val bestGrade: Int? = null,
    @SerialName("worst_grade") val worstGrade: Int? = null,
)

@Serializable
data class Room(
    val id: Int,
    @SerialName("local_id") val localId: String,
)

@Serializable
data class School(
    val name: String? = null,
    val email: String? = null,
    val type: String? = null,
    val street: String? = null,
    @SerialName("street_nr") val streetNr: String? = null,
    @SerialName("postal_code") val postalCode: String? = null,
    val city: String? = null,
    val state: String? = null,
)

@Serializable
data class SetCurrentYearRequest(
    val id: Int? = null,
)

@Serializable
data class Student(
    val id: Int,
    val forename: String? = null,
    val name: String? = null,
    val gender: String? = null,
    @SerialName("meta_groups") val metaGroups: List<Group>? = null,
    val intervals: List<Interval>? = null,
)

@Serializable
data class Subject(
    val id: Int? = null,
    @SerialName("local_id") val localId: String? = null,
    val name: String? = null,
    val teachers: List<Teacher>? = null,
)

@Serializable
data class Teacher(
    val id: Int? = null,
    @SerialName("local_id") val localId: String? = null,
    val forename: String? = null,
    val name: String? = null,
)

@Serializable
data class TimeTable(
    val id: String,
    @SerialName("valid_from") val validFrom: String,
    @SerialName("valid_to") val validTo: String,
    val weeks: List<TimeTableWeek>?,
    @SerialName("no_school_dates") val noSchoolDates: List<String>?,
    val lessons: List<TimeTableLesson>? = null,
)

@Serializable
data class TimeTableWeek(
    val nr: Int,
    val year: String,
    val types: List<String>,
)

@Serializable
data class TimeTableLesson(
    val weekday: Int,
    val nr: String,
    val subject: Subject? = null,
    val group: Group? = null,
    val teachers: List<Teacher>? = null,
    val rooms: List<Room>? = null,
    val weeks: List<String>? = null,
)

@Serializable
data class TimeTableTime(
    val name: String,
    val lessons: List<TimeTableTimeLesson>,
)

@Serializable
data class TimeTableTimeLesson(
    val id: String? = null,
    val nr: String? = null,
    val to: String? = null,
    val from: String? = null,
)

@Serializable
data class User(
    val id: Int? = null,
    val username: String? = null,
    val email: String? = null,
    val role: String? = null,
    val config: Config? = null,
    val school: School? = null,
    val year: Year? = null,
    val students: List<Student>? = null,
    val guardians: List<Guardian>? = null,
)

@Serializable
data class Config(
    @SerialName("year_id") val yearId: Int? = null,
)

@Serializable
data class Year(
    val id: Int,
    val ids: List<String>,
    val name: String,
    val from: String,
    val to: String,
)

@Serializable
data class Meta(
    @SerialName("last_page") val lastPage: Int? = null,
)

@Serializable
data class DataWrapper<T>(
    val data: T,
)

@Serializable
data class ListDataWrapper<T>(
    val data: List<T>,
    val meta: Meta? = null,
)

@Serializable
data class SiteStatusResponse(
    @SerialName("message_text") val messageText: String? = null,
    @SerialName("message_url") val messageUrl: String? = null,
)
