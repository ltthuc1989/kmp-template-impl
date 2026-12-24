package me.ltthuc.kmp.ads

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import io.github.aakira.napier.Napier
import me.ltthuc.kmp.core.common.network.NetworkMonitor
import me.ltthuc.kmp.core.common.share.AndroidActivityHolder
import me.ltthuc.kmp.core.model.AppConfig
import me.ltthuc.kmp.core.model.MONETIZATION_ENABLED
import me.ltthuc.kmp.core.repository.AppSettingRepository
import me.ltthuc.kmp.core.ui.ads.InterstitialAdController
import me.ltthuc.kmp.core.ui.ads.interstitialAllowed
import me.ltthuc.kmp.core.ui.ads.interstitialRetryDelayMs
import kotlin.time.TimeSource

/**
 * AdMob interstitial, preloaded so it can open the instant a transition earns it.
 *
 * All calls arrive on the main thread (Activity / composition), which is also what the Mobile
 * Ads SDK requires, so the plain fields need no locking. Requests inherit the kids-safe
 * configuration set in [AdsInitializer.configureKidsSafe].
 */
class AndroidInterstitialAdController(
    private val context: Context,
    private val appConfig: AppConfig,
    private val appSettingRepository: AppSettingRepository,
    private val networkMonitor: NetworkMonitor,
) : InterstitialAdController {

    private var ad: InterstitialAd? = null
    private var loading = false
    private var showing = false
    private var lastShown: TimeSource.Monotonic.ValueTimeMark? = null

    private val mainHandler = Handler(Looper.getMainLooper())
    private var retryAttempt = 0
    private val retry = Runnable { load() }

    private val adsWanted: Boolean
        get() = MONETIZATION_ENABLED && !appSettingRepository.setting.value.hasPrivilege

    /** Called at app start and on transitions: a fresh ask, so the retry budget starts over. */
    override fun preload() {
        if (!adsWanted || ad != null || loading) return
        retryAttempt = 0
        load()
    }

    private fun load() {
        mainHandler.removeCallbacks(retry)
        if (!adsWanted || ad != null || loading) return
        loading = true
        InterstitialAd.load(
            context,
            appConfig.adMobInterstitialAdUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(loaded: InterstitialAd) {
                    loading = false
                    retryAttempt = 0
                    ad = loaded
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loading = false
                    Napier.w(tag = TAG) { "Interstitial load failed: ${error.code} ${error.message}" }
                    scheduleRetry()
                }
            },
        )
    }

    /**
     * Back off and try again, so an ad is usually ready by the next transition. Offline the
     * non-buyer is behind the network gate anyway; retrying would only burn the budget, so the
     * next transition asks again instead.
     */
    private fun scheduleRetry() {
        if (!networkMonitor.isOnline.value) return
        val delayMs = interstitialRetryDelayMs(++retryAttempt) ?: return
        Napier.d(tag = TAG) { "Interstitial retry $retryAttempt in ${delayMs / 1_000}s" }
        mainHandler.postDelayed(retry, delayMs)
    }

    override fun maybeShow() {
        val current = ad
        val activity = AndroidActivityHolder.current
        val allowed = interstitialAllowed(
            monetizationEnabled = MONETIZATION_ENABLED,
            hasPrivilege = appSettingRepository.setting.value.hasPrivilege,
            online = networkMonitor.isOnline.value,
            adReady = current != null && activity != null,
            alreadyShowing = showing,
            millisSinceLastShown = lastShown?.elapsedNow()?.inWholeMilliseconds,
        )
        if (!allowed || current == null || activity == null) {
            // Nothing ready yet: make sure the next transition has one.
            preload()
            return
        }

        showing = true
        ad = null // an InterstitialAd shows once
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastShown = TimeSource.Monotonic.markNow()
            }

            override fun onAdDismissedFullScreenContent() {
                showing = false
                preload()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                showing = false
                Napier.w(tag = TAG) { "Interstitial show failed: ${error.code} ${error.message}" }
                preload()
            }
        }
        current.show(activity)
    }

    private companion object {
        const val TAG = "Interstitial"
    }
}
