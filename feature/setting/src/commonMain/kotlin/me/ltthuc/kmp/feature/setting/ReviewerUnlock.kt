package me.ltthuc.kmp.feature.setting

/**
 * Hidden "act as a buyer for review" affordance.
 *
 * Google Play's App access declaration requires a way for a reviewer to reach anything sitting
 * behind a purchase — here the ad-free, offline experience of Remove ads (all content is free).
 * This app has no accounts, so there is no test login to hand over: instead the version line in
 * the Settings footer opens the PIN prompt after [REVIEWER_UNLOCK_TAPS] quick taps, and the PIN
 * goes into the App access instructions.
 *
 * Deliberately NOT developer mode. That flag also reports every unit as Completed and reveals
 * levels whose content has not shipped (`LevelRepository.LAUNCHED_PREMIUM_LEVELS`) — a reviewer
 * would land in empty screens. Setting `plusMode` instead shows the app exactly as a paying
 * parent sees it.
 *
 * The rules live here as pure functions so they are testable without Compose or a DataStore
 * (playbook R7).
 */

/** Taps on the version line that open the PIN prompt. */
internal const val REVIEWER_UNLOCK_TAPS = 7

/** A tap later than this after the previous one starts the count over. */
internal const val REVIEWER_TAP_WINDOW_MS = 3_000L

/**
 * Tap counter with a decay window, so taps spread across a long visit to Settings never add up
 * into an unlock prompt nobody asked for.
 *
 * @param sinceLastTapMillis time since the previous tap; pass [Long.MAX_VALUE] for the first one.
 */
internal fun advanceTapCount(
    previous: Int,
    sinceLastTapMillis: Long,
    windowMillis: Long = REVIEWER_TAP_WINDOW_MS,
): Int = if (sinceLastTapMillis > windowMillis) 1 else previous + 1

/** What a correct PIN did. Kept as a type so the result dialog has one place to read from. */
internal sealed interface ReviewerUnlockOutcome {
    /** Remove ads granted: no ads, no internet gate — exactly as after a purchase. */
    data object Unlocked : ReviewerUnlockOutcome
}
