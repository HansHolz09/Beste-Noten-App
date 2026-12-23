package com.hansholz.bestenotenapp.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import kotlinx.datetime.LocalDate

fun parseDateOrNull(date: String?): LocalDate? = date?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }

@Composable
@ReadOnlyComposable
fun formateDate(date: String): String = LocalFormats.current.date(date)
