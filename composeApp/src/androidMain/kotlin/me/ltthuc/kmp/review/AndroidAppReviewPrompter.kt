package me.ltthuc.kmp.review

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.ltthuc.kmp.core.common.network.NetworkMonitor
import me.ltthuc.kmp.core.common.share.AndroidActivityHolder
import me.ltthuc.kmp.core.common.share.Reviewer
import me.ltthuc.kmp.core.datasource.ReviewPromptDataSource
import me.ltthuc.kmp.core.repository.LessonProgressRepository
import me.ltthuc.kmp.core.ui.review.APP_OPENS_PER_REVIEW_PROMPT
import me.ltthuc.kmp.core.ui.review.AppReviewPrompter
import me.ltthuc.kmp.core.ui.review.reviewAllowedOn
import me.ltthuc.kmp.core.ui.review.reviewPromptDue
import me.ltthuc.kmp.core.ui.screen.Destination

/**
 * Counts process foregrounds, not Activity resumes: closing an interstitial, the purchase sheet
 * and the review card itself all resume the Activity without the app ever having left.
 *
 * All calls arrive on the main thread, so the plain fields need no locking.
 */
class AndroidAppReviewPrompter(
    private val reviewer: Reviewer,
    private val dataSource: ReviewPromptDataSource,
    private val lessonProgress: LessonProgressRepository,
    private val networkMonitor: NetworkMonitor,
) : AppReviewPrompter, DefaultLifecycleObserver {

    private var installed = false
    private var topDestination: Destination? = null
    private var job: Job? = null

    override fun install() {
        if (installed) return
        installed = true
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onScreenChanged(destination: Destination?) {
        topDestination = destination
    }

    override fun onStart(owner: LifecycleOwner) {
        if (job?.isActive == true) return
        job = owner.lifecycleScope.launch {
            delay(SETTLE_MS)
            // From here on, leaving the app must not undo the count or abandon a card on screen.
            withContext(NonCancellable) { onOpen() }
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        job?.cancel()
    }

    private suspend fun onOpen() {
        // Something of ours still covers the app, e.g. back from an ad's link with the ad open.
        val host = AndroidActivityHolder.current as? LifecycleOwner
        if (host?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) != true) return

        val openCount = dataSource.recordOpen(max = APP_OPENS_PER_REVIEW_PROMPT)
        val due = reviewPromptDue(
            openCount = openCount,
            hasCompletedLesson = lessonProgress.hasCompletedAny(),
            screenAllowed = reviewAllowedOn(topDestination),
            online = networkMonitor.isOnline.value,
        )
        Napier.d(tag = TAG) { "Open counted: $openCount, due=$due, screen=$topDestination" }
        if (!due) return

        val requested = reviewer.requestInAppReview()
        Napier.d(tag = TAG) { "Review requested: $requested" }
        if (requested) dataSource.resetOpenCount()
    }

    private companion object {
        const val TAG = "AppReviewPrompter"

        // Lets the window settle, and doesn't count a quick flick in and out of the app.
        const val SETTLE_MS = 1_500L
    }
}
