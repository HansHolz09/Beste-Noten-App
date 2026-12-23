package com.hansholz.bestenotenapp.utils

import androidx.compose.runtime.Composable
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.greeting_any_time
import bestenotenapp.composeapp.generated.resources.greeting_grade_encouragement
import bestenotenapp.composeapp.generated.resources.greeting_motivation
import bestenotenapp.composeapp.generated.resources.greeting_name_fallback
import bestenotenapp.composeapp.generated.resources.greeting_subject_ideas
import bestenotenapp.composeapp.generated.resources.greeting_weekday_afternoon
import bestenotenapp.composeapp.generated.resources.greeting_weekday_evening
import bestenotenapp.composeapp.generated.resources.greeting_weekday_midday
import bestenotenapp.composeapp.generated.resources.greeting_weekday_morning
import bestenotenapp.composeapp.generated.resources.greeting_weekend_day
import bestenotenapp.composeapp.generated.resources.greeting_weekend_morning
import bestenotenapp.composeapp.generated.resources.greeting_weekend_tips
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringArrayResource
import org.jetbrains.compose.resources.getStringArray
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import kotlin.random.Random
import kotlin.time.Clock

private enum class GreetingTexts(
    val resource: StringArrayResource,
) {
    WEEKDAY_MORNING(Res.array.greeting_weekday_morning),
    WEEKDAY_MIDDAY(Res.array.greeting_weekday_midday),
    WEEKDAY_AFTERNOON(Res.array.greeting_weekday_afternoon),
    WEEKDAY_EVENING(Res.array.greeting_weekday_evening),
    WEEKEND_MORNING(Res.array.greeting_weekend_morning),
    WEEKEND_DAY(Res.array.greeting_weekend_day),
    ANY_TIME(Res.array.greeting_any_time),
    MOTIVATION(Res.array.greeting_motivation),
    SUBJECT_IDEAS(Res.array.greeting_subject_ideas),
    GRADE_ENCOURAGEMENT(Res.array.greeting_grade_encouragement),
    WEEKEND_TIPS(Res.array.greeting_weekend_tips),
}

suspend fun getGreeting(): List<Int> {
    val now = Clock.System.now()
    val localTime = now.toLocalDateTime(currentTimeZone)
    val hour = localTime.hour
    val dayOfWeek = localTime.dayOfWeek

    val istWochenende = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY

    val passendeBegruessungsListe =
        if (istWochenende) {
            when (hour) {
                in 8..11 -> GreetingTexts.WEEKEND_MORNING
                in 12..22 -> GreetingTexts.WEEKEND_DAY
                else -> GreetingTexts.ANY_TIME
            }
        } else {
            when (hour) {
                in 5..9 -> GreetingTexts.WEEKDAY_MORNING
                in 10..13 -> GreetingTexts.WEEKDAY_MIDDAY
                in 14..17 -> GreetingTexts.WEEKDAY_AFTERNOON
                in 18..22 -> GreetingTexts.WEEKDAY_EVENING
                else -> GreetingTexts.ANY_TIME
            }
        }

    val begruessung = mutableListOf(passendeBegruessungsListe)

    if (Random.nextInt(0, 4) == 0) {
        if (istWochenende && hour > 11) {
            when (Random.nextInt(0, 2)) {
                0 -> begruessung.add(GreetingTexts.WEEKEND_TIPS)
                1 -> begruessung.add(GreetingTexts.MOTIVATION)
            }
        } else if (!istWochenende && hour in 9..22) {
            when (Random.nextInt(0, 3)) {
                0 -> begruessung.add(GreetingTexts.MOTIVATION)
                1 -> begruessung.add(GreetingTexts.SUBJECT_IDEAS)
                2 -> begruessung.add(GreetingTexts.GRADE_ENCOURAGEMENT)
            }
        }
    }

    // Only positions, so that the greeting can be saved and follows a language change
    return begruessung.flatMap { listOf(it.ordinal, getStringArray(it.resource).indices.random()) }
}

@Composable
fun greetingText(
    greeting: List<Int>,
    name: String?,
): String =
    greeting
        .chunked(2)
        .map { [texts, index] -> stringArrayResource(GreetingTexts.entries[texts].resource).getOrElse(index) { "" } }
        .joinToString("\n\n")
        .replace("%1\$s", name ?: stringResource(Res.string.greeting_name_fallback))
