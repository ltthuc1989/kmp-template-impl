package me.ltthuc.kmp.feature.billing

import me.ltthuc.kmp.core.billing.model.PurchaseResult

/**
 * Pure decision rules behind the paywall, kept top-level so they can be tested without a
 * ViewModel, a repository or a DataStore.
 */

/**
 * What the screen shows after a purchase attempt.
 *
 * A store `Success` is not proof of anything on its own: the transaction can go through while the
 * entitlement fails to land. Only [ownsRemoveAds] decides.
 */
internal fun purchaseOutcome(result: PurchaseResult, ownsRemoveAds: Boolean): PurchaseUiState = when (result) {
    PurchaseResult.Success ->
        if (ownsRemoveAds) PurchaseUiState.Success else PurchaseUiState.PurchaseFailed

    PurchaseResult.Cancelled -> PurchaseUiState.Idle
    is PurchaseResult.Error -> PurchaseUiState.Error(result.message)
}

/**
 * What the screen shows after a restore attempt.
 *
 * RevenueCat reports `Success` even when there was nothing to restore, so the result alone would
 * close the paywall on someone who never bought Remove ads.
 */
internal fun restoreOutcome(result: PurchaseResult, ownsRemoveAds: Boolean): PurchaseUiState = when (result) {
    PurchaseResult.Success ->
        if (ownsRemoveAds) PurchaseUiState.Success else PurchaseUiState.NoSubscriptionToRestore

    PurchaseResult.Cancelled -> PurchaseUiState.Idle
    is PurchaseResult.Error -> PurchaseUiState.Error(result.message)
}
