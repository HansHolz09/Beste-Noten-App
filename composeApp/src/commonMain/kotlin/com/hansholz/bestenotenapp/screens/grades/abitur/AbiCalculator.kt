package com.hansholz.bestenotenapp.screens.grades.abitur

import androidx.compose.runtime.snapshots.Snapshot
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.abitur_check_area_languages
import bestenotenapp.composeapp.generated.resources.abitur_check_area_science
import bestenotenapp.composeapp.generated.resources.abitur_check_area_social
import bestenotenapp.composeapp.generated.resources.abitur_check_core_subjects
import bestenotenapp.composeapp.generated.resources.abitur_check_exam_subject
import bestenotenapp.composeapp.generated.resources.abitur_requirement
import bestenotenapp.composeapp.generated.resources.abitur_warning_block_one
import bestenotenapp.composeapp.generated.resources.abitur_warning_block_one_parts
import bestenotenapp.composeapp.generated.resources.abitur_warning_block_two
import bestenotenapp.composeapp.generated.resources.abitur_warning_choose_advanced_courses
import bestenotenapp.composeapp.generated.resources.abitur_warning_exam_subject_not_allowed
import bestenotenapp.composeapp.generated.resources.abitur_warning_exam_subjects_invalid
import bestenotenapp.composeapp.generated.resources.abitur_warning_exam_subjects_missing
import bestenotenapp.composeapp.generated.resources.abitur_warning_good_advanced_exams
import bestenotenapp.composeapp.generated.resources.abitur_warning_good_exams
import bestenotenapp.composeapp.generated.resources.abitur_warning_required_courses_missing
import bestenotenapp.composeapp.generated.resources.abitur_warning_subject_missing
import bestenotenapp.composeapp.generated.resources.abitur_warning_too_few_courses
import bestenotenapp.composeapp.generated.resources.abitur_warning_too_many_courses
import bestenotenapp.composeapp.generated.resources.abitur_warning_too_many_low_advanced_courses
import bestenotenapp.composeapp.generated.resources.abitur_warning_too_many_low_basic_courses
import bestenotenapp.composeapp.generated.resources.abitur_warning_too_many_low_courses
import bestenotenapp.composeapp.generated.resources.abitur_zero_course
import bestenotenapp.composeapp.generated.resources.abitur_zero_exam
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.screens.grades.GradeAverageCalculator
import com.hansholz.bestenotenapp.utils.LocalizedFormats
import com.hansholz.bestenotenapp.utils.LocalizedText
import com.hansholz.bestenotenapp.utils.localizedPlural
import com.hansholz.bestenotenapp.utils.localizedText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.floor

fun courseKey(
    subjectId: Int,
    slot: Int,
) = "$subjectId|$slot"

fun abiExamChecks(
    rules: AbiRuleSet,
    groups: List<SubjectGroup>,
): List<Pair<LocalizedText, Boolean>> {
    val core = setOf(SubjectGroup.GERMAN, SubjectGroup.MATH, SubjectGroup.LANGUAGE)
    val coreRequired = rules.examRequirements.count { [_, required] -> required.size == 1 && required.first() in core }
    val socialGroups = setOfNotNull(SubjectGroup.HISTORY, SubjectGroup.SOCIAL, SubjectGroup.RELIGION.takeIf { rules.religionCoversSocial })
    return rules.examRequirements.map { [label, required] -> localizedText(Res.string.abitur_check_exam_subject, label) to groups.any { it in required } } +
        listOfNotNull(
            (localizedText(Res.string.abitur_check_core_subjects) to (groups.count { it in core } >= 2)).takeIf { coreRequired < 2 },
            localizedText(Res.string.abitur_check_area_languages) to groups.any { it == SubjectGroup.GERMAN || it == SubjectGroup.LANGUAGE || it == SubjectGroup.ARTS },
            localizedText(Res.string.abitur_check_area_social) to groups.any { it in socialGroups },
            localizedText(Res.string.abitur_check_area_science) to groups.any { it == SubjectGroup.MATH || it == SubjectGroup.SCIENCE || it == SubjectGroup.COMPUTER },
        )
}

fun Float.roundPoints(): Int = floor(this + 0.5f + 1e-4f).toInt()

fun abiTenths(total: Int): Int? = if (total < 300) null else maxOf(10, (3060 - 3 * total) / 54)

fun formatTenths(
    tenths: Int,
    formats: LocalizedFormats,
): String = formats.decimal("${tenths / 10}.${tenths % 10}")

fun abiThreshold(tenths: Int): Int = maxOf(300, (3060 - 54 * (tenths + 1)) / 3 + 1)

fun calculateAbi(
    rules: AbiRuleSet,
    subjects: List<AbiSubject>,
    config: AbiConfig,
    openValue: Int? = null,
): AbiResult {
    val courses =
        subjects.flatMap { subject ->
            subject.courses.mapIndexedNotNull { slot, course ->
                course?.let { Triple(subject, slot, if (openValue != null && it.source == PointSource.ESTIMATED) openValue.toFloat() else it.points) }
            }
        }
    val points = courses.associate { [subject, slot, value] -> courseKey(subject.id, slot) to value }
    val subjectById = subjects.associateBy { it.id }
    val lks = subjects.filter { it.isLk }
    val examSubjectIds =
        List(rules.examCount) { i ->
            if (i < rules.lkCount) {
                lks.getOrNull(i)?.id
            } else {
                config.examSubjects[i]?.takeIf { id ->
                    val subject = subjectById[id] ?: return@takeIf false
                    i < rules.examSubjectCount(config) && !subject.isLk && rules.allowsExam(subject) && (i != 2 || rules.allowsThirdExam(subject))
                }
            }
        }.let { ids -> ids.mapIndexed { i, id -> id?.takeIf { ids.indexOf(it) == i } } }
    val activeExams = if (rules.fifthOptional && examSubjectIds.getOrNull(4) == null && !rules.usesBell(config)) 4 else rules.examCount
    val mandatory = courses.filter { it.first.id in examSubjectIds }.map { courseKey(it.first.id, it.second) }.toSet()

    fun evaluate(doubled: Set<Int>): Pair<Set<String>, Int> {
        val weights = courses.associate { [subject, slot] -> courseKey(subject.id, slot) to if (subject.id in doubled && slot < rules.lkDoubledSlots) 2 else 1 }

        fun score(keys: Set<String>): Float =
            keys.sumOf { (points.getValue(it) * weights.getValue(it)).toDouble() }.toFloat() * 40 / keys.sumOf { weights.getValue(it) }.coerceAtLeast(1)

        val selected = mandatory.toMutableSet()
        val available = courses.filter { courseKey(it.first.id, it.second) !in config.excluded }
        rules.requirements.forEach { requirement ->
            available
                .filter { it.first.group in requirement.groups }
                .groupBy { it.first.id }
                .values
                .map { subjectCourses -> subjectCourses.sortedByDescending { it.third }.take(requirement.courses) }
                .sortedByDescending { best -> best.sumOf { it.third.toDouble() } + if (best.any { courseKey(it.first.id, it.second) in mandatory }) 1000 else 0 }
                .take(requirement.subjects)
                .flatten()
                .forEach { selected += courseKey(it.first.id, it.second) }
        }
        if (rules.oneFromEachSubject) {
            available
                .groupBy { it.first.id }
                .filterKeys { id -> selected.none { it.startsWith("$id|") } }
                .values
                .forEach { subjectCourses -> subjectCourses.maxBy { it.third }.let { selected += courseKey(it.first.id, it.second) } }
        }
        selected += config.included.filter { it in points }
        available
            .map { courseKey(it.first.id, it.second) }
            .filter { it !in selected }
            .sortedByDescending { points.getValue(it) }
            .forEach { key ->
                if (selected.size < rules.minCourses || (selected.size < rules.courses && score(selected + key) > score(selected))) selected += key
            }
        return selected to score(selected).roundPoints()
    }

    val bestLks =
        lks
            .sortedByDescending { lk -> courses.filter { it.first.id == lk.id }.sumOf { it.third.toDouble() } }
            .take(rules.doubledLks)
            .map { it.id }
            .toSet()
    val doubled =
        if (rules.lkDoubleOptional && evaluate(emptySet()).second > evaluate(bestLks).second) emptySet() else bestLks
    val [included, blockI] = evaluate(doubled)

    val factor = 300 / (activeExams * 15)
    val includedPoints = included.map { points.getValue(it) }
    val exams =
        List(activeExams) { i ->
            val subjectId = examSubjectIds[i]
            val subject = subjectId?.let(subjectById::get)
            val isBell = rules.usesBell(config) && i == 4
            val isWritten = isBell || i < rules.writtenExams
            val part = subject?.takeIf { isWritten && !isBell }?.let { rules.examPart(it, i < rules.lkCount) }
            val enteredWritten = if (isBell) config.bellWritten else subjectId?.let(config.examPoints::get)
            val enteredSecond = if (isBell) config.bellColloquium else subjectId?.let(config.extraPoints::get)?.takeIf { isWritten }
            val enteredPart = subjectId?.let(config.partPoints::get)
            val estimate =
                openValue?.toFloat()
                    ?: (
                        subject
                            ?.courses
                            ?.filterNotNull()
                            ?.map { it.points }
                            ?.takeIf { it.isNotEmpty() } ?: includedPoints
                    ).takeIf { it.isNotEmpty() }
                        ?.average()
                        ?.toFloat()
                        ?.roundPoints()
                        ?.toFloat()
                    ?: 0f
            val written = enteredWritten?.toFloat() ?: estimate.takeIf { enteredSecond != null || (part != null && enteredPart != null) }
            val second = enteredSecond?.toFloat() ?: estimate.takeIf { isBell && enteredWritten != null }
            val examPoints =
                written?.let { points ->
                    part?.let { [_, weight] ->
                        val partPoints = enteredPart?.toFloat() ?: openValue?.toFloat() ?: points
                        (points * (1 - weight) + partPoints * weight).roundPoints().toFloat()
                    } ?: points
                }
            val value =
                when {
                    examPoints == null -> estimate
                    second == null -> examPoints
                    isBell && rules.bellPaperShare != null -> examPoints * rules.bellPaperShare + second * (1 - rules.bellPaperShare)
                    else -> (2f * examPoints + second) / 3f
                }
            AbiExam(
                label = if (isBell) "BeLL" else "P${i + 1}",
                subjectId = if (isBell) null else subjectId,
                points = value,
                result = (value * factor).roundPoints(),
                estimated = enteredWritten == null || (isBell && enteredSecond == null) || (part != null && enteredPart == null),
                written = isWritten,
                part = part,
            )
        }
    val blockII = exams.sumOf { it.result }
    val goodExams = exams.count { it.result >= 5 * factor }
    val minGoodExams = rules.minGoodExams(activeExams)
    val hasGoodLkExams = exams.take(rules.lkCount).count { it.result >= 5 * factor } >= rules.goodExamsLk
    val examChecks = abiExamChecks(rules, examSubjectIds.mapNotNull { id -> id?.let(subjectById::get)?.group })

    val warnings =
        buildList {
            if (lks.size < rules.lkCount) add(localizedText(Res.string.abitur_warning_choose_advanced_courses, rules.lkCount))
            if ((rules.lkCount until activeExams).any { examSubjectIds[it] == null && !(rules.usesBell(config) && it == 4) }) {
                add(localizedText(Res.string.abitur_warning_exam_subjects_missing))
            }
            if (included.size > rules.courses) add(localizedText(Res.string.abitur_warning_too_many_courses, rules.courses))
            if (included.size < rules.minCourses) add(localizedText(Res.string.abitur_warning_too_few_courses, rules.minCourses))
            val under = included.filter { points.getValue(it).roundPoints() < 5 }
            val underCount = if (rules.underWeighted) under.sumOf { if (it.substringBefore("|").toInt() in doubled) 2 else 1 } else under.size
            val maxUnder = rules.maxUnder(included.size)
            if (underCount > maxUnder) add(localizedText(Res.string.abitur_warning_too_many_low_courses, maxUnder))
            rules.maxUnderLk?.let { max ->
                if (under.count { subjectById[it.substringBefore("|").toInt()]?.isLk == true } > max) {
                    add(localizedText(Res.string.abitur_warning_too_many_low_advanced_courses, max))
                }
            }
            rules.maxUnderGk?.let { max ->
                if (under.count { subjectById[it.substringBefore("|").toInt()]?.isLk == false } > max) {
                    add(localizedText(Res.string.abitur_warning_too_many_low_basic_courses, max))
                }
            }
            if ((if (rules.zeroInAnyCourse) points.keys else included).any { points.getValue(it).roundPoints() == 0 }) add(localizedText(Res.string.abitur_zero_course))
            if (blockI < 200) add(localizedText(Res.string.abitur_warning_block_one))
            val includedByLevel = included.groupBy({ subjectById[it.substringBefore("|").toInt()]?.isLk }, { points.getValue(it) })
            if (rules.averageOfFive && includedByLevel.values.any { it.average() < 5 }) add(localizedText(Res.string.abitur_warning_block_one_parts))
            rules.requirements.forEach { requirement ->
                val fulfilled =
                    included
                        .mapNotNull { subjectById[it.substringBefore("|").toInt()] }
                        .filter { it.group in requirement.groups }
                        .groupingBy { it.id }
                        .eachCount()
                        .count { it.value >= requirement.courses } >= requirement.subjects
                if (!fulfilled && courses.any { it.first.group in requirement.groups }) {
                    add(
                        localizedText(
                            Res.string.abitur_warning_required_courses_missing,
                            localizedPlural(Res.plurals.abitur_requirement, requirement.courses, requirement.courses, requirement.label),
                        ),
                    )
                }
            }
            if (blockII < 100) add(localizedText(Res.string.abitur_warning_block_two))
            if (goodExams < minGoodExams) add(localizedText(Res.string.abitur_warning_good_exams, minGoodExams))
            if (!hasGoodLkExams) add(localizedText(Res.string.abitur_warning_good_advanced_exams, rules.goodExamsLk))
            if (exams.any { !it.estimated && it.points.roundPoints() == 0 }) add(localizedText(Res.string.abitur_zero_exam))
            (rules.lkCount until rules.examSubjectCount(config)).forEach { i ->
                val subject = config.examSubjects[i]?.let(subjectById::get)
                if (subject != null && examSubjectIds[i] == null) {
                    add(localizedText(Res.string.abitur_warning_exam_subject_not_allowed, subject.name, i + 1))
                }
            }
            if (rules.oneFromEachSubject) {
                subjects
                    .filter { subject -> subject.courses.any { it != null } && included.none { it.substringBefore("|").toInt() == subject.id } }
                    .forEach { add(localizedText(Res.string.abitur_warning_subject_missing, it.name)) }
            }
            if ((0 until activeExams).none { examSubjectIds[it] == null && !(rules.usesBell(config) && it == 4) } && examChecks.any { !it.second }) {
                add(localizedText(Res.string.abitur_warning_exam_subjects_invalid))
            }
        }

    return AbiResult(
        included = included,
        mandatory = mandatory,
        doubled = doubled,
        blockI = blockI,
        blockII = blockII,
        exams = exams,
        examChecks = examChecks,
        warnings = warnings,
        hasGoodExams = goodExams >= minGoodExams && hasGoodLkExams,
    )
}

data class AbiEvaluation(
    val rules: AbiRuleSet,
    val subjects: List<AbiSubject>,
    val result: AbiResult,
    val targets: List<Pair<Int, Int?>>,
    val config: AbiConfig,
)

suspend fun evaluateAbi(
    viewModel: ViewModel,
    config: AbiConfig,
    gradeWeightings: GradeAverageCalculator.GradeWeightingStore,
    withTargets: Boolean = true,
): AbiEvaluation =
    withContext(Dispatchers.Default) {
        val snapshot = Snapshot.takeSnapshot()
        try {
            snapshot.enter {
                val rules = currentAbiRuleSet(viewModel, config)
                val subjects = buildAbiSubjects(viewModel, rules, config, gradeWeightings)
                val result = calculateAbi(rules, subjects, config)
                val hasOpenValues = result.exams.any { it.estimated } || subjects.any { subject -> subject.courses.any { it?.source == PointSource.ESTIMATED } }
                val targets =
                    if (withTargets && hasOpenValues && subjects.any { subject -> subject.courses.any { it != null } }) {
                        val results = (0..15).map { calculateAbi(rules, subjects, config, it) }
                        val minimum = if (rules.zeroInAnyCourse || result.exams.any { it.estimated }) 1 else 0
                        listOf(10, 15, 20, 25, 30).map { tenths ->
                            tenths to (minimum..15).firstOrNull { results[it].tenths != null && results[it].total >= abiThreshold(tenths) && results[it].hasGoodExams }
                        }
                    } else {
                        emptyList()
                    }
                AbiEvaluation(rules, subjects, result, targets, config)
            }
        } finally {
            snapshot.dispose()
        }
    }
