package com.hansholz.bestenotenapp.utils

import androidx.compose.runtime.Composable
import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.settings_interval_hours
import bestenotenapp.composeapp.generated.resources.settings_interval_minutes
import org.jetbrains.compose.resources.pluralStringResource

@Composable
fun formateInterval(minutes: Long): String =
    if (minutes % 60L == 0L) {
        (minutes / 60L).toInt().let { pluralStringResource(Res.plurals.settings_interval_hours, it, it) }
    } else {
        pluralStringResource(Res.plurals.settings_interval_minutes, minutes.toInt(), minutes.toInt())
    }
