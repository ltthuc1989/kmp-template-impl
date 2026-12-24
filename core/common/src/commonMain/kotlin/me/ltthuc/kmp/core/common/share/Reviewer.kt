package me.ltthuc.kmp.core.common.share

expect class Reviewer {
    /**
     * For the "Rate app" button. Opens the store listing instead of the in-app card: Play limits
     * how often the card shows, so a button wired to it can silently do nothing.
     */
    fun openStoreListing()

    /**
     * Asks for the platform's in-app review card (Play In-App Review / iOS
     * SKStoreReviewController). Never leaves the app, since the child may be the one holding the
     * phone. True means the request went through, not that the card showed or the user rated:
     * the platform decides, and does not say.
     *
     * Only builds installed from the Play Store can show the real card.
     */
    suspend fun requestInAppReview(): Boolean
}
