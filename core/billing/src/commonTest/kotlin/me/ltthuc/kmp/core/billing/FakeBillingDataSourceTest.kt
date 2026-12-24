package me.ltthuc.kmp.core.billing

import kotlinx.coroutines.test.runTest
import me.ltthuc.kmp.core.billing.model.PurchaseResult
import me.ltthuc.kmp.core.billing.model.SubscriptionPlan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FakeBillingDataSourceTest {

    @Test
    fun startsWithoutRemoveAds() {
        assertFalse(FakeBillingDataSource().getCurrentSubscriptionState().isPremium)
    }

    @Test
    fun buyingRemoveAdsMakesThePlayerPremium() = runTest {
        val ds = FakeBillingDataSource()
        assertEquals(PurchaseResult.Success, ds.purchasePlan(SubscriptionPlan.REMOVE_ADS))
        assertTrue(ds.getCurrentSubscriptionState().isPremium)
    }

    @Test
    fun productCarriesThePlaceholderPrice() = runTest {
        val products = FakeBillingDataSource(price = "$2.99").getProducts(listOf(SubscriptionPlan.REMOVE_ADS))
        assertEquals("$2.99", products.single().priceString)
    }

    /**
     * The fake keeps state in memory only. Reporting a successful refresh would make the startup
     * sync write "not bought" over a QA unlock / fake purchase persisted in AppSetting.
     */
    @Test
    fun refreshNeverClaimsToHaveReachedAStore() = runTest {
        assertFalse(FakeBillingDataSource().refresh())
    }
}
