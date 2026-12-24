package me.ltthuc.kmp.feature.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import me.ltthuc.kmp.core.common.share.Reviewer
import me.ltthuc.kmp.core.common.share.Sharer
import me.ltthuc.kmp.core.common.share.StoreLinks
import me.ltthuc.kmp.core.model.AppThemePalette
import me.ltthuc.kmp.core.model.Language
import me.ltthuc.kmp.core.model.Theme
import me.ltthuc.kmp.core.repository.AppSettingRepository
import me.ltthuc.kmp.core.repository.BillingRepository
import me.ltthuc.kmp.core.repository.ContentPackRepository
import me.ltthuc.kmp.core.repository.ProgressResetRepository

class SettingViewModel(
    private val repository: AppSettingRepository,
    private val sharer: Sharer,
    private val reviewer: Reviewer,
    private val progressResetRepository: ProgressResetRepository,
    private val billingRepository: BillingRepository,
    private val contentPackRepository: ContentPackRepository,
) : ViewModel() {
    val setting = repository.setting

    /**
     * Result of the last reviewer / QA unlock, or null when there is nothing to report.
     * Exists so the attempt can never end in a screen that looks unchanged (playbook R1).
     */
    private val _unlockResult = MutableStateFlow<ReviewerUnlockOutcome?>(null)
    internal val unlockResult: StateFlow<ReviewerUnlockOutcome?> = _unlockResult.asStateFlow()

    /** Localized Remove ads price from the store / fake billing; null until known or unavailable. */
    private val _removeAdsPrice = MutableStateFlow<String?>(null)
    val removeAdsPrice: StateFlow<String?> = _removeAdsPrice.asStateFlow()

    init {
        viewModelScope.launch {
            _removeAdsPrice.value = runCatching { billingRepository.getRemoveAdsPrice() }
                .getOrNull()
        }
    }

    fun setTheme(theme: Theme) {
        viewModelScope.launch {
            repository.setTheme(theme)
        }
    }

    fun setLanguage(language: Language) {
        viewModelScope.launch {
            repository.setLanguage(language)
        }
    }

    fun setAppThemePalette(palette: AppThemePalette) {
        viewModelScope.launch {
            repository.setAppThemePalette(palette)
        }
    }

    fun setDeveloperMode(developerMode: Boolean) {
        viewModelScope.launch {
            repository.setDeveloperMode(developerMode)
        }
    }

    fun setShowSpeakButton(value: Boolean) {
        viewModelScope.launch {
            repository.setShowSpeakButton(value)
        }
    }

    fun setSfxEnabled(value: Boolean) {
        viewModelScope.launch { repository.setSfxEnabled(value) }
    }

    fun setVoiceEnabled(value: Boolean) {
        viewModelScope.launch { repository.setVoiceEnabled(value) }
    }

    fun setMusicEnabled(value: Boolean) {
        viewModelScope.launch { repository.setMusicEnabled(value) }
    }

    /** Opens the native share sheet with the localized [invite] plus the store link. */
    fun shareApp(invite: String) {
        sharer.shareText("$invite\n${StoreLinks.PLAY_STORE_URL}")
    }

    /** Opens the store listing so the parent can leave a rating. */
    fun rateApp() {
        reviewer.openStoreListing()
    }

    /** Restores Remove ads from the store (account-based; no re-charge). */
    fun restorePurchases() {
        viewModelScope.launch { billingRepository.restore() }
    }

    /**
     * QA: forget Remove ads so ads + the internet gate can be walked again. Developer mode hides
     * both, so the way to exercise the real flow is to reset here, switch developer mode off, and
     * buy through the (fake) paywall.
     */
    fun resetPurchases() {
        viewModelScope.launch { repository.setPlusMode(false) }
    }

    /**
     * QA + store reviewer: act as a Remove ads buyer without developer mode.
     *
     * Developer mode is too blunt to test with — it also reports every unit as Completed, so the
     * sequential gate and the progress bar stop behaving like they will for a real user. Setting
     * `plusMode` changes only the one thing a purchase would change.
     */
    fun grantRemoveAds() {
        viewModelScope.launch {
            repository.setPlusMode(true)
            Napier.i(tag = TAG) { "Remove ads granted without purchase (reviewer / QA)" }
            _unlockResult.value = ReviewerUnlockOutcome.Unlocked
        }
    }

    /** Dismisses the unlock result dialog. */
    fun clearUnlockResult() {
        _unlockResult.value = null
    }

    /** QA: delete downloaded lesson content so the download flow starts from zero again. */
    fun deleteDownloadedContent() {
        viewModelScope.launch { contentPackRepository.deleteAll() }
    }

    fun resetProgress(onDone: () -> Unit) {
        viewModelScope.launch {
            progressResetRepository.resetAllProgress()
            onDone()
        }
    }

    private companion object {
        const val TAG = "SettingViewModel"
    }
}
