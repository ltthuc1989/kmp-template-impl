package me.ltthuc.kmp.core.datasource

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import me.ltthuc.kmp.core.datasource.helper.PreferenceHelper

/**
 * App opens counted towards the next review prompt. Kept apart from [AppSettingDataSource]: this
 * is written on every open, and each write to the setting store re-emits to the whole UI tree.
 */
class ReviewPromptDataSource(
    preferenceHelper: PreferenceHelper,
    private val ioDispatcher: CoroutineDispatcher,
) {
    private val preference = preferenceHelper.create(PreferencesName.REVIEW_PROMPT)
    private val openCountKey = intPreferencesKey("open_count")

    /** Counts one open, stopping at [max], and returns the new count. */
    suspend fun recordOpen(max: Int): Int = withContext(ioDispatcher) {
        val updated = preference.edit { prefs ->
            prefs[openCountKey] = ((prefs[openCountKey] ?: 0) + 1).coerceAtMost(max)
        }
        updated[openCountKey] ?: 0
    }

    suspend fun resetOpenCount() = withContext(ioDispatcher) {
        preference.edit { it[openCountKey] = 0 }
        Unit
    }
}
