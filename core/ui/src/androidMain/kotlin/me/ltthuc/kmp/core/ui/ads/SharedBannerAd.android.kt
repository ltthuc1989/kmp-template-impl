package me.ltthuc.kmp.core.ui.ads

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import io.github.aakira.napier.Napier
import me.ltthuc.kmp.core.model.AppConfig
import me.ltthuc.kmp.core.model.MONETIZATION_ENABLED
import me.ltthuc.kmp.core.repository.AppSettingRepository
import org.koin.compose.koinInject

@Composable
actual fun SharedBannerAd(modifier: Modifier) {
    if (!MONETIZATION_ENABLED) return
    val appSettingRepository: AppSettingRepository = koinInject()
    val setting by appSettingRepository.setting.collectAsStateWithLifecycle()
    if (setting.hasPrivilege) {
        DisposableEffect(Unit) {
            SharedBanner.destroy()
            onDispose {}
        }
        return
    }

    val appConfig: AppConfig = koinInject()
    val lifecycleOwner = LocalLifecycleOwner.current
    val slot = remember { SlotRef() }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> slot.view?.let(SharedBanner::pauseIn)
                Lifecycle.Event.ON_RESUME -> slot.view?.let(SharedBanner::resumeIn)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(
        modifier = modifier.fillMaxWidth().height(BANNER_HEIGHT_DP.dp),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { context ->
                FrameLayout(context).also {
                    slot.view = it
                    SharedBanner.attach(it, appConfig.adMobBannerAdUnitId)
                }
            },
            onRelease = {
                SharedBanner.detach(it)
                slot.view = null
            },
        )
    }
}

/** This screen's slot, shared between the view factory and the lifecycle observer. */
private class SlotRef {
    var view: FrameLayout? = null
}

/**
 * Owns the single AdView. Main thread only (composition and lifecycle callbacks), as the
 * Mobile Ads SDK requires, so the fields need no locking.
 *
 * During a screen transition the incoming screen attaches before the outgoing one is released,
 * so [attach] takes the view from its old slot and [detach] only acts on the slot that still
 * holds it. The outgoing screen just shows an empty 50dp box while it slides away.
 */
private object SharedBanner {
    private const val TAG = "SharedBanner"

    private var adView: AdView? = null
    private var paused = false

    fun attach(slot: FrameLayout, adUnitId: String) {
        val current = adView?.takeIf { it.context === slot.context && it.adUnitId == adUnitId }
            ?: create(slot, adUnitId)
        (current.parent as? ViewGroup)?.removeView(current)
        slot.addView(current)
        resume(current)
    }

    fun detach(slot: FrameLayout) {
        val current = adView ?: return
        if (current.parent !== slot) return
        slot.removeView(current)
        pause(current)
    }

    fun pauseIn(slot: FrameLayout) {
        adView?.takeIf { it.parent === slot }?.let(::pause)
    }

    fun resumeIn(slot: FrameLayout) {
        adView?.takeIf { it.parent === slot }?.let(::resume)
    }

    fun destroy() {
        val current = adView ?: return
        (current.parent as? ViewGroup)?.removeView(current)
        current.destroy()
        adView = null
        paused = false
    }

    private fun create(slot: FrameLayout, adUnitId: String): AdView {
        // The old view belongs to a destroyed activity (or another unit id): drop it.
        destroy()
        return AdView(slot.context).also { view ->
            view.adUnitId = adUnitId
            view.setAdSize(AdSize.BANNER)
            view.adListener = object : AdListener() {
                override fun onAdLoaded() {
                    Napier.d(tag = TAG) { "Shared banner loaded" }
                }

                // No retry here: the SDK retries a failed banner itself (about every 60 s, while
                // visible). A second retry of ours would request faster than the 30 s floor.
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Napier.w(tag = TAG) { "Shared banner load failed: ${error.code} ${error.message}" }
                }
            }
            adView = view
            // The only request the app makes; refreshes and retries belong to the SDK.
            // Requests inherit the kids-safe RequestConfiguration set at app start.
            view.loadAd(AdRequest.Builder().build())
        }
    }

    private fun pause(view: AdView) {
        if (paused) return
        view.pause()
        paused = true
    }

    private fun resume(view: AdView) {
        if (!paused) return
        view.resume()
        paused = false
    }
}

private const val BANNER_HEIGHT_DP = 50
