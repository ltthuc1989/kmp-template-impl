package me.ltthuc.kmp.core.ui.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// iOS builds are on hold; a per-screen banner keeps it working until the shared view is ported.
@Composable
actual fun SharedBannerAd(modifier: Modifier) {
    BottomBannerAd(modifier = modifier, insetNavigationBars = false)
}
