package me.ltthuc.kmp.core.billing.model

import androidx.compose.runtime.Stable
import kotlinx.serialization.Serializable

/**
 * Billing/ownership state. Remove ads is a one-time purchase, so there is no expiry/renewal.
 */
@Stable
@Serializable
sealed interface SubscriptionState {
    /** Loading customer info. */
    @Serializable
    data object Loading : SubscriptionState

    /** Has not bought Remove ads. */
    @Serializable
    data object Free : SubscriptionState

    /** Owns Remove ads. */
    @Serializable
    data object Premium : SubscriptionState

    val isPremium: Boolean
        get() = this is Premium
}
