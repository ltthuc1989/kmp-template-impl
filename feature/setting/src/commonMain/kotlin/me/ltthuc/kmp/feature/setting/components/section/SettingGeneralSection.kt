package me.ltthuc.kmp.feature.setting.components.section

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import me.ltthuc.kmp.core.model.Language
import me.ltthuc.kmp.core.resource.Res
import me.ltthuc.kmp.core.resource.setting_general
import me.ltthuc.kmp.core.resource.setting_language
import me.ltthuc.kmp.feature.setting.components.SettingCard
import me.ltthuc.kmp.feature.setting.components.SettingLanguageDialog
import me.ltthuc.kmp.feature.setting.components.SettingTextItem
import me.ltthuc.kmp.feature.setting.components.SettingTitleItem
import me.ltthuc.kmp.feature.setting.components.label
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingGeneralSection(
    language: Language,
    onLanguageChanged: (Language) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLanguages by rememberSaveable { mutableStateOf(false) }

    Column(modifier) {
        SettingTitleItem(
            modifier = Modifier.fillMaxWidth(),
            text = Res.string.setting_general,
        )

        SettingCard {
            SettingTextItem(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(Res.string.setting_language),
                description = language.label(),
                onClick = { showLanguages = true },
            )
        }
    }

    if (showLanguages) {
        SettingLanguageDialog(
            selected = language,
            onSelect = {
                showLanguages = false
                onLanguageChanged(it)
            },
            onDismissRequest = { showLanguages = false },
        )
    }
}
