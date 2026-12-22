package com.hansholz.bestenotenapp.screens.grades.abitur

import com.hansholz.bestenotenapp.api.models.School
import kotlinx.serialization.Serializable

@Serializable
enum class SubjectGroup(
    val label: String,
) {
    GERMAN("Deutsch"),
    MATH("Mathematik"),
    LANGUAGE("Fremdsprache"),
    SCIENCE("Naturwissenschaft"),
    HISTORY("Geschichte"),
    SOCIAL("Gesellschaftswissenschaft"),
    ARTS("Kunst/Musik"),
    RELIGION("Religion/Ethik"),
    SPORT("Sport"),
    COMPUTER("Informatik"),
    OTHER("Sonstiges"),
}

data class AbiRequirement(
    val label: String,
    val groups: Set<SubjectGroup>,
    val courses: Int,
    val subjects: Int = 1,
)

data class AbiRuleSet(
    val id: String,
    val name: String,
    val exact: Boolean = false,
    val qStartGrade: Int = 11,
    val lkCount: Int = 2,
    val courses: Int = 40,
    val minCourses: Int = courses,
    val doubledLks: Int = lkCount,
    val lkDoubleOptional: Boolean = false,
    val lkDoubledSlots: Int = 4,
    val maxUnder: (Int) -> Int = { 8 },
    val maxUnderLk: Int? = null,
    val underWeighted: Boolean = false,
    val zeroInAnyCourse: Boolean = false,
    val examCount: Int = 5,
    val writtenExams: Int = 3,
    val examRequirements: List<Pair<String, Set<SubjectGroup>>> = emptyList(),
    val religionCoversSocial: Boolean = true,
    val sportExam: Boolean = true,
    val fifthOptional: Boolean = false,
    val minGoodExams: Int = 3,
    val goodExamsLk: Int = 1,
    val bellWrittenDouble: Boolean = false,
    val requirements: List<AbiRequirement> = emptyList(),
    val oneFromEachSubject: Boolean = false,
    val p3Groups: Set<SubjectGroup>? = null,
    val examPart: (AbiSubject, Boolean) -> Pair<String, Float>? = { _, _ -> null },
)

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
                name = "Sachsen (Berufliches Gymnasium)",
                qStartGrade = 12,
                courses = 36,
                underWeighted = true,
                zeroInAnyCourse = true,
                bellWrittenDouble = true,
                requirements =
                    listOf(
                        AbiRequirement("Geschichte/Gemeinschaftskunde", setOf(SubjectGroup.HISTORY), 2),
                        AbiRequirement("Naturwissenschaft", setOf(SubjectGroup.SCIENCE), 2),
                        AbiRequirement("Religion oder Ethik", setOf(SubjectGroup.RELIGION), 2),
                    ),
                oneFromEachSubject = true,
                religionCoversSocial = false,
                sportExam = false,
                p3Groups = setOf(SubjectGroup.GERMAN, SubjectGroup.MATH, SubjectGroup.SCIENCE),
            )
        }

        "BW" -> {
            AbiRuleSet(id, "Baden-Württemberg", lkCount = 3, doubledLks = 2, maxUnderLk = 3, goodExamsLk = 2, examRequirements = germanAndMath)
        }

        "BY" -> {
            AbiRuleSet(
                id = id,
                name = "Bayern",
                qStartGrade = 12,
                lkCount = 3,
                doubledLks = 0,
                examRequirements = germanAndMath,
                examPart = { subject, _ -> ("Sprechprüfung" to 0.2f).takeIf { abiYear >= 2026 && subject.isModernLanguage } },
            )
        }

        "BE" -> {
            AbiRuleSet(id, "Berlin", courses = 32, maxUnder = { 6 }, maxUnderLk = 2, minGoodExams = 2, religionCoversSocial = false)
        }

        "BB" -> {
            AbiRuleSet(id, "Brandenburg", courses = if (abiYear <= 2027) 38 else 36, maxUnder = { 7 }, maxUnderLk = 3, fifthOptional = true, religionCoversSocial = false)
        }

        "HB" -> {
            AbiRuleSet(id, "Bremen", courses = 32, lkDoubledSlots = 3, maxUnder = { 6 }, maxUnderLk = 2, examCount = 4)
        }

        "HH" -> {
            AbiRuleSet(id, "Hamburg", courses = 40, minCourses = 32, maxUnder = { it / 5 }, fifthOptional = true)
        }

        "HE" -> {
            AbiRuleSet(
                id = id,
                name = "Hessen",
                qStartGrade = 12,
                courses = 32,
                maxUnder = { 6 },
                maxUnderLk = 2,
                examRequirements = germanAndMath + ("Fremdsprache, Naturwissenschaft oder Informatik" to setOf(SubjectGroup.LANGUAGE, SubjectGroup.SCIENCE, SubjectGroup.COMPUTER)),
            )
        }

        "MV" -> {
            AbiRuleSet(id, "Mecklenburg-Vorpommern", courses = 36, maxUnder = { 7 }, examRequirements = germanAndMath, sportExam = false)
        }

        "NI" -> {
            AbiRuleSet(id, "Niedersachsen", qStartGrade = 12, lkCount = 3, doubledLks = 2, courses = 36, minCourses = 32, maxUnder = { if (it >= 35) 7 else 6 }, writtenExams = 4)
        }

        "NW" -> {
            AbiRuleSet(id, "Nordrhein-Westfalen", qStartGrade = 12, courses = 40, minCourses = 35, maxUnder = { if (it >= 38) 8 else 7 }, maxUnderLk = 3, examCount = 4)
        }

        "RP" -> {
            AbiRuleSet(id, "Rheinland-Pfalz", qStartGrade = 12, lkCount = 3, doubledLks = 2, courses = 36, maxUnder = { 7 }, fifthOptional = true)
        }

        "SL" -> {
            AbiRuleSet(id, "Saarland", doubledLks = 0, writtenExams = 4, religionCoversSocial = false)
        }

        "ST" -> {
            AbiRuleSet(id, "Sachsen-Anhalt", courses = 40, minCourses = 36, lkDoubleOptional = true, maxUnder = { it / 5 }, writtenExams = 4)
        }

        "SH" -> {
            AbiRuleSet(
                id = id,
                name = "Schleswig-Holstein",
                qStartGrade = 12,
                lkCount = if (abiYear <= 2026) 3 else 2,
                doubledLks = if (abiYear <= 2026) 0 else 2,
                courses = 36,
                maxUnder = { 7 },
                fifthOptional = true,
                examPart = { subject, _ -> ("Sprechprüfung" to 0.25f).takeIf { subject.isModernLanguage } },
            )
        }

        "TH" -> {
            AbiRuleSet(id, "Thüringen", lkCount = 3, doubledLks = 0, courses = if (abiYear <= 2026) 40 else 36, maxUnder = { if (abiYear <= 2026) 8 else 7 }, sportExam = false)
        }

        else -> {
            AbiRuleSet(
                id = "SN",
                name = "Sachsen (Gymnasium)",
                exact = true,
                maxUnderLk = 4,
                zeroInAnyCourse = true,
                requirements =
                    listOf(
                        AbiRequirement("Fremdsprache", setOf(SubjectGroup.LANGUAGE), 4),
                        AbiRequirement("Kunst oder Musik", setOf(SubjectGroup.ARTS), 2),
                        AbiRequirement("Geschichte", setOf(SubjectGroup.HISTORY), 4),
                        AbiRequirement("in jeder von zwei Naturwissenschaften", setOf(SubjectGroup.SCIENCE), 4, subjects = 2),
                        AbiRequirement("Geographie oder GRW", setOf(SubjectGroup.SOCIAL), 2),
                        AbiRequirement("Religion oder Ethik", setOf(SubjectGroup.RELIGION), 2),
                    ),
                oneFromEachSubject = true,
                examRequirements = germanAndMath + ("Naturwissenschaft oder Fremdsprache" to setOf(SubjectGroup.SCIENCE, SubjectGroup.LANGUAGE)),
                religionCoversSocial = false,
                sportExam = false,
                p3Groups = setOf(SubjectGroup.GERMAN, SubjectGroup.MATH, SubjectGroup.HISTORY, SubjectGroup.SOCIAL, SubjectGroup.SCIENCE),
                examPart = { subject, lk ->
                    when {
                        !lk -> null
                        subject.group == SubjectGroup.SPORT || subject.name.startsWith("Musik") -> "Praxisteil" to 0.5f
                        subject.isModernLanguage -> "Sprechprüfung" to 0.2f
                        else -> null
                    }
                },
            )
        }
    }

private val germanAndMath = listOf("Deutsch" to setOf(SubjectGroup.GERMAN), "Mathematik" to setOf(SubjectGroup.MATH))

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

        listOf("kunst", "musik", "darstellendes").any { n.startsWith(it) } || code in setOf("ku", "mu", "ds") -> SubjectGroup.ARTS

        listOf("religion", "ethik").any { n.contains(it) } || code in setOf("re", "rel", "rev", "rek", "eth", "et", "er", "kr") -> SubjectGroup.RELIGION

        n.startsWith("sport") || code in setOf("spo", "sp") -> SubjectGroup.SPORT

        n.startsWith("informatik") || code in setOf("inf", "if") -> SubjectGroup.COMPUTER

        else -> SubjectGroup.OTHER
    }
}
