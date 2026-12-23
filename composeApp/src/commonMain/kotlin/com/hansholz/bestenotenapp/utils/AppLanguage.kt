package com.hansholz.bestenotenapp.utils

// Compose only checks the first preferred language, so each platform sets this one as the only language of the process
fun appLanguageTag(preferred: List<String>): String = preferred.firstOrNull { it.substringBefore('-') in listOf("de", "en") } ?: "de"
