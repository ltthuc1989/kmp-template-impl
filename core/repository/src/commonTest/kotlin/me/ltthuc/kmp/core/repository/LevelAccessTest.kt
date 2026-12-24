package me.ltthuc.kmp.core.repository

import me.ltthuc.kmp.core.model.AppSetting
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Tests [opensLevelFully] — the parent / developer bypass of the sequential progress gate. */
class LevelAccessTest {

    private fun setting(
        plusMode: Boolean = false,
        developerMode: Boolean = false,
        manualUnlocked: Set<String> = emptySet(),
    ) = AppSetting.DEFAULT.copy(
        plusMode = plusMode,
        developerMode = developerMode,
        manualUnlockedLevelIds = manualUnlocked,
    )

    @Test
    fun sequentialGateStaysByDefault() {
        assertFalse(opensLevelFully(setting(), "L2"))
    }

    @Test
    fun parentManualUnlockOpensThatLevelOnly() {
        val s = setting(manualUnlocked = setOf("L2"))
        assertTrue(opensLevelFully(s, "L2"))
        assertFalse(opensLevelFully(s, "L3"))
    }

    @Test
    fun developerModeOpensEverything() {
        assertTrue(opensLevelFully(setting(developerMode = true), "L5"))
    }

    /** Remove ads removes ads, not the pedagogy: buying it must not skip the progress gate. */
    @Test
    fun removeAdsDoesNotSkipTheSequentialGate() {
        assertFalse(opensLevelFully(setting(plusMode = true), "L2"))
    }
}
