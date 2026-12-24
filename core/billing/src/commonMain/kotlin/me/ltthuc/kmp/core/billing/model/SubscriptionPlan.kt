package me.ltthuc.kmp.core.billing.model

import kotlinx.serialization.Serializable

/**
 * The single purchasable product: **Remove ads**, a one-time non-consumable IAP (no period).
 *
 * All content is free for everyone; buying removes every ad and lets the app run offline
 * (non-buyers must be online so ads can load). It grants the RevenueCat entitlement
 * [entitlementId]; code reads the entitlement, never the product id, to decide ownership.
 *
 * The old per-level products (`phonics_level_n`, `phonics_all_level`) were dropped before anyone
 * bought them (2026-10-18), so nothing here needs to recognise them.
 *
 * Android (Play) and iOS (App Store) use the same product id string for non-consumables.
 */
@Serializable
enum class SubscriptionPlan(
    val androidProductId: String,
    val iosProductId: String,
    val entitlementId: String,
) {
    REMOVE_ADS("phonics_remove_ads", "phonics_remove_ads", "remove_ads"),
    ;

    companion object {
        /** Entitlement ids that make the user ad-free. */
        val ENTITLEMENTS: Set<String> = entries.map { it.entitlementId }.toSet()

        fun fromProductId(productId: String): SubscriptionPlan? =
            entries.find { it.androidProductId == productId || it.iosProductId == productId }
    }
}
