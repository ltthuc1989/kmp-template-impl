package me.ltthuc.kmp.core.ui.ads

import me.ltthuc.kmp.core.ui.screen.Destination

/**
 * Full-screen ads at the learning-flow transitions. One instance per process (Koin).
 *
 * Triggered from one place — the nav host, on every change of the top destination — rather
 * than from each screen's buttons: the Close button, the system back gesture and "lesson done"
 * all end up as the same back-stack change, so watching the stack catches every path to the
 * Lesson Map without each screen remembering to ask. See [interstitialTriggered].
 */
interface InterstitialAdController {
    /** Fetch the next ad in the background so [maybeShow] never makes the child wait. */
    fun preload()

    /**
     * Show the preloaded ad if every rule allows it (see [interstitialAllowed]); otherwise do
     * nothing. Never blocks: no ad ready means no ad, not a wait.
     */
    fun maybeShow()
}

/** Platforms without ads (iOS for now). */
object NoOpInterstitialAdController : InterstitialAdController {
    override fun preload() = Unit
    override fun maybeShow() = Unit
}

/**
 * Does moving the top of the back stack from [from] to [to] earn an interstitial?
 *
 * 1. Back to the Lesson Map from inside a lesson, story or game — finishing a lesson, tapping
 *    Close, or the system back gesture.
 * 2. Into the Story (last lesson done, or the Story card on the Lesson Map).
 * 3. Story → Game.
 * 4. "Next lesson" on the lesson-complete screen.
 *
 * Not: Lesson Map → Mini Games directly, game → next game, step → step, or app start (`from`
 * is null when the stack is first restored).
 */
fun interstitialTriggered(from: Destination?, to: Destination?): Boolean = when (to) {
    is Destination.Learning.LessonMap ->
        from is Destination.Learning.Step ||
            from is Destination.Learning.LessonComplete ||
            from is Destination.Learning.UnitStory ||
            from is Destination.Learning.UnitGame
    is Destination.Learning.UnitStory ->
        from is Destination.Learning.Step || from is Destination.Learning.LessonMap
    is Destination.Learning.UnitGame -> from is Destination.Learning.UnitStory
    is Destination.Learning.Step -> from is Destination.Learning.LessonComplete
    else -> false
}

/** Minimum gap between two interstitials, so back-to-back transitions show one ad, not two. */
const val INTERSTITIAL_COOLDOWN_MS: Long = 60_000L

/** Retries after a failed load before waiting for the next transition to ask again. */
const val INTERSTITIAL_MAX_RETRIES: Int = 6

/**
 * Delay before retry [attempt] (1-based) after a failed load: 2, 4, 8, 16, 32, then 64 s, the
 * backoff in AppLovin's MAX samples. Null once [INTERSTITIAL_MAX_RETRIES] are used up, so an
 * ad unit with no fill stops costing requests (~2 min of retries at most).
 */
fun interstitialRetryDelayMs(attempt: Int): Long? =
    if (attempt in 1..INTERSTITIAL_MAX_RETRIES) 1_000L shl attempt else null

/**
 * The rules that must all hold before an ad is shown. Pure so it can be tested.
 *
 * @param millisSinceLastShown null when no ad was shown yet in this process
 */
@Suppress("LongParameterList")
fun interstitialAllowed(
    monetizationEnabled: Boolean,
    hasPrivilege: Boolean,
    online: Boolean,
    adReady: Boolean,
    alreadyShowing: Boolean,
    millisSinceLastShown: Long?,
    cooldownMs: Long = INTERSTITIAL_COOLDOWN_MS,
): Boolean = monetizationEnabled &&
    !hasPrivilege &&
    online &&
    adReady &&
    !alreadyShowing &&
    (millisSinceLastShown == null || millisSinceLastShown >= cooldownMs)
