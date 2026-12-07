package com.hansholz.bestenotenapp.utils

import com.hansholz.bestenotenapp.api.models.Subject

fun shortSubjectName(subject: Subject): String {
    val name = subject.name ?: return subject.localId ?: "Fach ${subject.id}"
    return if (name.length > 24 && !subject.localId.isNullOrBlank()) subject.localId else name
}
