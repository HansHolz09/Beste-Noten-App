package com.hansholz.bestenotenapp.utils

import androidx.compose.ui.graphics.ImageBitmap

// Skia copies mutable bitmaps and uploads them as a new texture on every draw
internal expect fun ImageBitmap.makeImmutable(): ImageBitmap
