package me.ltthuc.kmp.feature.billing

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import me.ltthuc.kmp.core.ui.screen.Destination
import me.ltthuc.kmp.core.ui.theme.ParentLocale

fun EntryProviderScope<NavKey>.paywallEntry() {
    entry<Destination.Paywall> { destination ->
        ParentLocale {
            PaywallScreen(
                modifier = Modifier.fillMaxSize(),
                source = destination.source,
                gatedAlready = destination.gatedAlready,
            )
        }
    }
}
