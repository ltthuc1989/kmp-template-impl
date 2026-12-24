package me.ltthuc.kmp.core.model

/**
 * App build-time configuration. Holds version info, developer PIN,
 * platform-specific subscription API keys, and AdMob ad unit IDs.
 *
 * Ad unit IDs are already resolved to Google's test IDs for debug builds (see AppModule),
 * so callers never pick between test and real themselves.
 */
data class AppConfig(
    val versionName: String,
    val versionCode: Int,
    val developerPin: String,
    val purchaseAndroidApiKey: String?,
    val purchaseIosApiKey: String?,
    val adMobBannerAdUnitId: String,
    val adMobInterstitialAdUnitId: String,
    val adMobRewardedAdUnitId: String,
)

/**
 * Google's public test ad unit IDs (https://developers.google.com/admob/android/test-ads).
 * Always safe to load and click, unlike real IDs on a dev device.
 */
object AdMobTestIds {
    const val BANNER = "ca-app-pub-3940256099942544/6300978111"
    const val INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED = "ca-app-pub-3940256099942544/5224354917"
}
