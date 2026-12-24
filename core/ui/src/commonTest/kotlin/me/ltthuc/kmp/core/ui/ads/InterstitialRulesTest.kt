package me.ltthuc.kmp.core.ui.ads

import me.ltthuc.kmp.core.ui.screen.Destination.Learning
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InterstitialRulesTest {

    private val map = Learning.LessonMap("L1", "U1")
    private val step = Learning.Step("L1", "U1", 0, 2)
    private val done = Learning.LessonComplete("L1", "U1", 0)
    private val story = Learning.UnitStory("L1", "U1")
    private val game = Learning.UnitGame("L1", "U1", 0)
    private val nextGame = Learning.UnitGame("L1", "U1", 1)

    // region transitions

    @Test
    fun backToLessonMapFromInsideTheFlowTriggers() {
        assertTrue(interstitialTriggered(step, map)) // Close / system back / tracing done
        assertTrue(interstitialTriggered(done, map)) // "Back to lessons"
        assertTrue(interstitialTriggered(story, map))
        assertTrue(interstitialTriggered(game, map))
    }

    @Test
    fun enteringTheStoryTriggers() {
        assertTrue(interstitialTriggered(step, story)) // last lesson finished
        assertTrue(interstitialTriggered(map, story)) // Story card
    }

    @Test
    fun storyToGameTriggers() {
        assertTrue(interstitialTriggered(story, game))
    }

    @Test
    fun nextLessonTriggers() {
        assertTrue(interstitialTriggered(done, Learning.Step("L1", "U1", 1, 0)))
    }

    @Test
    fun transitionsTheUserDidNotAskForDoNotTrigger() {
        assertFalse(interstitialTriggered(map, game)) // Mini Games straight from the map
        assertFalse(interstitialTriggered(game, nextGame))
        assertFalse(interstitialTriggered(step, Learning.Step("L1", "U1", 0, 3)))
        assertFalse(interstitialTriggered(map, step)) // starting a lesson
        assertFalse(interstitialTriggered(Learning.UnitSelection("L1"), map))
    }

    @Test
    fun restoringTheStackAtStartupDoesNotTrigger() {
        assertFalse(interstitialTriggered(null, map))
    }

    // endregion

    // region rules

    private fun allowed(
        hasPrivilege: Boolean = false,
        online: Boolean = true,
        adReady: Boolean = true,
        alreadyShowing: Boolean = false,
        sinceLast: Long? = null,
    ) = interstitialAllowed(
        monetizationEnabled = true,
        hasPrivilege = hasPrivilege,
        online = online,
        adReady = adReady,
        alreadyShowing = alreadyShowing,
        millisSinceLastShown = sinceLast,
    )

    @Test
    fun firstAdOfTheSessionIsAllowed() {
        assertTrue(allowed())
    }

    @Test
    fun removeAdsBuyersNeverSeeOne() {
        assertFalse(allowed(hasPrivilege = true))
    }

    @Test
    fun noAdWhenNothingIsLoadedOrOffline() {
        assertFalse(allowed(adReady = false))
        assertFalse(allowed(online = false))
    }

    /** A double tap must not stack a second ad on the first. */
    @Test
    fun noSecondAdWhileOneIsOpen() {
        assertFalse(allowed(alreadyShowing = true))
    }

    @Test
    fun cooldownSuppressesBackToBackTransitions() {
        assertFalse(allowed(sinceLast = INTERSTITIAL_COOLDOWN_MS - 1))
        assertTrue(allowed(sinceLast = INTERSTITIAL_COOLDOWN_MS))
    }

    @Test
    fun monetizationOffNeverShows() {
        assertFalse(
            interstitialAllowed(
                monetizationEnabled = false,
                hasPrivilege = false,
                online = true,
                adReady = true,
                alreadyShowing = false,
                millisSinceLastShown = null,
            ),
        )
    }

    // endregion

    // region retry

    @Test
    fun retryDelayDoublesUpToOneMinute() {
        val delays = (1..INTERSTITIAL_MAX_RETRIES).map(::interstitialRetryDelayMs)
        assertEquals(listOf(2_000L, 4_000L, 8_000L, 16_000L, 32_000L, 64_000L), delays)
    }

    @Test
    fun noRetryOutsideTheBudget() {
        assertNull(interstitialRetryDelayMs(0))
        assertNull(interstitialRetryDelayMs(INTERSTITIAL_MAX_RETRIES + 1))
    }

    // endregion
}
