package me.ltthuc.kmp.feature.billing

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import me.ltthuc.kmp.core.billing.model.ProductInfo
import me.ltthuc.kmp.core.common.suspendRunCatching
import me.ltthuc.kmp.core.repository.BillingRepository
import me.ltthuc.kmp.core.resource.Res
import me.ltthuc.kmp.core.resource.error_billing
import me.ltthuc.kmp.core.resource.error_network
import me.ltthuc.kmp.core.ui.screen.ScreenState

/** Sells the only product, Remove ads. */
class PaywallViewModel(
    private val billingRepository: BillingRepository,
) : ViewModel() {

    private val _screenState = MutableStateFlow<ScreenState<PaywallUiState>>(ScreenState.Loading())
    val screenState: StateFlow<ScreenState<PaywallUiState>> = _screenState.asStateFlow()

    private val _purchaseState = MutableStateFlow<PurchaseUiState>(PurchaseUiState.Idle)
    val purchaseState: StateFlow<PurchaseUiState> = _purchaseState.asStateFlow()

    private var product: ProductInfo? = null

    init {
        fetch()
    }

    fun fetch() {
        viewModelScope.launch {
            _screenState.value = ScreenState.Loading()
            _screenState.value = suspendRunCatching { billingRepository.getRemoveAdsProduct() }.fold(
                onSuccess = { fetched ->
                    product = fetched
                    // No product is not a success: Remove ads is missing from the current
                    // RevenueCat offering, inactive in Play, or billing never configured. Showing
                    // the paywall anyway leaves a Buy button that does nothing, so surface it.
                    if (fetched == null) {
                        ScreenState.Error(Res.string.error_billing)
                    } else {
                        ScreenState.Idle(PaywallUiState(product = fetched))
                    }
                },
                onFailure = { ScreenState.Error(Res.string.error_network) },
            )
        }
    }

    fun purchase() {
        val product = product
        if (product == null) {
            // Nothing to buy. Returning silently here was the reason a failed purchase once
            // showed no dialog and no message at all.
            _purchaseState.value = PurchaseUiState.PurchaseFailed
            return
        }

        viewModelScope.launch {
            _purchaseState.value = PurchaseUiState.Loading
            // Ownership is read *after* the call, so it reflects the entitlement the store just
            // granted (or failed to).
            val result = billingRepository.purchase(product)
            _purchaseState.value = purchaseOutcome(result, billingRepository.isPremium())
        }
    }

    fun restore() {
        viewModelScope.launch {
            _purchaseState.value = PurchaseUiState.Loading
            val result = billingRepository.restorePurchases()
            _purchaseState.value = restoreOutcome(result, billingRepository.isPremium())
        }
    }
}

@Stable
data class PaywallUiState(
    val product: ProductInfo,
)

@Stable
sealed interface PurchaseUiState {
    data object Idle : PurchaseUiState
    data object Loading : PurchaseUiState
    data object Success : PurchaseUiState
    data object PurchaseFailed : PurchaseUiState
    data object NoSubscriptionToRestore : PurchaseUiState
    data class Error(val message: String) : PurchaseUiState
}
