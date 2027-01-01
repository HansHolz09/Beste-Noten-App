package com.hansholz.bestenotenapp.screens.home.greetings

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.greeting_dates
import bestenotenapp.composeapp.generated.resources.greeting_facts
import bestenotenapp.composeapp.generated.resources.greeting_free_days
import bestenotenapp.composeapp.generated.resources.greeting_hello_casual
import bestenotenapp.composeapp.generated.resources.greeting_hello_day
import bestenotenapp.composeapp.generated.resources.greeting_hello_evening
import bestenotenapp.composeapp.generated.resources.greeting_hello_holidays
import bestenotenapp.composeapp.generated.resources.greeting_hello_morning
import bestenotenapp.composeapp.generated.resources.greeting_hello_night
import bestenotenapp.composeapp.generated.resources.greeting_hello_weekend
import bestenotenapp.composeapp.generated.resources.greeting_holiday_countdown
import bestenotenapp.composeapp.generated.resources.greeting_months
import bestenotenapp.composeapp.generated.resources.home_holidays_summer
import com.hansholz.bestenotenapp.utils.isSchoolDay
import com.hansholz.bestenotenapp.utils.isWeekend
import com.hansholz.bestenotenapp.utils.weekOfYear
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus

private val reformationStates =
    listOf("Brandenburg", "Bremen", "Hamburg", "Mecklenburg-Vorpommern", "Niedersachsen", "Sachsen", "Sachsen-Anhalt", "Schleswig-Holstein", "Thüringen")

private fun easter(year: Int): LocalDate {
    val a = year % 19
    val b = year / 100
    val c = year % 100
    val d = (19 * a + b - b / 4 - (b - (b + 8) / 25 + 1) / 3 + 15) % 30
    val e = (32 + 2 * (b % 4) + 2 * (c / 4) - d - c % 4) % 7
    val f = d + e - 7 * ((a + 11 * d + 22 * e) / 451) + 114
    return LocalDate(year, f / 31, f % 31 + 1)
}

fun GreetingContext.helloGreetings(
    isHolidays: Boolean,
    isFreeDay: Boolean,
    hasStarted: Boolean,
    isBreak: Boolean,
): List<Greeting> =
    buildList {
        when {
            now.hour !in 5..21 -> {
                add(Res.array.greeting_hello_night, 12, "lateNight" to flag(now.hour == 23))
            }

            isHolidays || isFreeDay -> {
                add(
                    Res.array.greeting_hello_holidays,
                    12,
                    "holidays" to flag(isHolidays),
                    "freeDay" to flag(isFreeDay),
                    "morning" to flag(now.hour < 12),
                )
            }

            today.isWeekend() -> {
                add(
                    Res.array.greeting_hello_weekend,
                    12,
                    "saturday" to flag(today.dayOfWeek == DayOfWeek.SATURDAY),
                    "sunday" to flag(today.dayOfWeek == DayOfWeek.SUNDAY),
                    "morning" to flag(now.hour < 12),
                    "lateMorning" to flag(now.hour in 11..12),
                    "evening" to flag(now.hour >= 18),
                )
            }

            now.hour >= 18 -> {
                add(Res.array.greeting_hello_evening, 12)
            }

            now.hour < 11 && !hasStarted -> {
                add(Res.array.greeting_hello_morning, 12, "early" to flag(now.hour < 7))
            }

            else -> {
                add(
                    Res.array.greeting_hello_day,
                    12,
                    "noon" to flag((now.hour * 60 + now.minute) in 690..809),
                    "break" to flag(isBreak),
                    "afternoon" to flag(now.hour >= 14),
                )
            }
        }
        add(Res.array.greeting_hello_casual, 6)
    }

fun GreetingContext.calendarGreetings(
    isSchoolDay: Boolean,
    isHolidays: Boolean,
): List<Greeting> =
    buildList {
        val year = today.year
        val month = today.month.number
        val day = today.day
        val weekday = today.dayOfWeek
        val easter = easter(year)
        val isLastSunday = weekday == DayOfWeek.SUNDAY && day > 24
        val isLastSaturday = weekday == DayOfWeek.SATURDAY && day in 24..30
        val isFriday13 = weekday == DayOfWeek.FRIDAY && day == 13
        val christmasDays = today.daysUntil(LocalDate(year, 12, 24))

        add(
            Res.array.greeting_months,
            3,
            "january" to flag(month == 1 && day < 15),
            "february" to flag(month == 2),
            "beforeLent" to flag(today.daysUntil(easter) >= 47),
            "march" to flag(month == 3),
            "april" to flag(month == 4),
            "may" to flag(month == 5),
            "june" to flag(month == 6),
            "july" to flag(month == 7),
            "august" to flag(month == 8),
            "september" to flag(month == 9),
            "october" to flag(month == 10),
            "november" to flag(month == 11),
            "december" to flag(month == 12 && day < 24),
            "summer" to flag(today in LocalDate(year, 6, 21)..LocalDate(year, 9, 21)),
            "newTimetable" to flag(month == 9 && day <= 21 && !isHolidays),
            "year" to year.toString().takeIf { month == 1 },
            "monthDays" to (if (LocalDate(year, 3, 1).minus(1, DateTimeUnit.DAY).day == 29) "29" else "28").takeIf { month == 2 },
            "christmasDays" to christmasDays.from(2).takeIf { month >= 11 },
            "door" to day.toString().takeIf { month == 12 && day < 24 },
        )
        add(
            Res.array.greeting_dates,
            40,
            "newYear" to flag(month == 1 && day == 1),
            "epiphany" to flag(month == 1 && day == 6),
            "valentine" to flag(month == 2 && day == 14),
            "leapDay" to flag(month == 2 && day == 29),
            "womensDay" to flag(month == 3 && day == 8),
            "piDay" to flag(month == 3 && day == 14),
            "spring" to flag(month == 3 && day == 20),
            "aprilFools" to flag(month == 4 && day == 1),
            "earthDay" to flag(month == 4 && day == 22),
            "labourDay" to flag(month == 5 && day == 1),
            "starWars" to flag(month == 5 && day == 4),
            "childrensDay" to flag(month == 6 && day == 1),
            "longestDay" to flag(month == 6 && day == if (year % 4 == 0) 20 else 21),
            "emojiDay" to flag(month == 7 && day == 17),
            "unity" to flag(month == 10 && day == 3),
            "teachersDay" to flag(month == 10 && day == 5),
            "halloween" to flag(month == 10 && day == 31),
            "reformation" to flag(month == 10 && day == 31 && state in reformationStates),
            "wallDay" to flag(month == 11 && day == 9),
            "carnival" to flag(month == 11 && day == 11),
            "repentance" to flag(month == 11 && day in 16..22 && weekday == DayOfWeek.WEDNESDAY && state == "Sachsen"),
            "nicholas" to flag(month == 12 && day == 6),
            "shortestDay" to flag(month == 12 && day == (if (year % 4 == 3) 22 else 21) && isSchoolDay),
            "christmasEve" to flag(month == 12 && day == 24),
            "christmasDay" to flag(month == 12 && day == 25),
            "secondChristmasDay" to flag(month == 12 && day == 26),
            "newYearsEve" to flag(month == 12 && day == 31),
            "friday13" to flag(isFriday13),
            "summerTime" to flag(month == 3 && isLastSunday),
            "winterTime" to flag(month == 10 && isLastSunday),
            "pancakeDay" to flag(today.daysUntil(easter) == 47),
            "easterSunday" to flag(today == easter),
            "easterMonday" to flag(easter.daysUntil(today) == 1),
            "mothersDay" to flag(month == 5 && weekday == DayOfWeek.SUNDAY && day in 8..14),
            "fathersDay" to flag(easter.daysUntil(today) == 39),
            "year" to year.toString(),
        )
        add(
            Res.array.greeting_facts,
            6,
            "schoolDay" to flag(isSchoolDay),
            "sekTwo" to flag(isSekTwo),
            "holidaysSoon" to flag(holidays.any { today.daysUntil(it.from) in 1..7 }),
            "reportDay" to flag(isReportDay),
            "newGrade" to flag(newGrades.isNotEmpty()),
            "summerHolidays" to flag(isHolidays && (month in 7..8 || holidays.any { it.name == Res.string.home_holidays_summer && today in it.from..it.to })),
            "april" to flag(month == 4),
            "wednesday" to flag(weekday == DayOfWeek.WEDNESDAY),
            "friday13" to flag(isFriday13),
            "timeForward" to flag(month == 3 && isLastSaturday && now.hour >= 5),
            "timeBack" to flag(month == 10 && isLastSaturday && now.hour >= 5),
            "september" to flag(month == 9),
            "october" to flag(month == 10),
            "november" to flag(month == 11),
            "december" to flag(month == 12),
            "longYear" to year.toString().takeIf { month >= 11 && LocalDate(year, 12, 28).weekOfYear == 53 },
        )
    }

fun GreetingContext.holidayGreetings(lessonsPerDay: Double?): List<Greeting> =
    buildList {
        if (freeDates == null || holidays.any { today in it.from..it.to }) return@buildList
        val weekday = today.dayOfWeek
        val sunday = monday.plus(6, DateTimeUnit.DAY)
        val schoolDates =
            generateSequence(if (isSchoolOver) today.plus(1, DateTimeUnit.DAY) else today) { it.plus(1, DateTimeUnit.DAY) }
                .takeWhile { it <= yearEnd!! }
                .filter { isSchoolDay(it, freeDates, listOf(year!!)) }

        val next = holidays.find { it.from > today }
        val days = next?.let { today.daysUntil(it.from) }
        val schoolDays = schoolDates.takeWhile { next != null && it < next.from }.toList()
        if (days != null && days <= 30 && schoolDays.isNotEmpty()) {
            val lastDay = schoolDays.last()
            val name = holidayNames[next.name]
            val length = next.takeIf { it.to < yearEnd!! }?.let { it.from.daysUntil(it.to) + 1 }
            val lastHolidays = holidays.lastOrNull { it.to < today }
            add(
                Res.array.greeting_holiday_countdown,
                25,
                "holidays" to name,
                "days" to days.from(2),
                "schoolDays" to schoolDays.size.from(2),
                "nextWeek" to name.takeIf { days <= 7 && today.plus(7, DateTimeUnit.DAY) <= next.to },
                "mondays" to schoolDays.count { it.dayOfWeek == DayOfWeek.MONDAY }.from(2),
                "lastWeek" to name.takeIf { next.from <= sunday && weekday <= DayOfWeek.FRIDAY },
                "lastMonday" to name.takeIf { next.from <= sunday && weekday == DayOfWeek.MONDAY && schoolDays.first() == today },
                "startDay" to weekday(next.from).takeIf { days <= 6 },
                "tomorrowLast" to name.takeIf { today.daysUntil(lastDay) == 1 },
                "todayLast" to name.takeIf { lastDay == today },
                "length" to length?.from(2),
                "weeks" to ((days + 1) / 7).from(2).takeIf { days % 7 in listOf(6, 0, 1) },
                "weekend" to name.takeIf { weekday == DayOfWeek.FRIDAY && days == 1 },
                "lastDay" to date(lastDay),
                "lastWeekday" to weekday(lastDay),
                "lessons" to lessonsPerDay?.let { (it * schoolDays.size).toInt() }?.from(2),
                "singleDigit" to days.takeIf { it in 2..9 }?.toString(),
                "closerThanLast" to flag(lastHolidays != null && days in 10..<lastHolidays.to.daysUntil(today)),
            )
        }

        val singleDays = freeDates.filter { date -> !date.isWeekend() && holidays.none { date in it.from..it.to } }.sorted()
        val free = singleDays.find { it > today } ?: return@buildList
        val freeDays = today.daysUntil(free)
        if (freeDays > 30) return@buildList
        val isBeforeHolidays = next == null || free < next.from
        val second = singleDays.find { free.daysUntil(it) == 1 }
        val nextMonday = monday.plus(7, DateTimeUnit.DAY)
        val isLongWeekend =
            today !in freeDates && second == null && ((free.dayOfWeek == DayOfWeek.FRIDAY && free < sunday && nextMonday !in freeDates) || free == nextMonday)
        add(
            Res.array.greeting_free_days,
            20,
            "day" to weekday(free),
            "date" to date(free),
            "midweek" to flag(free.dayOfWeek == DayOfWeek.WEDNESDAY),
            "twoSecond" to second?.takeIf { freeDays <= 6 && (free.dayOfWeek == DayOfWeek.THURSDAY || free.dayOfWeek == DayOfWeek.MONDAY) }?.let { weekday(it) },
            "longWeekend" to flag(weekday <= DayOfWeek.FRIDAY && isLongWeekend),
            "schoolDays" to
                schoolDates
                    .takeWhile { it < free }
                    .count()
                    .from(2)
                    .takeIf { isBeforeHolidays },
            "soon" to weekday(free).takeIf { freeDays in 2..6 },
            "shortWeek" to
                (0..4).count { isSchoolDay(monday.plus(it, DateTimeUnit.DAY), freeDates, listOf(year!!)) }.from(2).takeIf { weekday <= DayOfWeek.TUESDAY && free < sunday },
            "mondayFree" to flag(weekday <= DayOfWeek.FRIDAY && free == nextMonday),
            "extra" to summerHolidays?.let { singleDays.count { date -> date > today && date < it.from } }?.from(2),
            "tomorrow" to flag(freeDays == 1 && isSchoolDay(today.plus(2, DateTimeUnit.DAY), freeDates, listOf(year!!))),
            "monday" to flag(free.dayOfWeek == DayOfWeek.MONDAY && isBeforeHolidays),
        )
    }
