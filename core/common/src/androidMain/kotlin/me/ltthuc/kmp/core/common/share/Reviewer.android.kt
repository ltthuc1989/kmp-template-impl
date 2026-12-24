package me.ltthuc.kmp.core.common.share

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.review.testing.FakeReviewManager
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CancellationException

actual class Reviewer(private val context: Context) {
    actual fun openStoreListing() {
        val launcher = AndroidActivityHolder.current ?: context
        val market = Intent(Intent.ACTION_VIEW, Uri.parse(StoreLinks.MARKET_URI))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { launcher.startActivity(market) }.onFailure {
            val web = Intent(Intent.ACTION_VIEW, Uri.parse(StoreLinks.PLAY_STORE_URL))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { launcher.startActivity(web) }
        }
    }

    actual suspend fun requestInAppReview(): Boolean {
        val activity = AndroidActivityHolder.current ?: return false
        return try {
            // Debug builds aren't from Play, so the real manager could only fail there.
            val debuggable = activity.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
            val manager = if (debuggable) FakeReviewManager(activity) else ReviewManagerFactory.create(activity)
            manager.launchReview(activity, manager.requestReview())
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Napier.w(tag = TAG, throwable = e) { "In-app review failed" }
            false
        }
    }

    private companion object {
        const val TAG = "Reviewer"
    }
}
