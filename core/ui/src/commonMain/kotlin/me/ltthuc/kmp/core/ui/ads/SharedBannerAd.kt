package me.ltthuc.kmp.core.ui.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The one 320x50 banner shared by every step screen, in a slot under the step progress bar.
 *
 * Step screens change every 10-30 s, so a banner per screen would mostly be torn down before
 * it was seen: lots of requests, few impressions, and a blank 50dp box on every step. Instead
 * one ad view moves from screen to screen and is never reloaded by the app; AdMob refreshes it
 * on the ad unit's own schedule (AdMob console: "Google optimized", or a custom 30-150 s).
 *
 * It pauses whenever no step screen is showing or the app is in the background, so it never
 * refreshes off screen. Hidden for `hasPrivilege` (Remove ads owned, or developer mode).
 */
@Composable
expect fun SharedBannerAd(modifier: Modifier = Modifier)
