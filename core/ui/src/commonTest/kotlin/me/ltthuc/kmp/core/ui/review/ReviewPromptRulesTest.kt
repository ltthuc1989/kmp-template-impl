package me.ltthuc.kmp.core.ui.review

import me.ltthuc.kmp.core.ui.screen.Destination
import me.ltthuc.kmp.core.ui.screen.Destination.Learning
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReviewPromptRulesTest {

    private fun due(
        openCount: Int = APP_OPENS_PER_REVIEW_PROMPT,
        hasCompletedLesson: Boolean = true,
        screenAllowed: Boolean = true,
        online: Boolean = true,
    ) = reviewPromptDue(openCount, hasCompletedLesson, screenAllowed, online)

    @Test
    fun promptsOnTheThirdOpen() {
        assertFalse(due(openCount = 2))
        assertTrue(due(openCount = 3))
    }

    @Test
    fun noPromptBeforeTheFirstFinishedLesson() {
        assertFalse(due(hasCompletedLesson = false))
    }

    @Test
    fun noPromptOnAScreenThatDoesNotAllowIt() {
        assertFalse(due(screenAllowed = false))
    }

    @Test
    fun noPromptOffline() {
        assertFalse(due(online = false))
    }

    @Test
    fun browsingScreensAllowThePrompt() {
        assertTrue(reviewAllowedOn(Destination.Home))
        assertTrue(reviewAllowedOn(Learning.UnitSelection("L1")))
        assertTrue(reviewAllowedOn(Learning.LessonMap("L1", "U1")))
    }

    @Test
    fun learningAndOtherScreensDoNot() {
        assertFalse(reviewAllowedOn(Learning.Step("L1", "U1", 0, 2)))
        assertFalse(reviewAllowedOn(Learning.LessonComplete("L1", "U1", 0)))
        assertFalse(reviewAllowedOn(Learning.UnitStory("L1", "U1")))
        assertFalse(reviewAllowedOn(Learning.UnitGame("L1", "U1", 0)))
        assertFalse(reviewAllowedOn(Destination.Onboarding))
        assertFalse(reviewAllowedOn(Destination.Paywall(source = "settings")))
    }

    /** Before the nav host has reported anything, e.g. during a cold start's splash. */
    @Test
    fun unknownScreenDoesNotAllowIt() {
        assertFalse(reviewAllowedOn(null))
    }
}
