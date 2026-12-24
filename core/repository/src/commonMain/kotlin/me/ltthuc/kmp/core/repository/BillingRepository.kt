package me.ltthuc.kmp.core.repository

import kotlinx.coroutines.flow.Flow
import me.ltthuc.kmp.core.billing.BillingDataSource
import me.ltthuc.kmp.core.billing.model.ProductInfo
import me.ltthuc.kmp.core.billing.model.PurchaseResult
import me.ltthuc.kmp.core.billing.model.SubscriptionPlan
import me.ltthuc.kmp.core.billing.model.SubscriptionState

/**
 * The single product, Remove ads. Ownership is mirrored into `AppSetting.plusMode`, which is what
 * the rest of the app reads (it survives offline and cold starts; the store does not).
 */
class BillingRepository(
    private val billingDataSource: BillingDataSource,
    private val appSettingRepository: AppSettingRepository,
) {
    val subscriptionState: Flow<SubscriptionState> = billingDataSource.subscriptionState

    fun configure() {
        billingDataSource.configure()
    }

    /** Remove ads with its localized price, or null when the store has no such product. */
    suspend fun getRemoveAdsProduct(): ProductInfo? =
        billingDataSource.getProducts(listOf(SubscriptionPlan.REMOVE_ADS)).firstOrNull()

    /** Just the localized price, for UI modules that don't depend on billing types (Settings). */
    suspend fun getRemoveAdsPrice(): String? = getRemoveAdsProduct()?.priceString

    suspend fun purchase(productInfo: ProductInfo): PurchaseResult {
        val result = billingDataSource.purchasePlan(productInfo.plan)
        if (result == PurchaseResult.Success) syncOwnership()
        return result
    }

    suspend fun restorePurchases(): PurchaseResult {
        val result = billingDataSource.restorePurchases()
        if (result == PurchaseResult.Success) syncOwnership()
        return result
    }

    /** Restore + sync; returns true on success. Hides the billing-specific result type from callers. */
    suspend fun restore(): Boolean = restorePurchases() == PurchaseResult.Success

    fun isPremium(): Boolean = billingDataSource.getCurrentSubscriptionState().isPremium

    /**
     * Re-reads ownership from the store and syncs it into AppSetting. Called at startup so a
     * reinstall (or a purchase made on another device) is picked up without a manual restore.
     *
     * Writes ONLY when the store answered: offline or on error the persisted value is kept, so a
     * buyer is never pushed back to ads + the internet gate just because the store was unreachable.
     */
    suspend fun verifySubscriptionStatus() {
        if (billingDataSource.refresh()) syncOwnership()
    }

    private suspend fun syncOwnership() {
        appSettingRepository.setPlusMode(billingDataSource.getCurrentSubscriptionState().isPremium)
    }
}
