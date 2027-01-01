package com.hansholz.bestenotenapp.screens.grades.abitur

import com.hansholz.bestenotenapp.api.models.Year
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.screens.grades.GradeAverageCalculator
import com.hansholz.bestenotenapp.screens.grades.halfYearOf
import com.hansholz.bestenotenapp.screens.grades.halfYearsByYear
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.currentTimeZone
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.secondaryStage
import com.hansholz.bestenotenapp.utils.shortSubjectName
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

private fun gradeNumber(
    viewModel: ViewModel,
    year: Year,
): Int? =
    viewModel.levelsByYear[year.id]?.let { level ->
        (level.name.filter(Char::isDigit).toIntOrNull() ?: level.intervalType.filter(Char::isDigit).toIntOrNull())?.takeIf { it in 5..13 }
    }

private fun sekTwoYears(viewModel: ViewModel) = viewModel.years.distinctBy { it.id }.filter { viewModel.levelsByYear[it.id]?.secondaryStage() == SecondaryStage.TWO }

private fun journalLessons(viewModel: ViewModel) = viewModel.journalWeeks.flatMap { [_, week] -> week.days.orEmpty().flatMap { it.lessons.orEmpty() } }

fun hasSecondaryTwo(viewModel: ViewModel) = viewModel.level.value?.secondaryStage() == SecondaryStage.TWO || sekTwoYears(viewModel).isNotEmpty()

private val loadAbiDataMutex = Mutex()

suspend fun loadAbiData(viewModel: ViewModel) =
    loadAbiDataMutex.withLock {
        viewModel.loadYears()
        val years = sekTwoYears(viewModel)
        years.lastOrNull()?.let { viewModel.loadStudentGroups(listOf(it.id)) }
        viewModel.getJournalWeek()
        if (!viewModel.allGradeCollectionsLoaded.value) viewModel.loadMissingGradeCollections(years)
    }

fun abiYear(
    viewModel: ViewModel,
    qStart: Int,
): Int {
    val year = sekTwoYears(viewModel).lastOrNull() ?: return 0
    val fromYear = parseDateOrNull(year.from)?.year ?: return 0
    return fromYear + (gradeNumber(viewModel, year)?.let { qStart + 2 - it } ?: 2)
}

fun currentAbiRuleSet(
    viewModel: ViewModel,
    config: AbiConfig,
): AbiRuleSet {
    val school = viewModel.user.value?.school
    val id = config.ruleSetId ?: defaultAbiRuleSetId(school)
    val rules = abiRuleSet(id, 0)
    val hasThirteenYears =
        rules.thirteenYearTypes.isNotEmpty() &&
            (config.thirteenYears ?: rules.thirteenYearTypes.any { school?.type.orEmpty().contains(it, ignoreCase = true) })
    val qStartGrade = if (hasThirteenYears) 12 else rules.qStartGrade
    return abiRuleSet(id, abiYear(viewModel, qStartGrade + rules.qStartHalf)).copy(qStartGrade = qStartGrade)
}

fun detectLeistungskurse(
    viewModel: ViewModel,
    subjects: List<AbiSubject>,
    lkCount: Int,
): List<Int> {
    val lessons =
        viewModel.currentTimetable.value
            ?.lessons
            .orEmpty()
    val subjectIds = subjects.map { it.id }.toSet()
    val groups =
        viewModel.studentGroupsByYear.values
            .flatten()
            .filter { it.meta == 0 }
    val byName =
        groups
            .filter { group ->
                val letters = group.name.filter(Char::isLetter)
                (letters.length >= 2 && letters.all(Char::isUpperCase)) || lkRegex.containsMatchIn(group.name)
            }.mapNotNull { group ->
                lessons.firstOrNull { it.group?.id == group.id }?.subject?.id
                    ?: subjects
                        .firstOrNull { subject ->
                            val code = subject.code.filter(Char::isLetter)
                            code.isNotEmpty() && group.name.filter(Char::isLetter).contains(code, ignoreCase = true)
                        }?.id
            }.distinct()
    val byHours =
        lessons
            .mapNotNull { it.subject?.id }
            .groupingBy { it }
            .eachCount()
            .filter { it.value >= 4 }
            .keys
            .toList()
    return listOf(byName, byHours)
        .map { ids -> ids.filter { it in subjectIds } }
        .firstOrNull { it.size in 1..lkCount }
        .orEmpty()
}

fun buildAbiSubjects(
    viewModel: ViewModel,
    rules: AbiRuleSet,
    config: AbiConfig,
    gradeWeightings: GradeAverageCalculator.GradeWeightingStore,
): List<AbiSubject> {
    val calculator = GradeAverageCalculator()
    val halfYearsByYear = halfYearsByYear(viewModel)
    val years = sekTwoYears(viewModel).sortedBy { it.from }
    val qYears =
        if (years.any { gradeNumber(viewModel, it) != null }) {
            (0..1 + rules.qStartHalf)
                .runningFold<Int, Year?>(null) { previous, offset ->
                    years.lastOrNull { gradeNumber(viewModel, it) == rules.qStartGrade + offset && (previous == null || it.from > previous.from) }
                }.drop(1)
        } else {
            years.takeLast(2 + rules.qStartHalf)
        }
    val slots =
        List(4) { slot ->
            val half = slot + rules.qStartHalf
            qYears.getOrNull(half / 2)?.let { halfYearsByYear[it.id]?.getOrNull(half % 2) }
        }
    val today =
        Clock.System
            .now()
            .toLocalDateTime(currentTimeZone)
            .date
            .toString()
    val collections = viewModel.gradeCollections.distinctBy { it.id }
    val collectionsBySlot =
        collections
            .mapNotNull { collection ->
                halfYearOf(collection, halfYearsByYear)
                    ?.let { half -> slots.indexOfFirst { it?.id == half.id } }
                    ?.takeIf { it >= 0 }
                    ?.let { it to collection }
            }.groupBy({ it.first }, { it.second })
    val lastSekTwoYearId = years.lastOrNull()?.id
    val studentGroupIds = viewModel.studentGroupsByYear[lastSekTwoYearId].orEmpty().map { it.id }
    val lessons =
        viewModel.currentTimetable.value
            ?.lessons
            .orEmpty()
            .map { it.group to it.subject } +
            journalLessons(viewModel).map { it.group to it.subject }
    val subjects =
        (
            collectionsBySlot.values.flatten().mapNotNull { it.subject } +
                collections.filter { it.interval?.yearId == lastSekTwoYearId }.mapNotNull { it.subject } +
                lessons.filter { it.first?.id in studentGroupIds }.mapNotNull { it.second }
        ).filter { it.id != null }
            .distinctBy { it.id }
    val lks =
        config.leistungskurse
            .orEmpty()
            .filter { id -> subjects.any { it.id == id } }
            .take(rules.lkCount)
    return subjects
        .map { subject ->
            val id = subject.id!!
            val calculated =
                List(4) { slot ->
                    config.planned[courseKey(id, slot)]?.let { return@List AbiCourse(it.toFloat(), PointSource.PLANNED) }
                    val subjectCollections = collectionsBySlot[slot].orEmpty().filter { it.subjectId == id }
                    val level = subjectCollections.firstNotNullOfOrNull { viewModel.levelFor(it) }
                    calculator
                        .calculateSubjectAverage(
                            collections = subjectCollections,
                            weighting =
                                calculator.loadSubjectWeighting(
                                    store = gradeWeightings,
                                    subjectKey = calculator.subjectWeightingKey(subject.name, subjectCollections),
                                    school = viewModel.user.value?.school,
                                ),
                            useWeightingInsteadOfPercent = gradeWeightings.useWeighting == true,
                            level = level,
                        ).average
                        ?.takeIf { !it.isNaN() }
                        ?.let { AbiCourse(if (config.roundHalfYears) it.roundPoints().toFloat() else it, PointSource.CALCULATED) }
                }
            val known = calculated.filterNotNull()
            val estimate =
                known
                    .takeIf { it.isNotEmpty() }
                    ?.map { it.points }
                    ?.average()
                    ?.toFloat()
            AbiSubject(
                id = id,
                name = shortSubjectName(subject),
                code = subject.localId.orEmpty(),
                group = config.subjectGroups[id] ?: subjectGroup(subject.localId, subject.name),
                isLk = id in lks,
                courses =
                    calculated.mapIndexed { slot, course ->
                        course ?: estimate
                            ?.takeIf { slots[slot]?.to?.take(10)?.let { it >= today } ?: true }
                            ?.let { AbiCourse(if (config.roundHalfYears) it.roundPoints().toFloat() else it, PointSource.ESTIMATED) }
                    },
            )
        }.sortedWith(compareByDescending<AbiSubject> { it.isLk }.thenBy { it.group.ordinal }.thenBy { it.name })
}

private val lkRegex = Regex("""(^|[^A-Za-z])(LK|eA)([^A-Za-z]|$)""")

fun abiSubjectNames(
    viewModel: ViewModel,
    ids: List<Int>,
): List<String> {
    val subjects =
        viewModel.gradeCollections.mapNotNull { it.subject } +
            viewModel.currentTimetable.value
                ?.lessons
                .orEmpty()
                .mapNotNull { it.subject } +
            journalLessons(viewModel).mapNotNull { it.subject }
    return ids.mapNotNull { id -> subjects.find { it.id == id }?.let(::shortSubjectName) }
}
