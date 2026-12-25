package me.ltthuc.kmp.feature.setting

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import me.ltthuc.kmp.core.ui.dialog.ParentalGateScreen
import me.ltthuc.kmp.core.ui.screen.Destination
import me.ltthuc.kmp.core.ui.theme.LocalNavBackStack
import me.ltthuc.kmp.core.ui.theme.ParentLocale

fun EntryProviderScope<NavKey>.settingEntry() {
    entry<Destination.Setting.Gate> {
        val navBackStack = LocalNavBackStack.current
        ParentLocale {
            ParentalGateScreen(
                modifier = Modifier.fillMaxSize(),
                onPass = {
                    navBackStack.clear()
                    navBackStack.add(Destination.Setting.Root)
                },
                onDismiss = {
                    navBackStack.clear()
                    navBackStack.add(Destination.Home)
                },
            )
        }
    }
    entry<Destination.Setting.Root> {
        ParentLocale {
            SettingScreen(
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
