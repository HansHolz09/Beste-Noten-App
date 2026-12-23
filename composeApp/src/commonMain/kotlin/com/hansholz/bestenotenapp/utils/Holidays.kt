package com.hansholz.bestenotenapp.utils

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.home_holidays_autumn
import bestenotenapp.composeapp.generated.resources.home_holidays_christmas
import bestenotenapp.composeapp.generated.resources.home_holidays_easter
import bestenotenapp.composeapp.generated.resources.home_holidays_pentecost
import bestenotenapp.composeapp.generated.resources.home_holidays_summer
import bestenotenapp.composeapp.generated.resources.home_holidays_winter
import com.hansholz.bestenotenapp.api.models.Year
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.StringResource

data class Holidays(
    val name: StringResource,
    val from: LocalDate,
    val to: LocalDate,
)

fun LocalDate.isWeekend() = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY

fun isSchoolDay(
    date: LocalDate,
    noSchoolDates: List<LocalDate>,
    years: List<Year>,
): Boolean = !date.isWeekend() && date !in noSchoolDates && years.any { date.toString() in it.from..it.to }

fun holidays(noSchoolDates: List<LocalDate>): List<Holidays> {
    val blocks = mutableListOf<Pair<LocalDate, LocalDate>>()
    noSchoolDates.sorted().forEach { date ->
        val last = blocks.lastOrNull()
        if (last != null && generateSequence(last.second.plus(1, DateTimeUnit.DAY)) { it.plus(1, DateTimeUnit.DAY) }.takeWhile { it < date }.all { it.isWeekend() }) {
            blocks[blocks.lastIndex] = last.first to date
        } else {
            blocks.add(date to date)
        }
    }
    return blocks
        .map { [from, to] ->
            generateSequence(from) { it.minus(1, DateTimeUnit.DAY).takeIf { day -> day.isWeekend() } }.last() to
                generateSequence(to) { it.plus(1, DateTimeUnit.DAY).takeIf { day -> day.isWeekend() } }.last()
        }.filter { [from, to] -> from.daysUntil(to) >= 6 }
        .map { [from, to] ->
            Holidays(
                name =
                    when {
                        from.month.number in 7..8 || to.month.number in 7..8 -> Res.string.home_holidays_summer
                        from.month.number in 3..4 -> Res.string.home_holidays_easter
                        from.month.number in 5..6 -> Res.string.home_holidays_pentecost
                        from.month.number in 9..11 -> Res.string.home_holidays_autumn
                        from.month.number == 12 -> Res.string.home_holidays_christmas
                        else -> Res.string.home_holidays_winter
                    },
                from = from,
                to = to,
            )
        }
}
