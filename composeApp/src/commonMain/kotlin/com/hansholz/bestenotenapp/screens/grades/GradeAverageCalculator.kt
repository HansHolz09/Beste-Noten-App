package com.hansholz.bestenotenapp.screens.grades

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.grades_average_error
import bestenotenapp.composeapp.generated.resources.grades_average_points
import com.hansholz.bestenotenapp.api.models.GradeCollection
import com.hansholz.bestenotenapp.api.models.Level
import com.hansholz.bestenotenapp.api.models.School
import com.hansholz.bestenotenapp.screens.grades.abitur.roundPoints
import com.hansholz.bestenotenapp.security.kSafeProvider
import com.hansholz.bestenotenapp.utils.LocalizedFormats
import com.hansholz.bestenotenapp.utils.LocalizedText
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.gradeScale
import com.hansholz.bestenotenapp.utils.localizedText
import com.hansholz.bestenotenapp.utils.parseGradeValue
import com.hansholz.bestenotenapp.utils.secondaryStage
import eu.anifantakis.lib.ksafe.KSafe
import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.roundToInt

class GradeAverageCalculator {
    @Serializable
    data class GradeWeightingStore(
        val subjects: Map<String, StoredSubjectWeightingConfig> = emptyMap(),
        val useWeighting: Boolean? = null,
    )

    @Serializable
    data class StoredSubjectWeightingConfig(
        val examWeight: Int = DEFAULT_WEIGHT,
        val otherWeight: Int = DEFAULT_WEIGHT,
        val typeCategoryOverrides: Map<String, Int> = emptyMap(),
        val examShareByCount: Boolean = false,
    )

    data class SubjectWeightingConfig(
        val examWeight: Int = DEFAULT_WEIGHT,
        val otherWeight: Int = DEFAULT_WEIGHT,
        val typeCategoryOverrides: Map<String, Int> = emptyMap(),
        val examShareByCount: Boolean = false,
    ) {
        fun weightFor(categoryId: Int): Int =
            when (categoryId) {
                CATEGORY_EXAM -> examWeight
                else -> otherWeight
            }.coerceIn(0, MAX_WEIGHT)

        fun categoryFor(typeName: String): Int = typeCategoryOverrides[typeName.trim()] ?: if (examTypes.contains(typeName.trim().uppercase())) CATEGORY_EXAM else CATEGORY_OTHER

        fun withCategoryWeight(
            categoryId: Int,
            weight: Int,
        ): SubjectWeightingConfig =
            when (categoryId) {
                CATEGORY_EXAM -> copy(examWeight = weight.coerceIn(0, MAX_WEIGHT), examShareByCount = false)
                else -> copy(otherWeight = weight.coerceIn(0, MAX_WEIGHT), examShareByCount = false)
            }

        fun withTypeCategory(
            typeName: String,
            categoryId: Int,
        ): SubjectWeightingConfig {
            val validCategory = if (categoryId == CATEGORY_EXAM) CATEGORY_EXAM else CATEGORY_OTHER
            return copy(typeCategoryOverrides = typeCategoryOverrides + (typeName to validCategory))
        }
    }

    fun defaultSubjectWeightingConfig(
        useWeightingInsteadOfPercent: Boolean,
        school: School? = null,
    ): SubjectWeightingConfig {
        val default = if (useWeightingInsteadOfPercent) SubjectWeightingConfig(examWeight = 1, otherWeight = 1) else SubjectWeightingConfig()
        return when (school?.state) {
            "Berlin", "Hessen" -> default.copy(examShareByCount = true)
            "Sachsen" -> default.copy(examShareByCount = school.type.orEmpty().contains("beruf", ignoreCase = true))
            "Brandenburg" -> if (useWeightingInsteadOfPercent) default.copy(otherWeight = 2) else SubjectWeightingConfig(33, 67)
            else -> default
        }
    }

    data class SubjectAverageResult(
        val average: Float?,
        val hasError: Boolean,
        val weightsSum: Int,
        val ignoreWeightingValidation: Boolean,
        val secondaryStage: SecondaryStage?,
        val gradeCount: Int = 0,
    )

    fun calculateSubjectAverage(
        collections: List<GradeCollection>,
        weighting: SubjectWeightingConfig,
        useWeightingInsteadOfPercent: Boolean,
        level: Level? = null,
    ): SubjectAverageResult {
        data class CategoryAggregation(
            var sum: Float = 0f,
            var count: Int = 0,
            val weight: Int,
        )

        val secondaryStage = level?.secondaryStage()
        val gradeScale = level?.gradeScale()

        val aggregations =
            mutableMapOf(
                CATEGORY_EXAM to CategoryAggregation(weight = weighting.weightFor(CATEGORY_EXAM)),
                CATEGORY_OTHER to CategoryAggregation(weight = weighting.weightFor(CATEGORY_OTHER)),
            )

        collections.forEach { collection ->
            val grade = parseGradeValue(collection.grades?.getOrNull(0)?.value) ?: return@forEach
            if (gradeScale?.contains(grade) == false || (gradeScale == null && grade !in 1f..6f)) return@forEach
            val categoryId = if (weighting.categoryFor(collection.type) == CATEGORY_EXAM) CATEGORY_EXAM else CATEGORY_OTHER
            val aggregation = aggregations.getValue(categoryId)
            aggregation.sum += grade
            aggregation.count += 1
        }

        val activeCategories = aggregations.values.filter { it.count > 0 }
        if (activeCategories.isEmpty()) {
            return SubjectAverageResult(
                average = null,
                hasError = false,
                weightsSum = 0,
                ignoreWeightingValidation = true,
                secondaryStage = secondaryStage,
            )
        }

        var weightedSum = 0f
        var weightsSum = 0
        val examsPerHalfYear =
            collections
                .filter { weighting.categoryFor(it.type) == CATEGORY_EXAM && parseGradeValue(it.grades?.getOrNull(0)?.value) != null }
                .groupingBy { it.intervalId }
                .eachCount()
                .values
                .average()
        activeCategories.forEach { category ->
            val weight =
                when {
                    !weighting.examShareByCount -> category.weight
                    category === aggregations[CATEGORY_EXAM] -> 1
                    else -> if (examsPerHalfYear >= 1.5) 1 else 2
                }
            weightedSum += weight * (category.sum / category.count.toFloat())
            weightsSum += weight
        }

        val ignoreWeightingValidation = activeCategories.size <= 1
        if (weightsSum == 0) {
            return SubjectAverageResult(
                average = null,
                hasError = weighting.examWeight + weighting.otherWeight == 0,
                weightsSum = weightsSum,
                ignoreWeightingValidation = ignoreWeightingValidation,
                secondaryStage = secondaryStage,
            )
        }

        val average = weightedSum / weightsSum
        val hasInvalidWeighting = !useWeightingInsteadOfPercent && !ignoreWeightingValidation && !weighting.examShareByCount && weightsSum != 100
        val hasError = average.isNaN() || hasInvalidWeighting

        return SubjectAverageResult(
            average = average,
            hasError = hasError,
            gradeCount = activeCategories.sumOf { it.count },
            weightsSum = weightsSum,
            ignoreWeightingValidation = ignoreWeightingValidation,
            secondaryStage = secondaryStage,
        )
    }

    fun formatAverageLabel(
        result: SubjectAverageResult,
        formats: LocalizedFormats,
    ): LocalizedText {
        if (result.hasError) return localizedText(Res.string.grades_average_error)
        if (result.average == null) return LocalizedText.Raw("Ø -")
        return if (result.secondaryStage == SecondaryStage.TWO) {
            localizedText(Res.string.grades_average_points, formats.decimal(formatPoints(result.average)), secondaryTwoGrade(result.average))
        } else {
            LocalizedText.Raw("Ø ${formats.decimal(formatAverage(result.average))}")
        }
    }

    fun subjectWeightingKey(
        subjectTitle: String?,
        collections: List<GradeCollection>,
    ): String {
        val subject = collections.firstNotNullOfOrNull { it.subject }

        val rawKey =
            when {
                subject?.id != null -> "id_${subject.id}"
                !subject?.localId.isNullOrBlank() -> "local_${subject.localId}"
                !subjectTitle.isNullOrBlank() -> "name_$subjectTitle"
                else -> "unknown"
            }
        return rawKey.replace(keyRegex, "_").trim('_').ifEmpty { "unknown" }
    }

    fun subjectTypeNames(collections: List<GradeCollection>): List<String> =
        collections
            .map { it.type.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()

    fun loadSubjectWeighting(
        store: GradeWeightingStore,
        subjectKey: String,
        school: School? = null,
    ): SubjectWeightingConfig {
        val stored = store.subjects[subjectKey]
        val defaultWeighting = defaultSubjectWeightingConfig(store.useWeighting == true, school)
        val examWeight = (stored?.examWeight ?: defaultWeighting.examWeight).coerceIn(0, MAX_WEIGHT)
        val otherWeight = (stored?.otherWeight ?: defaultWeighting.otherWeight).coerceIn(0, MAX_WEIGHT)

        val overrides =
            (stored?.typeCategoryOverrides ?: emptyMap())
                .mapNotNull { typeName ->
                    typeName.value
                        .takeIf { it == CATEGORY_EXAM || it == CATEGORY_OTHER }
                        ?.let { typeName.key to it }
                }.toMap()

        return SubjectWeightingConfig(
            examWeight = examWeight,
            otherWeight = otherWeight,
            typeCategoryOverrides = overrides,
            examShareByCount = stored?.examShareByCount ?: defaultWeighting.examShareByCount,
        )
    }

    fun withSubjectWeighting(
        store: GradeWeightingStore,
        subjectKey: String,
        weighting: SubjectWeightingConfig,
    ): GradeWeightingStore = store.copy(subjects = store.subjects + (subjectKey to weighting.normalize().toStored()))

    fun convertMode(
        store: GradeWeightingStore,
        useWeightingInsteadOfPercent: Boolean,
    ): GradeWeightingStore {
        if ((store.useWeighting == true) == useWeightingInsteadOfPercent) return store.copy(useWeighting = useWeightingInsteadOfPercent)
        return GradeWeightingStore(
            subjects =
                store.subjects.mapValues { [_, config] ->
                    val [examWeight, otherWeight] =
                        if (useWeightingInsteadOfPercent) {
                            convertPercentToWeight(config.examWeight, config.otherWeight)
                        } else {
                            convertWeightToPercent(config.examWeight, config.otherWeight)
                        }
                    config.copy(examWeight = examWeight, otherWeight = otherWeight)
                },
            useWeighting = useWeightingInsteadOfPercent,
        )
    }

    fun formatAverage(value: Float): String {
        val scaled = (value * 100).roundToInt()
        val integerPart = scaled / 100
        val decimalPart = abs(scaled % 100).toString().padStart(2, '0')
        return "$integerPart.$decimalPart"
    }

    private fun formatPoints(value: Float): String {
        val scaled = (value * 10).roundToInt()
        val integerPart = (scaled / 10).toString().padStart(2, '0')
        val decimalPart = abs(scaled % 10)
        return "$integerPart.$decimalPart"
    }

    private fun secondaryTwoGrade(value: Float): String =
        when (value.roundPoints().coerceIn(0, 15)) {
            15 -> "1+"
            14 -> "1"
            13 -> "1-"
            12 -> "2+"
            11 -> "2"
            10 -> "2-"
            9 -> "3+"
            8 -> "3"
            7 -> "3-"
            6 -> "4+"
            5 -> "4"
            4 -> "4-"
            3 -> "5+"
            2 -> "5"
            1 -> "5-"
            else -> "6"
        }

    fun loadStore(kSafe: KSafe): GradeWeightingStore =
        kSafeProvider(kSafe) {
            val store = get(WEIGHTING_STORAGE_KEY, GradeWeightingStore())
            if (kSafe.getKeyInfo("gradeAverageUseWeighting") == null) return store.copy(useWeighting = store.useWeighting == true)
            val migratedStore = store.copy(useWeighting = store.useWeighting ?: get("gradeAverageUseWeighting", false))
            saveStore(kSafe, migratedStore)
            kSafe.deleteDirect("gradeAverageUseWeighting")
            migratedStore
        }

    fun saveStore(
        kSafe: KSafe,
        store: GradeWeightingStore,
    ) = kSafeProvider(kSafe) { put(WEIGHTING_STORAGE_KEY, store) }

    private fun SubjectWeightingConfig.toStored(): StoredSubjectWeightingConfig =
        StoredSubjectWeightingConfig(
            examWeight = examWeight.coerceIn(0, MAX_WEIGHT),
            otherWeight = otherWeight.coerceIn(0, MAX_WEIGHT),
            typeCategoryOverrides =
                typeCategoryOverrides.filterValues { it == CATEGORY_EXAM || it == CATEGORY_OTHER },
            examShareByCount = examShareByCount,
        )

    private fun SubjectWeightingConfig.normalize(): SubjectWeightingConfig =
        copy(
            examWeight = examWeight.coerceIn(0, MAX_WEIGHT),
            otherWeight = otherWeight.coerceIn(0, MAX_WEIGHT),
            typeCategoryOverrides = typeCategoryOverrides.filterValues { it == CATEGORY_EXAM || it == CATEGORY_OTHER },
        )

    private fun convertWeightToPercent(
        examWeight: Int,
        otherWeight: Int,
    ): Pair<Int, Int> {
        val sanitizedExam = examWeight.coerceAtLeast(0)
        val sanitizedOther = otherWeight.coerceAtLeast(0)
        val sum = sanitizedExam + sanitizedOther
        if (sum <= 0) return DEFAULT_WEIGHT to DEFAULT_WEIGHT

        val examPercent = ((sanitizedExam.toDouble() / sum.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        val otherPercent = (100 - examPercent).coerceIn(0, 100)
        return examPercent to otherPercent
    }

    private fun convertPercentToWeight(
        examPercent: Int,
        otherPercent: Int,
    ): Pair<Int, Int> {
        val sanitizedExam = examPercent.coerceAtLeast(0)
        val sanitizedOther = otherPercent.coerceAtLeast(0)
        if (sanitizedExam == 0 && sanitizedOther == 0) return 1 to 1

        val gcd = greatestCommonDivisor(sanitizedExam, sanitizedOther).coerceAtLeast(1)
        val reducedExam = (sanitizedExam / gcd).coerceIn(0, MAX_WEIGHT)
        val reducedOther = (sanitizedOther / gcd).coerceIn(0, MAX_WEIGHT)
        return if (reducedExam == 0 && reducedOther == 0) {
            1 to 1
        } else {
            reducedExam to reducedOther
        }
    }

    private tailrec fun greatestCommonDivisor(
        a: Int,
        b: Int,
    ): Int =
        when {
            a == 0 -> b
            b == 0 -> a
            else -> greatestCommonDivisor(b, a % b)
        }

    companion object {
        const val CATEGORY_EXAM = 0
        const val CATEGORY_OTHER = 1

        private const val DEFAULT_WEIGHT = 50
        private const val MAX_WEIGHT = 100
        private const val WEIGHTING_STORAGE_KEY = "gradeWeightingData"

        private val keyRegex = Regex("[^A-Za-z0-9_-]")
        private val examTypes = setOf("KL", "KLAUSUR", "KA", "KLASSENARBEIT", "K")
    }
}
