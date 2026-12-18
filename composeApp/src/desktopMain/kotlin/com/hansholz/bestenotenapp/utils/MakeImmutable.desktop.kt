package com.hansholz.bestenotenapp.utils

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap

internal actual fun ImageBitmap.makeImmutable() = apply { asSkiaBitmap().setImmutable() }
