package me.ltthuc.kmp.feature.learningpath.step.common

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BannerFitsTest {
    @Test
    fun shows_from_the_threshold_up() {
        assertTrue(bannerFits(720.dp))
        assertTrue(bannerFits(850.dp))
    }

    @Test
    fun hidden_just_below_the_threshold_and_on_small_phones() {
        assertFalse(bannerFits(719.dp))
        assertFalse(bannerFits(568.dp)) // 640dp phone minus status bar and 3-button nav
        assertFalse(bannerFits(0.dp)) // window not measured yet
    }

    @Test
    fun a_taller_screen_can_ask_for_more_room() {
        assertFalse(bannerFits(724.dp, minHeight = 800.dp))
        assertTrue(bannerFits(800.dp, minHeight = 800.dp))
    }
}
