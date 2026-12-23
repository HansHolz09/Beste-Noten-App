package com.hansholz.bestenotenapp.utils

import android.os.LocaleList

fun alignAppLanguage() {
    val preferred = LocaleList.getDefault()
    LocaleList.setDefault(LocaleList.forLanguageTags(appLanguageTag(List(preferred.size()) { preferred[it].toLanguageTag() })))
}
