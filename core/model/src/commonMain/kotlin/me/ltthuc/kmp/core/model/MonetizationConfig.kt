package me.ltthuc.kmp.core.model

/**
 * Master monetization gate: the Remove ads IAP and AdMob ads. Content is never gated by it.
 * - `false`: no paywall, no ad SDK init, ad composables render nothing, no internet gate (Mốc 1).
 * - `true`: kids-safe AdMob banner + interstitials, one "Remove ads" purchase, and non-buyers
 *   must be online. Everything is skipped for `AppSetting.hasPrivilege` (bought Remove ads,
 *   or developer mode).
 *
 * Read by BottomBannerAd, InterstitialAdController, RewardedSkipLauncher, MainActivity (SDK
 * init), the internet gate in GrabeeApp, and the Settings Remove ads section.
 */
const val MONETIZATION_ENABLED = true
