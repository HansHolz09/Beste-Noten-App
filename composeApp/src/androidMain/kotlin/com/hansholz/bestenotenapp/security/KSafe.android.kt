package com.hansholz.bestenotenapp.security

import eu.anifantakis.lib.ksafe.KSafe
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.context

private val kSafe by lazy { KSafe(FileKit.context) }

actual fun kSafe(): KSafe = kSafe
