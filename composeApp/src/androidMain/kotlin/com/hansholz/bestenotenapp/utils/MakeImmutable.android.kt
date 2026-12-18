package com.hansholz.bestenotenapp.utils

import androidx.compose.ui.graphics.ImageBitmap

internal actual fun ImageBitmap.makeImmutable() = apply { prepareToDraw() }
