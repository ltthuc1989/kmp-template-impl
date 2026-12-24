package me.ltthuc.kmp.core.common.network

import kotlinx.coroutines.flow.StateFlow

/**
 * Whether the device can reach the internet right now. Process-wide singleton (Koin): it
 * registers one platform callback for the life of the app.
 *
 * Drives the internet gate (non-buyers must be online so ads can load) and lets the
 * interstitial controller skip an ad it cannot fetch.
 */
expect class NetworkMonitor {
    val isOnline: StateFlow<Boolean>

    /** Re-read the current state now (the gate's Retry), in case a callback was missed. */
    fun refresh()
}
