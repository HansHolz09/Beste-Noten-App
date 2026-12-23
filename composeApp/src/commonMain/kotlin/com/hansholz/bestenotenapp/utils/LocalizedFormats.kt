package com.hansholz.bestenotenapp.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.date_format
import bestenotenapp.composeapp.generated.resources.date_format_short
import bestenotenapp.composeapp.generated.resources.date_unknown
import bestenotenapp.composeapp.generated.resources.decimal_separator
import bestenotenapp.composeapp.generated.resources.language_tag
import bestenotenapp.composeapp.generated.resources.months_short
import bestenotenapp.composeapp.generated.resources.weekdays
import bestenotenapp.composeapp.generated.resources.weekdays_short
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getStringArray
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Immutable
data class LocalizedFormats(
    val languageTag: String,
    private val dateFormat: String,
    private val shortDateFormat: String,
    private val unknownDate: String,
    private val decimalSeparator: String,
    private val months: List<String>,
    private val weekdays: List<String>,
    private val shortWeekdays: List<String>,
) {
    fun date(date: LocalDate): String = dateFormat.fill(date)

    fun date(date: String?): String = parseDateOrNull(date)?.let(::date) ?: unknownDate

    fun shortDate(date: LocalDate): String = shortDateFormat.fill(date)

    fun weekday(day: DayOfWeek): String = weekdays.getOrElse(day.isoDayNumber - 1) { "" }

    fun shortWeekday(day: DayOfWeek): String = shortWeekdays.getOrElse(day.isoDayNumber - 1) { "" }

    fun decimal(number: Any): String = number.toString().replace(".", decimalSeparator)

    private fun String.fill(date: LocalDate): String =
        replace("%1\$d", date.day.toString())
            .replace("%2\$d", date.month.number.toString())
            .replace("%3\$s", months.getOrElse(date.month.number - 1) { "" })
            .replace("%4\$d", date.year.toString())
}

val LocalFormats = staticCompositionLocalOf<LocalizedFormats> { error("No LocalizedFormats provided") }

@Composable
fun rememberLocalizedFormats(): LocalizedFormats {
    val languageTag = stringResource(Res.string.language_tag)
    val dateFormat = stringResource(Res.string.date_format)
    val shortDateFormat = stringResource(Res.string.date_format_short)
    val unknownDate = stringResource(Res.string.date_unknown)
    val decimalSeparator = stringResource(Res.string.decimal_separator)
    val months = stringArrayResource(Res.array.months_short)
    val weekdays = stringArrayResource(Res.array.weekdays)
    val shortWeekdays = stringArrayResource(Res.array.weekdays_short)
    return remember(languageTag, dateFormat, shortDateFormat, unknownDate, decimalSeparator, months, weekdays, shortWeekdays) {
        LocalizedFormats(languageTag, dateFormat, shortDateFormat, unknownDate, decimalSeparator, months, weekdays, shortWeekdays)
    }
}

suspend fun loadLocalizedFormats() =
    LocalizedFormats(
        languageTag = getString(Res.string.language_tag),
        dateFormat = getString(Res.string.date_format),
        shortDateFormat = getString(Res.string.date_format_short),
        unknownDate = getString(Res.string.date_unknown),
        decimalSeparator = getString(Res.string.decimal_separator),
        months = getStringArray(Res.array.months_short),
        weekdays = getStringArray(Res.array.weekdays),
        shortWeekdays = getStringArray(Res.array.weekdays_short),
    )
