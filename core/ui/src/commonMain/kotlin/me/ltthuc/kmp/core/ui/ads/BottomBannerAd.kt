package me.ltthuc.kmp.core.ui.ads

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lexilabs.basic.ads.AdSize
import app.lexilabs.basic.ads.DependsOnGoogleMobileAds
import app.lexilabs.basic.ads.composable.BannerAd
import me.ltthuc.kmp.core.model.AppConfig
import me.ltthuc.kmp.core.model.MONETIZATION_ENABLED
import me.ltthuc.kmp.core.repository.AppSettingRepository
import org.koin.compose.koinInject

/**
 * Standard 320x50 banner pinned to the bottom of navigation screens (Home, LessonMap,
 * UnitSelection). Step screens use the single [SharedBannerAd] instead.
 *
 * Reserves its height before the ad loads so the layout doesn't jump. With
 * [insetNavigationBars] it sits above the navigation bar (the app is edge-to-edge); pass false
 * when something below it already consumes that inset. Parents who bought Remove ads
 * (`hasPrivilege`) see no banner; the setting is a flow, so it disappears right after purchase.
 */
@OptIn(DependsOnGoogleMobileAds::class)
@Composable
fun BottomBannerAd(modifier: Modifier = Modifier, insetNavigationBars: Boolean = true) {
    if (!MONETIZATION_ENABLED) return
    val appSettingRepository: AppSettingRepository = koinInject()
    val setting by appSettingRepository.setting.collectAsStateWithLifecycle()
    if (setting.hasPrivilege) return

    val appConfig: AppConfig = koinInject()
    Box(
        modifier = modifier
            .then(if (insetNavigationBars) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier)
            .fillMaxWidth()
            .height(BANNER_HEIGHT_DP.dp),
        contentAlignment = Alignment.Center,
    ) {
        BannerAd(
            adUnitId = appConfig.adMobBannerAdUnitId,
            adSize = AdSize.BANNER,
        )
    }
}

private const val BANNER_HEIGHT_DP = 50
