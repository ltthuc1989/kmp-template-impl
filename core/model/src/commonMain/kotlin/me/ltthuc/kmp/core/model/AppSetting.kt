package me.ltthuc.kmp.core.model

import kotlinx.serialization.Serializable

@Serializable
data class AppSetting(
    val id: String,
    val theme: Theme,
    // UI language. System = follow device locale; English/Vietnamese force a specific UI language.
    val language: Language = Language.System,
    val appThemePalette: AppThemePalette,
    // Bought "Remove ads" (the only product). Synced from the RevenueCat entitlement and
    // persisted, so a buyer stays ad-free and ungated offline. Content never depends on it.
    val plusMode: Boolean,
    val developerMode: Boolean,
    // Levels a parent has chosen to open fully (skip the sequential progress gate).
    val manualUnlockedLevelIds: Set<String> = emptySet(),
    val hasSeenOnboarding: Boolean,
    val practiceRoundMultiplier: Float = 1f,
    val showSpeakButton: Boolean = false,
    // UI sound effects (chime/click/lesson_complete).
    val sfxEnabled: Boolean = true,
    // Voice praise / nudge ("Great job!", "Try again!"). MUST NOT gate lesson phoneme audio.
    val voiceEnabled: Boolean = true,
    // Background music loop (Home/UnitSelection).
    val musicEnabled: Boolean = true,
    // Khan Kids-style master mute. Overrides the three flags above when true.
    val globalMuted: Boolean = false,
    // Restore-on-relaunch: the last screen the user was on (+ its level/unit context).
    val lastScreen: LastScreen = LastScreen.NONE,
    val lastLevelId: String = "",
    val lastUnitId: String = "",
) {
    val hasPrivilege get() = plusMode || developerMode

    /** Which screen the user was last on — used to restore the right backstack on app relaunch. */
    enum class LastScreen { NONE, LEVEL_LIST, UNIT_LIST, LESSON_MAP }

    companion object {
        val DEFAULT = AppSetting(
            id = "",
            theme = Theme.System,
            appThemePalette = AppThemePalette.PlayfulMentor,
            plusMode = false,
            developerMode = false,
            hasSeenOnboarding = false,
            practiceRoundMultiplier = 1f,
        )
    }
}
