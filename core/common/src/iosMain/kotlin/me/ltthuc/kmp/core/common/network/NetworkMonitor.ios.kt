package me.ltthuc.kmp.core.common.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Always online for now: the iOS build is on hold and has no ads yet, so there is nothing for
 * the internet gate to protect. Replace with NWPathMonitor when iOS ads ship.
 */
actual class NetworkMonitor {
    actual val isOnline: StateFlow<Boolean> = MutableStateFlow(true)

    actual fun refresh() = Unit
}
