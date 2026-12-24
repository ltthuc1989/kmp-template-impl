package me.ltthuc.kmp.core.repository

import me.ltthuc.kmp.core.model.AppSetting
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InternetGateTest {

    private val free = AppSetting.DEFAULT.copy(plusMode = false)
    private val buyer = AppSetting.DEFAULT.copy(plusMode = true)
    private val developer = AppSetting.DEFAULT.copy(developerMode = true)

    @Test
    fun nonBuyerOfflineIsGated() {
        assertTrue(internetGateRequired(free, online = false, monetizationEnabled = true))
    }

    @Test
    fun nonBuyerOnlineIsNotGated() {
        assertFalse(internetGateRequired(free, online = true, monetizationEnabled = true))
    }

    @Test
    fun buyerIsNeverGatedOffline() {
        assertFalse(internetGateRequired(buyer, online = false, monetizationEnabled = true))
    }

    @Test
    fun developerModeIsNeverGated() {
        assertFalse(internetGateRequired(developer, online = false, monetizationEnabled = true))
    }

    /** The cold-start flash: nothing is decided before DataStore has been read. */
    @Test
    fun settingNotLoadedYetIsNotGated() {
        assertFalse(internetGateRequired(null, online = false, monetizationEnabled = true))
    }

    @Test
    fun monetizationOffNeverGates() {
        assertFalse(internetGateRequired(free, online = false, monetizationEnabled = false))
    }
}
