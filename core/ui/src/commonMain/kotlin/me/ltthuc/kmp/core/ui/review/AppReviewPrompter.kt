package me.ltthuc.kmp.core.ui.review

import me.ltthuc.kmp.core.ui.screen.Destination

/**
 * Offers the platform's review card every few app opens. One instance per process (Koin).
 *
 * The card can appear in front of the child, so it never interrupts learning: see
 * [reviewAllowedOn]. A moment that doesn't qualify keeps its count and tries again on the next
 * open. There is no date limit and no "already rated" flag: the platform limits how often the
 * card really shows, and doesn't tell the app whether it showed or the user rated.
 */
interface AppReviewPrompter {
    /** Start counting app opens. Only the first call has any effect. */
    fun install()

    /** Tell the prompter which screen is on top, from the nav host. */
    fun onScreenChanged(destination: Destination?)
}

/** Platforms without the prompt (iOS for now). */
object NoOpAppReviewPrompter : AppReviewPrompter {
    override fun install() = Unit
    override fun onScreenChanged(destination: Destination?) = Unit
}

/** App opens that earn a prompt. */
const val APP_OPENS_PER_REVIEW_PROMPT: Int = 3

/** The browsing screens: not in the middle of a lesson, story or game. */
fun reviewAllowedOn(destination: Destination?): Boolean = when (destination) {
    Destination.Home,
    is Destination.Learning.UnitSelection,
    is Destination.Learning.LessonMap,
    -> true
    else -> false
}

/** The rules that must all hold before asking for the card. Pure so it can be tested. */
fun reviewPromptDue(
    openCount: Int,
    hasCompletedLesson: Boolean,
    screenAllowed: Boolean,
    online: Boolean,
): Boolean = openCount >= APP_OPENS_PER_REVIEW_PROMPT &&
    hasCompletedLesson &&
    screenAllowed &&
    online
