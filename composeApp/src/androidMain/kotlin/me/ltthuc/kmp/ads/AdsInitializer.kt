package me.ltthuc.kmp.ads

import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration

/**
 * Kids-safe AdMob setup, split in two because they have different timing needs:
 *
 * - [configureKidsSafe] is global, cheap and offline, and only applies to ad requests made
 *   after it. It runs in `onCreate`, before any banner can compose and request an ad.
 *   Tags: child-directed + under age of consent (no personalised ads, no Ad ID) and rating G.
 * - [initialize] starts the SDK (network, adapters). It waits until the setting is known so
 *   parents who already bought a level never start it.
 *
 * The manifest still strips the AD_ID permission; these tags do not depend on it.
 */
object AdsInitializer {

    fun configureKidsSafe() {
        val configuration = RequestConfiguration.Builder()
            .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
            .setTagForUnderAgeOfConsent(RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE)
            .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
            .build()
        MobileAds.setRequestConfiguration(configuration)
    }

    /** [onReady] runs once the SDK has started — the moment to preload the first interstitial. */
    fun initialize(context: Context, onReady: () -> Unit = {}) {
        MobileAds.initialize(context) { onReady() }
    }
}
