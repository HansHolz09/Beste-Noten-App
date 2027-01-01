package com.hansholz.bestenotenapp.screens.grades.abitur

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.abitur_exam_requirement_language_science_or_computer
import bestenotenapp.composeapp.generated.resources.abitur_exam_requirement_science_or_language
import bestenotenapp.composeapp.generated.resources.abitur_group_arts
import bestenotenapp.composeapp.generated.resources.abitur_group_computer
import bestenotenapp.composeapp.generated.resources.abitur_group_german
import bestenotenapp.composeapp.generated.resources.abitur_group_history
import bestenotenapp.composeapp.generated.resources.abitur_group_language
import bestenotenapp.composeapp.generated.resources.abitur_group_math
import bestenotenapp.composeapp.generated.resources.abitur_group_other
import bestenotenapp.composeapp.generated.resources.abitur_group_religion
import bestenotenapp.composeapp.generated.resources.abitur_group_science
import bestenotenapp.composeapp.generated.resources.abitur_group_social
import bestenotenapp.composeapp.generated.resources.abitur_group_sport
import bestenotenapp.composeapp.generated.resources.abitur_note_core_subjects
import bestenotenapp.composeapp.generated.resources.abitur_note_project_work
import bestenotenapp.composeapp.generated.resources.abitur_note_vocational_courses
import bestenotenapp.composeapp.generated.resources.abitur_part_practical
import bestenotenapp.composeapp.generated.resources.abitur_part_practical_inline
import bestenotenapp.composeapp.generated.resources.abitur_part_speaking
import bestenotenapp.composeapp.generated.resources.abitur_part_speaking_inline
import bestenotenapp.composeapp.generated.resources.abitur_requirement_arts
import bestenotenapp.composeapp.generated.resources.abitur_requirement_geography_or_civics
import bestenotenapp.composeapp.generated.resources.abitur_requirement_history
import bestenotenapp.composeapp.generated.resources.abitur_requirement_history_or_civics
import bestenotenapp.composeapp.generated.resources.abitur_requirement_language
import bestenotenapp.composeapp.generated.resources.abitur_requirement_religion
import bestenotenapp.composeapp.generated.resources.abitur_requirement_science
import bestenotenapp.composeapp.generated.resources.abitur_requirement_two_sciences
import bestenotenapp.composeapp.generated.resources.abitur_rule_set_gymnasium
import bestenotenapp.composeapp.generated.resources.abitur_rule_set_vocational
import bestenotenapp.composeapp.generated.resources.state_baden_wuerttemberg
import bestenotenapp.composeapp.generated.resources.state_bavaria
import bestenotenapp.composeapp.generated.resources.state_berlin
import bestenotenapp.composeapp.generated.resources.state_brandenburg
import bestenotenapp.composeapp.generated.resources.state_bremen
import bestenotenapp.composeapp.generated.resources.state_hamburg
import bestenotenapp.composeapp.generated.resources.state_hesse
import bestenotenapp.composeapp.generated.resources.state_lower_saxony
import bestenotenapp.composeapp.generated.resources.state_mecklenburg_western_pomerania
import bestenotenapp.composeapp.generated.resources.state_north_rhine_westphalia
import bestenotenapp.composeapp.generated.resources.state_rhineland_palatinate
import bestenotenapp.composeapp.generated.resources.state_saarland
import bestenotenapp.composeapp.generated.resources.state_saxony
import bestenotenapp.composeapp.generated.resources.state_saxony_anhalt
import bestenotenapp.composeapp.generated.resources.state_schleswig_holstein
import bestenotenapp.composeapp.generated.resources.state_thuringia
import com.hansholz.bestenotenapp.api.models.School
import com.hansholz.bestenotenapp.utils.LocalizedText
import com.hansholz.bestenotenapp.utils.localizedText
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource

@Serializable
enum class SubjectGroup(
    val label: StringResource,
) {
    GERMAN(Res.string.abitur_group_german),
    MATH(Res.string.abitur_group_math),
    LANGUAGE(Res.string.abitur_group_language),
    SCIENCE(Res.string.abitur_group_science),
    HISTORY(Res.string.abitur_group_history),
    SOCIAL(Res.string.abitur_group_social),
    ARTS(Res.string.abitur_group_arts),
    RELIGION(Res.string.abitur_group_religion),
    SPORT(Res.string.abitur_group_sport),
    COMPUTER(Res.string.abitur_group_computer),
    OTHER(Res.string.abitur_group_other),
}

enum class AbiExamPart(
    val label: StringResource,
    val inlineLabel: StringResource,
) {
    SPEAKING(Res.string.abitur_part_speaking, Res.string.abitur_part_speaking_inline),
    PRACTICAL(Res.string.abitur_part_practical, Res.string.abitur_part_practical_inline),
}

data class AbiRequirement(
    val label: StringResource,
    val groups: Set<SubjectGroup>,
    val courses: Int,
    val subjects: Int = 1,
)

data class AbiRuleSet(
    val id: String,
    val name: LocalizedText,
    val exact: Boolean = false,
    val note: StringResource? = null,
    val qStartGrade: Int = 11,
    val qStartHalf: Int = 0,
    val thirteenYearTypes: List<String> = emptyList(),
    val lkCount: Int = 2,
    val courses: Int = 40,
    val minCourses: Int = courses,
    val doubledLks: Int = lkCount,
    val lkDoubleOptional: Boolean = false,
    val lkDoubledSlots: Int = 4,
    val maxUnder: (Int) -> Int = { 8 },
    val maxUnderLk: Int? = null,
    val maxUnderGk: Int? = null,
    val averageOfFive: Boolean = false,
    val underWeighted: Boolean = false,
    val zeroInAnyCourse: Boolean = false,
    val examCount: Int = 5,
    val writtenExams: Int = 3,
    val examRequirements: List<Pair<StringResource, Set<SubjectGroup>>> = emptyList(),
    val religionCoversSocial: Boolean = true,
    val sportExam: Boolean = true,
    val religionExam: Boolean = true,
    val fifthOptional: Boolean = false,
    val fifthOnlyBell: Boolean = false,
    val minGoodExams: (Int) -> Int = { if (it == 4) 2 else 3 },
    val goodExamsLk: Int = 1,
    val bellPaperShare: Float? = 1 / 3f,
    val requirements: List<AbiRequirement> = emptyList(),
    val oneFromEachSubject: Boolean = false,
    val p3Groups: Set<SubjectGroup>? = null,
    val p3OnlyPhysics: Boolean = false,
    val examPart: (AbiSubject, Boolean) -> Pair<AbiExamPart, Float>? = { _, _ -> null },
) {
    fun usesBell(config: AbiConfig) = config.bell && bellPaperShare != null

    fun examSubjectCount(config: AbiConfig) = if (fifthOnlyBell || usesBell(config)) 4 else examCount

    fun allowsExam(subject: AbiSubject) = (sportExam || subject.group != SubjectGroup.SPORT) && (religionExam || subject.group != SubjectGroup.RELIGION)

    fun allowsThirdExam(subject: AbiSubject) =
        p3Groups?.contains(subject.group) != false && (!p3OnlyPhysics || subject.group != SubjectGroup.SCIENCE || subject.name.startsWith("Physik"))
}

private val AbiSubject.isModernLanguage get() = group == SubjectGroup.LANGUAGE && listOf("latein", "griech").none { name.lowercase().startsWith(it) }

val abiRuleSetIds = listOf("SN", "SN_BG", "BW", "BY", "BE", "BB", "HB", "HH", "HE", "MV", "NI", "NW", "RP", "SL", "ST", "SH", "TH")

fun defaultAbiRuleSetId(school: School?): String =
    when (school?.state) {
        "Sachsen" -> if (school.type.orEmpty().contains("beruf", ignoreCase = true)) "SN_BG" else "SN"
        "Baden-Württemberg" -> "BW"
        "Bayern" -> "BY"
        "Berlin" -> "BE"
        "Brandenburg" -> "BB"
        "Bremen" -> "HB"
        "Hamburg" -> "HH"
        "Hessen" -> "HE"
        "Mecklenburg-Vorpommern" -> "MV"
        "Niedersachsen" -> "NI"
        "Nordrhein-Westfalen" -> "NW"
        "Rheinland-Pfalz" -> "RP"
        "Saarland" -> "SL"
        "Sachsen-Anhalt" -> "ST"
        "Schleswig-Holstein" -> "SH"
        "Thüringen" -> "TH"
        else -> "SN"
    }

fun abiRuleSet(
    id: String,
    abiYear: Int,
): AbiRuleSet =
    when (id) {
        "SN_BG" -> {
            AbiRuleSet(
                id = id,
                name = localizedText(Res.string.abitur_rule_set_vocational, Res.string.state_saxony),
                note = Res.string.abitur_note_vocational_courses,
                qStartGrade = 12,
                courses = 36,
                underWeighted = true,
                zeroInAnyCourse = true,
                bellPaperShare = 2 / 3f,
                requirements =
                    listOf(
                        AbiRequirement(Res.string.abitur_requirement_history_or_civics, setOf(SubjectGroup.HISTORY), 2),
                        AbiRequirement(Res.string.abitur_requirement_science, setOf(SubjectGroup.SCIENCE), 2),
                        AbiRequirement(Res.string.abitur_requirement_religion, setOf(SubjectGroup.RELIGION), 2),
                    ),
                oneFromEachSubject = true,
                religionCoversSocial = false,
                sportExam = false,
                religionExam = false,
                p3Groups = setOf(SubjectGroup.GERMAN, SubjectGroup.MATH, SubjectGroup.SCIENCE),
                p3OnlyPhysics = true,
            )
        }

        "BW" -> {
            AbiRuleSet(
                id = id,
                name = localizedText(Res.string.state_baden_wuerttemberg),
                thirteenYearTypes = listOf("gemeinschaftsschul", "beruf"),
                lkCount = 3,
                doubledLks = 2,
                maxUnderLk = 3,
                goodExamsLk = 2,
                bellPaperShare = 1 / 2f,
                examRequirements = germanAndMath,
                examPart = { subject, _ ->
                    when {
                        subject.isModernLanguage -> AbiExamPart.SPEAKING to 0.25f
                        subject.group == SubjectGroup.SPORT || subject.name.startsWith("Musik") || subject.name.contains("Kunst") -> AbiExamPart.PRACTICAL to 0.5f
                        else -> null
                    }
                },
            )
        }

        "BY" -> {
            AbiRuleSet(
                id = id,
                name = localizedText(Res.string.state_bavaria),
                qStartGrade = 12,
                lkCount = 3,
                doubledLks = 0,
                examRequirements = germanAndMath + (Res.string.abitur_exam_requirement_science_or_language to setOf(SubjectGroup.SCIENCE, SubjectGroup.LANGUAGE)),
                sportExam = false,
                bellPaperShare = null,
            )
        }

        "BE" -> {
            AbiRuleSet(
                id,
                localizedText(Res.string.state_berlin),
                thirteenYearTypes = listOf("sekundarschul", "gemeinschaftsschul", "beruf", "oberstufenzentr"),
                courses = 32,
                maxUnder = { 6 },
                maxUnderLk = 2,
                maxUnderGk = 4,
                averageOfFive = true,
                minGoodExams = { 2 },
                religionCoversSocial = false,
            )
        }

        "BB" -> {
            AbiRuleSet(
                id,
                localizedText(Res.string.state_brandenburg),
                thirteenYearTypes = listOf("gesamtschul", "beruf", "oberstufenzentr"),
                courses = if (abiYear <= 2027) 38 else 36,
                maxUnder = { 7 },
                maxUnderLk = 3,
                maxUnderGk = 4,
                fifthOptional = true,
                fifthOnlyBell = true,
                minGoodExams = { 3 },
                goodExamsLk = 0,
                bellPaperShare = 1 / 2f,
                religionCoversSocial = false,
            )
        }

        "HB" -> {
            AbiRuleSet(
                id,
                localizedText(Res.string.state_bremen),
                note = Res.string.abitur_note_project_work,
                thirteenYearTypes = listOf("oberschul", "beruf"),
                courses = 32,
                lkDoubledSlots = 3,
                maxUnder = { 6 },
                maxUnderLk = 2,
                examCount = 4,
            )
        }

        "HH" -> {
            AbiRuleSet(
                id,
                localizedText(Res.string.state_hamburg),
                thirteenYearTypes = listOf("stadtteilschul", "beruf"),
                courses = 40,
                minCourses = 32,
                maxUnder = { it / 5 },
                fifthOptional = true,
                fifthOnlyBell = true,
                minGoodExams = { 2 },
            )
        }

        "HE" -> {
            AbiRuleSet(
                id = id,
                name = localizedText(Res.string.state_hesse),
                qStartGrade = 12,
                courses = 32,
                maxUnder = { 6 },
                maxUnderLk = 2,
                examRequirements =
                    germanAndMath + (Res.string.abitur_exam_requirement_language_science_or_computer to setOf(SubjectGroup.LANGUAGE, SubjectGroup.SCIENCE, SubjectGroup.COMPUTER)),
            )
        }

        "MV" -> {
            AbiRuleSet(
                id,
                localizedText(Res.string.state_mecklenburg_western_pomerania),
                thirteenYearTypes = listOf("beruf", "fachgymnasi", "abendgymnasi"),
                courses = 36,
                maxUnder = { 7 },
                examRequirements =
                    germanAndMath + (Res.string.abitur_exam_requirement_language_science_or_computer to setOf(SubjectGroup.LANGUAGE, SubjectGroup.SCIENCE, SubjectGroup.COMPUTER)),
                sportExam = false,
            )
        }

        "NI" -> {
            AbiRuleSet(
                id,
                localizedText(Res.string.state_lower_saxony),
                qStartGrade = 12,
                lkCount = 3,
                doubledLks = 2,
                courses = 36,
                minCourses = 32,
                maxUnder = { if (it >= 35) 7 else 6 },
                writtenExams = 4,
                goodExamsLk = 0,
            )
        }

        "NW" -> {
            AbiRuleSet(
                id,
                localizedText(Res.string.state_north_rhine_westphalia),
                qStartGrade = 12,
                courses = 40,
                minCourses = 35,
                maxUnder = { if (it >= 38) 8 else 7 },
                maxUnderLk = 3,
                examCount = 4,
            )
        }

        "RP" -> {
            AbiRuleSet(
                id,
                localizedText(Res.string.state_rhineland_palatinate),
                qStartHalf = 1,
                lkCount = 3,
                doubledLks = 2,
                courses = 36,
                maxUnder = { 7 },
                sportExam = false,
                fifthOptional = true,
                goodExamsLk = 0,
            )
        }

        "SL" -> {
            AbiRuleSet(
                id,
                localizedText(Res.string.state_saarland),
                note = Res.string.abitur_note_core_subjects,
                thirteenYearTypes = listOf("gemeinschaftsschul", "beruf"),
                doubledLks = 0,
                writtenExams = 4,
                religionCoversSocial = false,
            )
        }

        "ST" -> {
            AbiRuleSet(
                id,
                localizedText(Res.string.state_saxony_anhalt),
                thirteenYearTypes = listOf("integrierte gesamtschul", "beruf", "fachgymnasi"),
                courses = 40,
                minCourses = 36,
                lkDoubleOptional = true,
                maxUnder = { it / 5 },
                writtenExams = 4,
                bellPaperShare = 2 / 3f,
            )
        }

        "SH" -> {
            AbiRuleSet(
                id = id,
                name = localizedText(Res.string.state_schleswig_holstein),
                qStartGrade = 12,
                lkCount = if (abiYear <= 2026) 3 else 2,
                doubledLks = if (abiYear <= 2026) 0 else 2,
                courses = 36,
                maxUnder = { 7 },
                fifthOptional = true,
                goodExamsLk = 0,
                examPart = { subject, _ -> (AbiExamPart.SPEAKING to 0.25f).takeIf { subject.isModernLanguage } },
            )
        }

        "TH" -> {
            AbiRuleSet(
                id,
                localizedText(Res.string.state_thuringia),
                thirteenYearTypes = listOf("gesamtschul", "beruf"),
                lkCount = 3,
                doubledLks = 0,
                courses = if (abiYear <= 2026) 40 else 36,
                maxUnder = { if (abiYear <= 2026) 8 else 7 },
                sportExam = false,
            )
        }

        else -> {
            AbiRuleSet(
                id = "SN",
                name = localizedText(Res.string.abitur_rule_set_gymnasium, Res.string.state_saxony),
                exact = true,
                maxUnderLk = 4,
                zeroInAnyCourse = true,
                requirements =
                    listOf(
                        AbiRequirement(Res.string.abitur_requirement_language, setOf(SubjectGroup.LANGUAGE), 4),
                        AbiRequirement(Res.string.abitur_requirement_arts, setOf(SubjectGroup.ARTS), 2),
                        AbiRequirement(Res.string.abitur_requirement_history, setOf(SubjectGroup.HISTORY), 4),
                        AbiRequirement(Res.string.abitur_requirement_two_sciences, setOf(SubjectGroup.SCIENCE), 4, subjects = 2),
                        AbiRequirement(Res.string.abitur_requirement_geography_or_civics, setOf(SubjectGroup.SOCIAL), 2),
                        AbiRequirement(Res.string.abitur_requirement_religion, setOf(SubjectGroup.RELIGION), 2),
                    ),
                oneFromEachSubject = true,
                examRequirements = germanAndMath + (Res.string.abitur_exam_requirement_science_or_language to setOf(SubjectGroup.SCIENCE, SubjectGroup.LANGUAGE)),
                religionCoversSocial = false,
                sportExam = false,
                p3Groups = setOf(SubjectGroup.GERMAN, SubjectGroup.MATH, SubjectGroup.HISTORY, SubjectGroup.SOCIAL, SubjectGroup.SCIENCE),
                examPart = { subject, lk ->
                    when {
                        !lk -> null
                        subject.group == SubjectGroup.SPORT || subject.name.startsWith("Musik") -> AbiExamPart.PRACTICAL to 0.5f
                        subject.isModernLanguage -> AbiExamPart.SPEAKING to 0.2f
                        else -> null
                    }
                },
            )
        }
    }

private val germanAndMath = listOf(Res.string.abitur_group_german to setOf(SubjectGroup.GERMAN), Res.string.abitur_group_math to setOf(SubjectGroup.MATH))

fun subjectGroup(
    localId: String?,
    name: String?,
): SubjectGroup {
    val n = name.orEmpty().lowercase()
    val code = localId.orEmpty().filter(Char::isLetter).lowercase()
    return when {
        n.startsWith("deutsch") || code == "de" -> SubjectGroup.GERMAN

        n.startsWith("mathe") || code == "ma" -> SubjectGroup.MATH

        listOf("englisch", "französisch", "latein", "russisch", "spanisch", "italienisch", "polnisch", "tschechisch", "griechisch", "chinesisch", "japanisch", "sorbisch")
            .any { n.startsWith(it) } || code in setOf("en", "fr", "fra", "la", "lat", "ru", "spa", "it", "pl", "po", "tsc", "grie", "chi", "so") -> SubjectGroup.LANGUAGE

        listOf("bio", "chemie", "physik").any { n.startsWith(it) } || code in setOf("bi", "bio", "ch", "ph") -> SubjectGroup.SCIENCE

        n.startsWith("geschichte") || code in setOf("ge", "gesch") -> SubjectGroup.HISTORY

        listOf("geogra", "erdkunde", "gemeinschaftskunde", "politik", "sozialkunde", "sozialwissenschaft", "wirtschaft", "grw").any { n.contains(it) } ||
            code in setOf("geo", "ek", "grw", "gk", "pw", "pol", "sk", "sw", "wi", "wr") -> SubjectGroup.SOCIAL

        listOf("kunst", "bildende kunst", "musik", "darstellendes").any { n.startsWith(it) } || code in setOf("ku", "mu", "ds") -> SubjectGroup.ARTS

        listOf("religion", "ethik").any { n.contains(it) } || code in setOf("re", "rel", "rev", "rek", "eth", "et", "er", "kr") -> SubjectGroup.RELIGION

        n.startsWith("sport") || code in setOf("spo", "sp") -> SubjectGroup.SPORT

        n.startsWith("informatik") || code in setOf("inf", "if") -> SubjectGroup.COMPUTER

        else -> SubjectGroup.OTHER
    }
}
