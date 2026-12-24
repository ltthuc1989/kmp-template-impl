package me.ltthuc.kmp.core.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import me.ltthuc.kmp.core.model.AppSetting

/**
 * Answers "does every unit of this level open at once?" — the parent (or developer mode)
 * removed the sequential progress gate.
 *
 * There is no payment gate any more: all content is free for everyone, the only product is
 * Remove ads (see `SubscriptionPlan`), and it never changes what can be opened.
 */
class LevelAccess(
    private val appSettingRepository: AppSettingRepository,
) {
    fun isOpenedFully(levelId: String): Flow<Boolean> =
        appSettingRepository.setting
            .map { opensLevelFully(it, levelId) }
            .distinctUntilChanged()

    /**
     * Same rule, evaluated against a snapshot the caller already collected. Use inside an
     * existing `combine` over [AppSettingRepository.setting].
     */
    fun isOpenedFully(setting: AppSetting, levelId: String): Boolean =
        opensLevelFully(setting, levelId)
}

/** Pure rule, kept top-level so it can be tested without a DataStore. */
internal fun opensLevelFully(setting: AppSetting, levelId: String): Boolean =
    setting.developerMode || levelId in setting.manualUnlockedLevelIds
