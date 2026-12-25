package com.hansholz.bestenotenapp.screens.home.greetings

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.greeting_and
import bestenotenapp.composeapp.generated.resources.greeting_class_test
import bestenotenapp.composeapp.generated.resources.greeting_date
import bestenotenapp.composeapp.generated.resources.greeting_exam
import bestenotenapp.composeapp.generated.resources.greeting_holiday_names
import bestenotenapp.composeapp.generated.resources.greeting_month_names
import bestenotenapp.composeapp.generated.resources.greeting_offline
import bestenotenapp.composeapp.generated.resources.greeting_thousands_separator
import bestenotenapp.composeapp.generated.resources.home_holidays_autumn
import bestenotenapp.composeapp.generated.resources.home_holidays_christmas
import bestenotenapp.composeapp.generated.resources.home_holidays_easter
import bestenotenapp.composeapp.generated.resources.home_holidays_pentecost
import bestenotenapp.composeapp.generated.resources.home_holidays_summer
import bestenotenapp.composeapp.generated.resources.home_holidays_winter
import com.hansholz.bestenotenapp.api.models.GradeCollection
import com.hansholz.bestenotenapp.homework.HomeworkEntry
import com.hansholz.bestenotenapp.main.ViewModel
import com.hansholz.bestenotenapp.screens.grades.GradeAverageCalculator
import com.hansholz.bestenotenapp.screens.grades.abitur.AbiEvaluation
import com.hansholz.bestenotenapp.screens.grades.halfYearsByYear
import com.hansholz.bestenotenapp.utils.LocalizedFormats
import com.hansholz.bestenotenapp.utils.SecondaryStage
import com.hansholz.bestenotenapp.utils.SimpleTime
import com.hansholz.bestenotenapp.utils.currentTimeZone
import com.hansholz.bestenotenapp.utils.gradeScale
import com.hansholz.bestenotenapp.utils.holidays
import com.hansholz.bestenotenapp.utils.isWeekend
import com.hansholz.bestenotenapp.utils.loadLocalizedFormats
import com.hansholz.bestenotenapp.utils.parseDateOrNull
import com.hansholz.bestenotenapp.utils.parseGradeValue
import com.hansholz.bestenotenapp.utils.roundToDecimals
import com.hansholz.bestenotenapp.utils.secondaryStage
import com.hansholz.bestenotenapp.utils.shortSubjectName
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringArrayResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getStringArray
import kotlin.random.Random

const val URGENT_GREETING_WEIGHT = 1000

data class Greeting(
    val texts: StringArrayResource,
    val weight: Int,
    val values: Map<String, String?>,
    val id: String,
)

data class GreetingLine(
    val key: String,
    val id: String,
    val text: String,
) {
    val isHello = key.startsWith("greeting_hello")
}

data class GreetingGrade(
    val id: Int,
    val date: LocalDate,
    val value: Float,
    val subject: String,
    val stage: SecondaryStage,
    val yearId: Int,
    val half: Int,
    val collection: GradeCollection,
) {
    val isExam = listOf("klassenarbeit", "klausur").any { collection.type.contains(it, ignoreCase = true) } || collection.type.trim().uppercase() in listOf("KA", "KL", "K")
    val isOral = listOf("mündl", "mdl", "vortrag", "referat").any { collection.type.contains(it, ignoreCase = true) }
    val isShortTest =
        !isExam && !isOral &&
            (listOf("test", "kurz", "leistungskontrolle").any { collection.type.contains(it, ignoreCase = true) } || collection.type.trim().uppercase() in listOf("LK", "KK", "TE"))
}

@Serializable
data class GreetingHistory(
    val studentId: String? = null,
    val recent: List<String> = emptyList(),
    val gradeIds: Set<Int>? = null,
    val abiTotals: Map<String, Int> = emptyMap(),
    val announcedStart: String? = null,
)

data class GreetingStrings(
    val formats: LocalizedFormats,
    val months: List<String>,
    val date: String,
    val and: String,
    val thousandsSeparator: String,
    val classTest: String,
    val exam: String,
    val holidays: Map<StringResource, String>,
)

suspend fun loadGreetingStrings() =
    GreetingStrings(
        formats = loadLocalizedFormats(),
        months = getStringArray(Res.array.greeting_month_names),
        date = getString(Res.string.greeting_date),
        and = getString(Res.string.greeting_and),
        thousandsSeparator = getString(Res.string.greeting_thousands_separator),
        classTest = getString(Res.string.greeting_class_test),
        exam = getString(Res.string.greeting_exam),
        holidays =
            listOf(
                Res.string.home_holidays_summer,
                Res.string.home_holidays_easter,
                Res.string.home_holidays_pentecost,
                Res.string.home_holidays_autumn,
                Res.string.home_holidays_christmas,
                Res.string.home_holidays_winter,
            ).zip(getStringArray(Res.array.greeting_holiday_names)).toMap(),
    )

class GreetingContext(
    val viewModel: ViewModel,
    val now: LocalDateTime,
    val history: GreetingHistory,
    knownGradeIds: Set<Int>?,
    val homework: List<HomeworkEntry>,
    noSchoolDates: List<LocalDate>?,
    val abi: AbiEvaluation?,
    val gradeWeightings: GradeAverageCalculator.GradeWeightingStore,
    val roundHalfYears: Boolean,
    val showOnlyRelevantData: Boolean,
    val name: String?,
    private val strings: GreetingStrings,
) {
    val today = now.date
    val time = SimpleTime(now.hour, now.minute)
    private val user = viewModel.user.value ?: viewModel.cachedUser.value
    val year = user?.year
    val stage = viewModel.level.value?.secondaryStage()
    val isSekTwo = stage == SecondaryStage.TWO
    val step = if (isSekTwo) 1f else 0.3f
    val good = if (isSekTwo) 7f else 3f
    val exam = if (isSekTwo) strings.exam else strings.classTest
    val holidayNames = strings.holidays
    val state = user?.school?.state
    val yearStart = parseDateOrNull(year?.from)
    val yearEnd = parseDateOrNull(year?.to)
    val freeDates = noSchoolDates?.filter { yearStart != null && yearEnd != null && it in yearStart..yearEnd }?.takeIf { it.isNotEmpty() }
    val holidays = freeDates?.let(::holidays).orEmpty()
    val summerHolidays = holidays.lastOrNull()?.takeIf { it.name == Res.string.home_holidays_summer && it.from > yearStart!! }

    val monday = today.minus(today.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
    val monthStart = LocalDate(today.year, today.month, 1)
    val week = List(5) { schoolDay(monday.plus(it, DateTimeUnit.DAY)) }
    val nextWeek = List(5) { schoolDay(monday.plus(it + 7, DateTimeUnit.DAY)) }
    val day = week.getOrNull(today.dayOfWeek.isoDayNumber - 1)
    val tomorrow = if (today.dayOfWeek == DayOfWeek.SUNDAY) nextWeek.first() else week.getOrNull(today.dayOfWeek.isoDayNumber)
    val isSchoolOver = if (day == null) now.hour >= 14 else day.end == null || time >= day.end

    val halfYearsByYear = halfYearsByYear(viewModel)
    val halfYears = (halfYearsByYear[year?.id] ?: viewModel.intervals.filter { it.yearId == year?.id }.sortedBy { it.from }).takeIf { it.size == 2 }.orEmpty()
    val currentHalf = halfYears.indexOfLast { it.from.take(10) <= today.toString() }
    val isReportDay = viewModel.intervals.any { it.certificateDate?.take(10) == today.toString() }

    val grades =
        viewModel.gradeCollections
            .distinctBy { it.id }
            .mapNotNull { collection ->
                val level = viewModel.levelFor(collection) ?: return@mapNotNull null
                val grade = collection.grades?.firstOrNull() ?: return@mapNotNull null
                GreetingGrade(
                    id = grade.id,
                    date = parseDateOrNull(collection.givenAt)?.takeIf { it <= today } ?: return@mapNotNull null,
                    value = parseGradeValue(grade.value)?.takeIf { level.gradeScale()?.contains(it) == true } ?: return@mapNotNull null,
                    subject = shortSubjectName(collection.subject ?: return@mapNotNull null),
                    stage = level.secondaryStage() ?: return@mapNotNull null,
                    yearId = collection.interval?.yearId ?: return@mapNotNull null,
                    half =
                        halfYears.indexOfFirst { it.id == collection.intervalId }.takeIf { it >= 0 }
                            ?: halfYears.indexOfLast { it.from.take(10) <= collection.givenAt.take(10) },
                    collection = collection,
                )
            }.sortedBy { it.date }
    val yearGrades = grades.filter { it.yearId == year?.id && it.stage == stage }
    val newGrades =
        listOfNotNull(history.gradeIds, knownGradeIds)
            .map { ids -> yearGrades.filter { it.id !in ids } }
            .find { it.isNotEmpty() }
            .orEmpty()

    fun weekday(day: DayOfWeek) = strings.formats.weekday(day)

    fun weekday(date: LocalDate) = strings.formats.weekday(date.dayOfWeek)

    fun month(date: LocalDate) = strings.months[date.month.number - 1]

    fun date(date: LocalDate) = strings.date.replace($$"%1$d", date.day.toString()).replace($$"%2$s", month(date))

    fun decimal(
        value: Float,
        decimals: Int = 1,
    ) = strings.formats.decimal(value.roundToDecimals(decimals).toString().let { it.padEnd(it.indexOf('.') + 1 + decimals, '0') })

    fun hoursUntil(moment: LocalDateTime) =
        (moment.toInstant(currentTimeZone, TransitionHandler.USE_OFFSET_BEFORE) - now.toInstant(currentTimeZone, TransitionHandler.USE_OFFSET_BEFORE)).inWholeHours.toInt()

    fun grade(value: Float) = if (value % 1f == 0f) value.toInt().toString() else strings.formats.decimal(value)

    fun number(value: Int) =
        value
            .toString()
            .reversed()
            .chunked(3)
            .joinToString(strings.thousandsSeparator)
            .reversed()

    fun list(items: List<String>) = if (items.size < 2) items.joinToString() else "${items.dropLast(1).joinToString()} ${strings.and} ${items.last()}"
}

fun GreetingContext.greetings(): List<Greeting> =
    buildList {
        if (viewModel.isUsingOfflineCache.value) {
            add(Res.array.greeting_offline, 1)
            return@buildList
        }
        addSafely { dayGreetings() }
        if (viewModel.user.value
                ?.config
                ?.yearId != null
        ) {
            return@buildList
        }
        val timetable = if (today.isWeekend()) nextWeek else week
        val timetableSubjects = if (timetable.any { it?.start == null || it.hasCancellations }) emptyList() else timetable.flatMap { it!!.subjects }.distinct()
        addSafely { gradeGreetings(timetableSubjects) }
        addSafely { earlierGradeGreetings() }
        addSafely { yearGreetings() }
        addSafely { abiGreetings() }
    }

fun GreetingContext.line(
    greeting: Greeting,
    texts: List<String>,
    index: Int,
): GreetingLine? {
    val values = greeting.values + mapOf("name" to name, "time" to time.text(), "weekday" to weekday(today))
    val text = texts.getOrNull(index)?.takeIf { text -> placeholderRegex.findAll(text).all { values[it.groupValues[1]] != null } } ?: return null
    return GreetingLine("${greeting.texts.key}:$index", greeting.id, placeholderRegex.replace(text) { values[it.groupValues[1]].orEmpty() })
}

suspend fun GreetingContext.randomLine(
    greetings: List<Greeting>,
    excluded: List<String>,
): GreetingLine? {
    var topics = greetings.filter { it.weight > 0 }.groupBy { it.texts }.toList()
    while (topics.isNotEmpty()) {
        var random = Random.nextInt(topics.sumOf { [_, topic] -> topic.maxOf { it.weight } })
        val chosen =
            topics.first { [_, topic] ->
                random -= topic.maxOf { it.weight }
                random < 0
            }
        try {
            val texts = getStringArray(chosen.first)
            texts.indices
                .filter { "${chosen.first.key}:$it" !in excluded }
                .mapNotNull { index -> chosen.second.mapNotNull { line(it, texts, index) }.randomOrNull() }
                .randomOrNull()
                ?.let { return it }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            e.printStackTrace()
        }
        topics = topics - chosen
    }
    return null
}

fun MutableList<Greeting>.add(
    texts: StringArrayResource,
    weight: Int,
    vararg values: Pair<String, String?>,
    id: String = "",
) = add(Greeting(texts, weight, values.toMap(), id))

inline fun MutableList<Greeting>.addSafely(greetings: () -> List<Greeting>) = addAll(runCatching(greetings).onFailure { it.printStackTrace() }.getOrDefault(emptyList()))

fun flag(condition: Boolean) = "".takeIf { condition }

fun Int.from(minimum: Int) = takeIf { it >= minimum }?.toString()

fun SimpleTime.text() = "$hour:${minute.toString().padStart(2, '0')}"

private val placeholderRegex = Regex("\\{(\\w+)\\}")
