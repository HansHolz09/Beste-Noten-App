package com.hansholz.bestenotenapp.utils

inline fun runIgnoringErrors(block: () -> Unit) {
    try {
        block()
    } catch (_: Throwable) {
    }
}
