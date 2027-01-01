package com.hansholz.bestenotenapp.screens.grades.abitur

import com.hansholz.bestenotenapp.utils.LocalizedText
import kotlinx.serialization.Serializable

@Serializable
data class AbiConfig(
    val ruleSetId: String? = null,
    val leistungskurse: List<Int>? = null,
    val examSubjects: Map<Int, Int> = emptyMap(),
    val examPoints: Map<Int, Int> = emptyMap(),
    val partPoints: Map<Int, Int> = emptyMap(),
    val extraPoints: Map<Int, Int> = emptyMap(),
    val bell: Boolean = false,
    val bellWritten: Int? = null,
    val bellColloquium: Int? = null,
    val planned: Map<String, Int> = emptyMap(),
    val included: Set<String> = emptySet(),
    val excluded: Set<String> = emptySet(),
    val roundHalfYears: Boolean = true,
    val subjectGroups: Map<Int, SubjectGroup> = emptyMap(),
    val setupDone: Boolean = false,
    val introSeen: Boolean = false,
    val thirteenYears: Boolean? = null,
)

enum class PointSource {
    CALCULATED,
    ESTIMATED,
    PLANNED,
}

data class AbiCourse(
    val points: Float,
    val source: PointSource,
)

data class AbiSubject(
    val id: Int,
    val name: String,
    val code: String,
    val group: SubjectGroup,
    val isLk: Boolean,
    val courses: List<AbiCourse?>,
)

data class AbiExam(
    val label: String,
    val subjectId: Int?,
    val points: Float,
    val result: Int,
    val estimated: Boolean,
    val written: Boolean,
    val part: Pair<AbiExamPart, Float>?,
)

data class AbiResult(
    val included: Set<String>,
    val mandatory: Set<String>,
    val doubled: Set<Int>,
    val blockI: Int,
    val blockII: Int,
    val exams: List<AbiExam>,
    val examChecks: List<Pair<LocalizedText, Boolean>>,
    val warnings: List<LocalizedText>,
    val hasGoodExams: Boolean,
) {
    val total = blockI + blockII
    val tenths = if (blockI >= 200 && blockII >= 100) abiTenths(total) else null
}
