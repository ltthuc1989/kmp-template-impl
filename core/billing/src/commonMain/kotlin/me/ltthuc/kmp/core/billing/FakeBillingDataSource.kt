package me.ltthuc.kmp.core.billing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.ltthuc.kmp.core.billing.model.ProductInfo
import me.ltthuc.kmp.core.billing.model.PurchaseResult
import me.ltthuc.kmp.core.billing.model.SubscriptionPlan
import me.ltthuc.kmp.core.billing.model.SubscriptionState

/**
 * In-memory billing for local testing (and unit tests). Purchases succeed instantly and grant
 * Remove ads without any store call. Selected via [USE_FAKE_BILLING] in DEBUG builds only.
 *
 * The price below is a **DEBUG-ONLY placeholder** so the paywall has something to show when there
 * is no store connection. The real, localized price comes from Play Console via RevenueCat in
 * release builds (see `RevenueCatBillingDataSource`); change the real price there, not here.
 */
class FakeBillingDataSource(
    private val price: String = "$4.99",
) : BillingDataSource {
    private val _subscriptionState = MutableStateFlow<SubscriptionState>(SubscriptionState.Free)
    override val subscriptionState: Flow<SubscriptionState> = _subscriptionState.asStateFlow()

    override fun configure() = Unit

    override suspend fun getProducts(plans: List<SubscriptionPlan>): List<ProductInfo> = plans.map { plan ->
        ProductInfo(plan = plan, priceString = price)
    }

    override suspend fun purchasePlan(plan: SubscriptionPlan): PurchaseResult {
        _subscriptionState.value = SubscriptionState.Premium
        return PurchaseResult.Success
    }

    override suspend fun restorePurchases(): PurchaseResult = PurchaseResult.Success

    /**
     * Never "reaches a store": the in-memory state starts at Free on every launch, so reporting
     * success would make the startup sync wipe a fake purchase / QA unlock that is persisted in
     * AppSetting. Returning false keeps the persisted value, same as a real offline start.
     */
    override suspend fun refresh(): Boolean = false

    override fun getCurrentSubscriptionState(): SubscriptionState = _subscriptionState.value
}
