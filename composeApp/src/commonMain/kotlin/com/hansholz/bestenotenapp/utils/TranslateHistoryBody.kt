package com.hansholz.bestenotenapp.utils

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.grades_history_assessment_created
import bestenotenapp.composeapp.generated.resources.grades_history_assessment_date_changed
import bestenotenapp.composeapp.generated.resources.grades_history_assessment_deleted
import bestenotenapp.composeapp.generated.resources.grades_history_assessment_name_changed
import bestenotenapp.composeapp.generated.resources.grades_history_assessment_read
import bestenotenapp.composeapp.generated.resources.grades_history_assessment_restored
import bestenotenapp.composeapp.generated.resources.grades_history_assessment_teacher_changed
import bestenotenapp.composeapp.generated.resources.grades_history_assessment_tendency_changed
import bestenotenapp.composeapp.generated.resources.grades_history_assessment_type_changed
import bestenotenapp.composeapp.generated.resources.grades_history_assessment_value_changed
import bestenotenapp.composeapp.generated.resources.grades_history_assessment_visibility_changed
import bestenotenapp.composeapp.generated.resources.grades_history_change
import bestenotenapp.composeapp.generated.resources.grades_history_date
import bestenotenapp.composeapp.generated.resources.grades_history_grade_created
import bestenotenapp.composeapp.generated.resources.grades_history_grade_date_changed
import bestenotenapp.composeapp.generated.resources.grades_history_grade_deleted
import bestenotenapp.composeapp.generated.resources.grades_history_grade_name_changed
import bestenotenapp.composeapp.generated.resources.grades_history_grade_read
import bestenotenapp.composeapp.generated.resources.grades_history_grade_restored
import bestenotenapp.composeapp.generated.resources.grades_history_grade_teacher_changed
import bestenotenapp.composeapp.generated.resources.grades_history_grade_tendency_changed
import bestenotenapp.composeapp.generated.resources.grades_history_grade_type_changed
import bestenotenapp.composeapp.generated.resources.grades_history_grade_value_changed
import bestenotenapp.composeapp.generated.resources.grades_history_grade_visibility_changed
import bestenotenapp.composeapp.generated.resources.grades_history_no_value
import com.hansholz.bestenotenapp.api.models.History
import org.jetbrains.compose.resources.StringResource

enum class HistoryObject(
    val read: StringResource,
    val actions: Map<String, StringResource>,
) {
    ASSESSMENT(
        Res.string.grades_history_assessment_read,
        mapOf(
            "Created" to Res.string.grades_history_assessment_created,
            "Deleted" to Res.string.grades_history_assessment_deleted,
            "Restored" to Res.string.grades_history_assessment_restored,
            "Updated Value" to Res.string.grades_history_assessment_value_changed,
            "Updated Tendency" to Res.string.grades_history_assessment_tendency_changed,
            "Updated Given_at" to Res.string.grades_history_assessment_date_changed,
            "Updated Visible_from" to Res.string.grades_history_assessment_visibility_changed,
            "Updated Teacher_id" to Res.string.grades_history_assessment_teacher_changed,
            "Updated Type" to Res.string.grades_history_assessment_type_changed,
            "Updated Name" to Res.string.grades_history_assessment_name_changed,
        ),
    ),
    GRADE(
        Res.string.grades_history_grade_read,
        mapOf(
            "Created" to Res.string.grades_history_grade_created,
            "Deleted" to Res.string.grades_history_grade_deleted,
            "Restored" to Res.string.grades_history_grade_restored,
            "Updated Value" to Res.string.grades_history_grade_value_changed,
            "Updated Tendency" to Res.string.grades_history_grade_tendency_changed,
            "Updated Given_at" to Res.string.grades_history_grade_date_changed,
            "Updated Visible_from" to Res.string.grades_history_grade_visibility_changed,
            "Updated Teacher_id" to Res.string.grades_history_grade_teacher_changed,
            "Updated Type" to Res.string.grades_history_grade_type_changed,
            "Updated Name" to Res.string.grades_history_grade_name_changed,
        ),
    ),
}

fun translateHistoryBody(
    type: HistoryObject,
    body: String,
    teachers: List<Pair<Int, String>>,
    formats: LocalizedFormats,
): LocalizedText {
    if (body.startsWith("Updated Read_at")) {
        return localizedText(type.read, formats.date(body.takeLast(21).dropLast(11)), body.takeLast(10).dropLast(5))
    }
    val text =
        teachers.fold(body) { str, [id, name] ->
            if (str.startsWith("Updated Teacher_id")) str.replace(Regex("\\b$id\\b")) { name } else str
        }
    val [action, oldValue, newValue] =
        Regex("""([\s\S]*?) \(([\s\S]*?) -> ([\s\S]*)\)""").matchEntire(text)?.destructured ?: return translateAction(type, text, formats)
    return localizedText(
        Res.string.grades_history_change,
        translateAction(type, action, formats),
        translateValue(oldValue, formats),
        translateValue(newValue, formats),
    )
}

private fun translateAction(
    type: HistoryObject,
    text: String,
    formats: LocalizedFormats,
): LocalizedText {
    val [action, resource] = type.actions.entries.find { it.key in text } ?: return translateValue(text, formats)
    return listOf(
        translateValue(text.substringBefore(action), formats),
        localizedText(resource),
        translateValue(text.substringAfter(action), formats),
    ).joinToText("")
}

private fun translateValue(
    value: String,
    formats: LocalizedFormats,
): LocalizedText {
    if (value == "''") return localizedText(Res.string.grades_history_no_value)
    val text = value.replace("'", "")
    return buildList {
        var end = 0
        Regex("""(\d{4})-(\d{2})-(\d{2})(?: 00:00:00)?""").findAll(text).forEach { match ->
            add(LocalizedText.Raw(text.substring(end, match.range.first)))
            val [year, month, day] = match.destructured
            val date = "$year-$month-$day"
            add(localizedText(Res.string.grades_history_date, day, month, year, parseDateOrNull(date)?.let { formats.date(it) } ?: date))
            end = match.range.last + 1
        }
        add(LocalizedText.Raw(text.substring(end)))
    }.joinToText("")
}

fun List<History>.filterHistory(): List<History> =
    this
        .filter { !it.body.contains("Read_by_type") }
        .filter { !it.body.contains("Read_by_id") }
