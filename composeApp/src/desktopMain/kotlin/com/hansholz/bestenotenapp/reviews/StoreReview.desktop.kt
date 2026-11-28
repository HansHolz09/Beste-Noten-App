package com.hansholz.bestenotenapp.reviews

internal actual object StoreReview {
    actual val isSupported = false

    actual fun requestReview(onRequested: () -> Unit) = Unit

    actual fun openReviewPage() = Unit
}
