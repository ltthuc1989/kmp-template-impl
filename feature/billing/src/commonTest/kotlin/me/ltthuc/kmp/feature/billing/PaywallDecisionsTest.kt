package me.ltthuc.kmp.feature.billing

import me.ltthuc.kmp.core.billing.model.PurchaseResult
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A store `Success` is not proof the Remove ads entitlement landed, and RevenueCat reports
 * restore `Success` even when there was nothing to restore. These pin that only real ownership
 * closes the paywall.
 */
class PaywallDecisionsTest {

    // region purchaseOutcome

    @Test
    fun purchaseSucceedsOnlyWhenRemoveAdsActuallyLanded() {
        assertEquals(PurchaseUiState.Success, purchaseOutcome(PurchaseResult.Success, ownsRemoveAds = true))
    }

    @Test
    fun purchaseThatChargedButGrantedNothingIsReportedAsFailed() {
        assertEquals(
            PurchaseUiState.PurchaseFailed,
            purchaseOutcome(PurchaseResult.Success, ownsRemoveAds = false),
        )
    }

    @Test
    fun cancellingAPurchaseLeavesTheScreenAlone() {
        assertEquals(PurchaseUiState.Idle, purchaseOutcome(PurchaseResult.Cancelled, ownsRemoveAds = false))
    }

    @Test
    fun purchaseErrorCarriesItsMessage() {
        assertEquals(
            PurchaseUiState.Error("boom"),
            purchaseOutcome(PurchaseResult.Error("boom"), ownsRemoveAds = false),
        )
    }

    // endregion

    // region restoreOutcome

    @Test
    fun restoreSucceedsWhenItBroughtRemoveAdsBack() {
        assertEquals(PurchaseUiState.Success, restoreOutcome(PurchaseResult.Success, ownsRemoveAds = true))
    }

    @Test
    fun restoreWithNothingToRestoreStaysOnThePaywall() {
        assertEquals(
            PurchaseUiState.NoSubscriptionToRestore,
            restoreOutcome(PurchaseResult.Success, ownsRemoveAds = false),
        )
    }

    @Test
    fun restoreErrorCarriesItsMessage() {
        assertEquals(
            PurchaseUiState.Error("network"),
            restoreOutcome(PurchaseResult.Error("network"), ownsRemoveAds = false),
        )
    }

    // endregion
}
