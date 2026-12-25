package me.ltthuc.kmp.feature.onboarding

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import me.ltthuc.kmp.core.ui.screen.Destination
import me.ltthuc.kmp.core.ui.theme.ParentLocale

fun EntryProviderScope<NavKey>.onboardingEntry() {
    entry<Destination.Onboarding> {
        ParentLocale {
            OnboardingScreen(
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
