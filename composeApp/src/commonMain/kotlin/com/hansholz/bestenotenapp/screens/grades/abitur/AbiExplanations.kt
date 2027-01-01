package com.hansholz.bestenotenapp.screens.grades.abitur

import androidx.compose.runtime.Composable
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.abitur_additional_exam
import bestenotenapp.composeapp.generated.resources.abitur_advanced_courses
import bestenotenapp.composeapp.generated.resources.abitur_bell
import bestenotenapp.composeapp.generated.resources.abitur_courses
import bestenotenapp.composeapp.generated.resources.abitur_exams
import bestenotenapp.composeapp.generated.resources.abitur_forecast
import bestenotenapp.composeapp.generated.resources.abitur_info_additional_exam_text
import bestenotenapp.composeapp.generated.resources.abitur_info_advanced_courses_text
import bestenotenapp.composeapp.generated.resources.abitur_info_advanced_courses_text_optional
import bestenotenapp.composeapp.generated.resources.abitur_info_bell_colloquium_doubled
import bestenotenapp.composeapp.generated.resources.abitur_info_bell_equal
import bestenotenapp.composeapp.generated.resources.abitur_info_bell_paper_doubled
import bestenotenapp.composeapp.generated.resources.abitur_info_block_one
import bestenotenapp.composeapp.generated.resources.abitur_info_block_one_text
import bestenotenapp.composeapp.generated.resources.abitur_info_doubled_semesters
import bestenotenapp.composeapp.generated.resources.abitur_info_exam_parts
import bestenotenapp.composeapp.generated.resources.abitur_info_exam_parts_text
import bestenotenapp.composeapp.generated.resources.abitur_info_exam_subjects
import bestenotenapp.composeapp.generated.resources.abitur_info_exam_subjects_text
import bestenotenapp.composeapp.generated.resources.abitur_info_fifth_exam_only_bell
import bestenotenapp.composeapp.generated.resources.abitur_info_fifth_exam_optional
import bestenotenapp.composeapp.generated.resources.abitur_info_forecast
import bestenotenapp.composeapp.generated.resources.abitur_info_forecast_text
import bestenotenapp.composeapp.generated.resources.abitur_info_grade_from
import bestenotenapp.composeapp.generated.resources.abitur_info_grades
import bestenotenapp.composeapp.generated.resources.abitur_info_including
import bestenotenapp.composeapp.generated.resources.abitur_info_including_text
import bestenotenapp.composeapp.generated.resources.abitur_info_including_text_range
import bestenotenapp.composeapp.generated.resources.abitur_info_last_grade_from
import bestenotenapp.composeapp.generated.resources.abitur_info_low_courses
import bestenotenapp.composeapp.generated.resources.abitur_info_low_courses_basic
import bestenotenapp.composeapp.generated.resources.abitur_info_low_courses_doubled
import bestenotenapp.composeapp.generated.resources.abitur_info_low_courses_text
import bestenotenapp.composeapp.generated.resources.abitur_info_low_courses_text_advanced
import bestenotenapp.composeapp.generated.resources.abitur_info_needed_average
import bestenotenapp.composeapp.generated.resources.abitur_info_needed_average_text
import bestenotenapp.composeapp.generated.resources.abitur_info_passing
import bestenotenapp.composeapp.generated.resources.abitur_info_passing_text
import bestenotenapp.composeapp.generated.resources.abitur_info_planning
import bestenotenapp.composeapp.generated.resources.abitur_info_planning_text
import bestenotenapp.composeapp.generated.resources.abitur_info_religion_covers_social
import bestenotenapp.composeapp.generated.resources.abitur_info_religion_never
import bestenotenapp.composeapp.generated.resources.abitur_info_required_courses
import bestenotenapp.composeapp.generated.resources.abitur_info_required_courses_additional
import bestenotenapp.composeapp.generated.resources.abitur_info_required_courses_text
import bestenotenapp.composeapp.generated.resources.abitur_info_required_exam_subjects
import bestenotenapp.composeapp.generated.resources.abitur_info_requirements
import bestenotenapp.composeapp.generated.resources.abitur_info_requirements_text
import bestenotenapp.composeapp.generated.resources.abitur_info_rules
import bestenotenapp.composeapp.generated.resources.abitur_info_rules_exact
import bestenotenapp.composeapp.generated.resources.abitur_info_rules_simplified
import bestenotenapp.composeapp.generated.resources.abitur_info_scoring
import bestenotenapp.composeapp.generated.resources.abitur_info_scoring_factor
import bestenotenapp.composeapp.generated.resources.abitur_info_scoring_good_exams
import bestenotenapp.composeapp.generated.resources.abitur_info_scoring_good_exams_advanced
import bestenotenapp.composeapp.generated.resources.abitur_info_secured
import bestenotenapp.composeapp.generated.resources.abitur_info_secured_text
import bestenotenapp.composeapp.generated.resources.abitur_info_semesters
import bestenotenapp.composeapp.generated.resources.abitur_info_semesters_text
import bestenotenapp.composeapp.generated.resources.abitur_info_sport_never
import bestenotenapp.composeapp.generated.resources.abitur_info_sport_only_advanced
import bestenotenapp.composeapp.generated.resources.abitur_info_third_exam_groups
import bestenotenapp.composeapp.generated.resources.abitur_info_third_exam_physics
import bestenotenapp.composeapp.generated.resources.abitur_info_total_points
import bestenotenapp.composeapp.generated.resources.abitur_info_total_points_text
import bestenotenapp.composeapp.generated.resources.abitur_info_unreachable
import bestenotenapp.composeapp.generated.resources.abitur_info_unreachable_text
import bestenotenapp.composeapp.generated.resources.abitur_info_written_and_oral
import bestenotenapp.composeapp.generated.resources.abitur_info_written_and_oral_text
import bestenotenapp.composeapp.generated.resources.abitur_requirement
import bestenotenapp.composeapp.generated.resources.abitur_targets
import bestenotenapp.composeapp.generated.resources.abitur_warning_block_one_parts
import bestenotenapp.composeapp.generated.resources.abitur_zero_course
import bestenotenapp.composeapp.generated.resources.abitur_zero_exam
import bestenotenapp.composeapp.generated.resources.abitur_zero_included_course
import com.hansholz.bestenotenapp.utils.LocalFormats
import com.hansholz.bestenotenapp.utils.resolve
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

val abiInfoTitles = listOf(Res.string.abitur_forecast, Res.string.abitur_courses, Res.string.abitur_exams, Res.string.abitur_targets)

@Composable
fun abiInfoSections(
    index: Int,
    rules: AbiRuleSet,
    exams: List<AbiExam>,
): List<Pair<String, String>> =
    when (index) {
        0 -> {
            listOf(
                stringResource(Res.string.abitur_info_total_points) to stringResource(Res.string.abitur_info_total_points_text),
                stringResource(Res.string.abitur_info_passing) to stringResource(Res.string.abitur_info_passing_text),
                stringResource(Res.string.abitur_info_grades) to
                    listOf(10, 15, 20, 25, 30, 35)
                        .map { stringResource(Res.string.abitur_info_grade_from, formatTenths(it, LocalFormats.current), abiThreshold(it)) }
                        .joinToString(" · ") + " · " + stringResource(Res.string.abitur_info_last_grade_from, formatTenths(40, LocalFormats.current), 300),
                stringResource(Res.string.abitur_info_forecast) to stringResource(Res.string.abitur_info_forecast_text),
                stringResource(Res.string.abitur_info_rules) to
                    stringResource(if (rules.exact) Res.string.abitur_info_rules_exact else Res.string.abitur_info_rules_simplified, rules.name.resolve()) +
                    (rules.note?.let { " " + stringResource(it) } ?: ""),
            )
        }

        1 -> {
            listOfNotNull(
                stringResource(Res.string.abitur_info_semesters) to stringResource(Res.string.abitur_info_semesters_text),
                stringResource(Res.string.abitur_info_including) to
                    if (rules.minCourses == rules.courses) {
                        stringResource(Res.string.abitur_info_including_text, rules.courses)
                    } else {
                        stringResource(Res.string.abitur_info_including_text_range, rules.minCourses, rules.courses)
                    },
                stringResource(Res.string.abitur_info_required_courses) to
                    stringResource(Res.string.abitur_info_required_courses_text) +
                    if (rules.requirements.isNotEmpty()) {
                        val requirements = rules.requirements.map { pluralStringResource(Res.plurals.abitur_requirement, it.courses, it.courses, stringResource(it.label)) }
                        " " + stringResource(Res.string.abitur_info_required_courses_additional, requirements.joinToString())
                    } else {
                        ""
                    },
                if (rules.doubledLks > 0) {
                    stringResource(Res.string.abitur_advanced_courses) to
                        stringResource(
                            if (rules.lkDoubleOptional) Res.string.abitur_info_advanced_courses_text_optional else Res.string.abitur_info_advanced_courses_text,
                            rules.doubledLks,
                        ) + if (rules.lkDoubledSlots < 4) " " + stringResource(Res.string.abitur_info_doubled_semesters, rules.lkDoubledSlots) else ""
                } else {
                    null
                },
                stringResource(Res.string.abitur_info_low_courses) to
                    (
                        rules.maxUnderLk?.let { stringResource(Res.string.abitur_info_low_courses_text_advanced, rules.maxUnder(rules.courses), it) }
                            ?: stringResource(Res.string.abitur_info_low_courses_text, rules.maxUnder(rules.courses))
                    ) +
                    (rules.maxUnderGk?.let { " " + stringResource(Res.string.abitur_info_low_courses_basic, it) } ?: "") +
                    (if (rules.underWeighted) " " + stringResource(Res.string.abitur_info_low_courses_doubled) else "") +
                    " " + stringResource(if (rules.zeroInAnyCourse) Res.string.abitur_zero_course else Res.string.abitur_zero_included_course),
                stringResource(Res.string.abitur_info_block_one) to
                    stringResource(Res.string.abitur_info_block_one_text) +
                    if (rules.averageOfFive) " " + stringResource(Res.string.abitur_warning_block_one_parts) else "",
                stringResource(Res.string.abitur_info_planning) to stringResource(Res.string.abitur_info_planning_text),
            )
        }

        2 -> {
            listOfNotNull(
                stringResource(Res.string.abitur_info_exam_subjects) to
                    stringResource(Res.string.abitur_info_exam_subjects_text, rules.examCount, rules.lkCount) +
                    if (rules.fifthOptional) {
                        " " + stringResource(if (rules.fifthOnlyBell) Res.string.abitur_info_fifth_exam_only_bell else Res.string.abitur_info_fifth_exam_optional)
                    } else {
                        ""
                    },
                stringResource(Res.string.abitur_info_written_and_oral) to stringResource(Res.string.abitur_info_written_and_oral_text, rules.writtenExams),
                exams
                    .filter { it.part != null }
                    .takeIf { it.isNotEmpty() }
                    ?.let { partExams ->
                        stringResource(Res.string.abitur_info_exam_parts) to
                            partExams
                                .map { exam ->
                                    val [part, weight] = exam.part!!
                                    stringResource(Res.string.abitur_info_exam_parts_text, exam.label, stringResource(part.inlineLabel), (weight * 100).roundToInt())
                                }.joinToString(" ")
                    },
                stringResource(Res.string.abitur_info_requirements) to
                    stringResource(Res.string.abitur_info_requirements_text) +
                    (if (rules.religionCoversSocial) " " + stringResource(Res.string.abitur_info_religion_covers_social) else "") +
                    (
                        if (rules.examRequirements.isNotEmpty()) {
                            " " + stringResource(Res.string.abitur_info_required_exam_subjects, rules.examRequirements.map { stringResource(it.first) }.joinToString())
                        } else {
                            ""
                        }
                    ) +
                    (
                        if (rules.sportExam) {
                            ""
                        } else if (rules.id in listOf("SN", "BY", "RP")) {
                            " " + stringResource(Res.string.abitur_info_sport_only_advanced)
                        } else {
                            " " + stringResource(Res.string.abitur_info_sport_never)
                        }
                    ) +
                    (if (rules.religionExam) "" else " " + stringResource(Res.string.abitur_info_religion_never)) +
                    (
                        rules.p3Groups?.let { groups ->
                            " " +
                                if (rules.p3OnlyPhysics) {
                                    stringResource(Res.string.abitur_info_third_exam_physics)
                                } else {
                                    stringResource(Res.string.abitur_info_third_exam_groups, groups.map { stringResource(it.label) }.joinToString())
                                }
                        } ?: ""
                    ),
                stringResource(Res.string.abitur_additional_exam) to stringResource(Res.string.abitur_info_additional_exam_text),
                stringResource(Res.string.abitur_info_scoring) to
                    stringResource(Res.string.abitur_info_scoring_factor, 300 / (exams.size * 15)) + " " +
                    (
                        if (rules.goodExamsLk > 0) {
                            pluralStringResource(Res.plurals.abitur_info_scoring_good_exams_advanced, rules.goodExamsLk, rules.minGoodExams(exams.size), rules.goodExamsLk)
                        } else {
                            stringResource(Res.string.abitur_info_scoring_good_exams, rules.minGoodExams(exams.size))
                        }
                    ) + " " + stringResource(Res.string.abitur_zero_exam),
                if (rules.examCount == 5 && rules.bellPaperShare != null) {
                    stringResource(Res.string.abitur_bell) to
                        stringResource(
                            when {
                                rules.bellPaperShare > 0.5f -> Res.string.abitur_info_bell_paper_doubled
                                rules.bellPaperShare < 0.5f -> Res.string.abitur_info_bell_colloquium_doubled
                                else -> Res.string.abitur_info_bell_equal
                            },
                        )
                } else {
                    null
                },
            )
        }

        else -> {
            listOfNotNull(
                stringResource(Res.string.abitur_info_needed_average) to stringResource(Res.string.abitur_info_needed_average_text),
                (stringResource(Res.string.abitur_info_secured) to stringResource(Res.string.abitur_info_secured_text)).takeIf { !rules.zeroInAnyCourse },
                stringResource(Res.string.abitur_info_unreachable) to stringResource(Res.string.abitur_info_unreachable_text),
            )
        }
    }
