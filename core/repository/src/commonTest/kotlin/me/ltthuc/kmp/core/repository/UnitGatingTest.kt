package me.ltthuc.kmp.core.repository

import me.ltthuc.kmp.core.model.UnitStatus
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Tests the per-unit decision ([decideUnitStatus]). The only gate is sequential progress —
 * there is no payment gate (every unit is free; Remove ads only removes ads).
 */
class UnitGatingTest {

    private fun status(
        isCompleted: Boolean = false,
        isActive: Boolean = false,
        prevCompleted: Boolean = false,
        developerMode: Boolean = false,
        levelOpenedFully: Boolean = false,
    ) = decideUnitStatus(
        isActive = isActive,
        isCompleted = isCompleted,
        prevCompleted = prevCompleted,
        developerMode = developerMode,
        levelOpenedFully = levelOpenedFully,
    )

    @Test
    fun activeUnitIsActive() {
        assertEquals(UnitStatus.Active, status(isActive = true))
    }

    @Test
    fun laterUnitsFollowTheSequentialGateWithNoPaywall() {
        assertEquals(UnitStatus.Locked, status(prevCompleted = false))
        assertEquals(UnitStatus.Unlocked, status(prevCompleted = true))
    }

    @Test
    fun completedStaysCompleted() {
        assertEquals(UnitStatus.Completed, status(isCompleted = true))
    }

    @Test
    fun openedFullyDropsTheSequentialGate() {
        assertEquals(UnitStatus.Unlocked, status(prevCompleted = false, levelOpenedFully = true))
    }

    @Test
    fun developerModeForcesCompleted() {
        assertEquals(UnitStatus.Completed, status(developerMode = true))
    }
}
