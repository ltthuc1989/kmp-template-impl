package me.ltthuc.kmp.core.billing

import me.ltthuc.kmp.core.billing.model.SubscriptionPlan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SubscriptionPlanTest {

    @Test
    fun removeAdsIsTheOnlyProduct() {
        assertEquals(listOf(SubscriptionPlan.REMOVE_ADS), SubscriptionPlan.entries)
    }

    /** Must match Play Console + RevenueCat character for character, or the paywall comes up empty. */
    @Test
    fun storeIdsAndEntitlementArePinned() {
        assertEquals("phonics_remove_ads", SubscriptionPlan.REMOVE_ADS.androidProductId)
        assertEquals("phonics_remove_ads", SubscriptionPlan.REMOVE_ADS.iosProductId)
        assertEquals(setOf("remove_ads"), SubscriptionPlan.ENTITLEMENTS)
    }

    @Test
    fun fromProductIdFindsRemoveAdsAndRejectsTheDroppedLevelProducts() {
        assertEquals(SubscriptionPlan.REMOVE_ADS, SubscriptionPlan.fromProductId("phonics_remove_ads"))
        assertNull(SubscriptionPlan.fromProductId("phonics_level_2"))
        assertNull(SubscriptionPlan.fromProductId("phonics_all_level"))
    }
}
