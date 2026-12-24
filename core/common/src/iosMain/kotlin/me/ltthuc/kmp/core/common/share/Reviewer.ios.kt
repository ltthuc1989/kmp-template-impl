package me.ltthuc.kmp.core.common.share

import platform.StoreKit.SKStoreReviewController

actual class Reviewer {
    // StoreLinks has no App Store ID yet, so the button uses the same system prompt for now.
    actual fun openStoreListing() {
        SKStoreReviewController.requestReview()
    }

    actual suspend fun requestInAppReview(): Boolean {
        SKStoreReviewController.requestReview()
        return true
    }
}
