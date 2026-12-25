package me.ltthuc.kmp.feature.setting.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import me.ltthuc.kmp.core.model.Language
import me.ltthuc.kmp.core.resource.Res
import me.ltthuc.kmp.core.resource.common_cancel
import me.ltthuc.kmp.core.resource.language_system
import me.ltthuc.kmp.core.resource.setting_language_description
import org.jetbrains.compose.resources.stringResource

/** Single-choice list of every app language, opened on the current one. */
@Composable
internal fun SettingLanguageDialog(
    selected: Language,
    onSelect: (Language) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(Res.string.setting_language_description)) },
        text = {
            LazyColumn(state = rememberLazyListState(initialFirstVisibleItemIndex = selected.ordinal)) {
                items(Language.entries) { language ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(
                                selected = language == selected,
                                role = Role.RadioButton,
                                onClick = { onSelect(language) },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RadioButton(selected = language == selected, onClick = null)
                        Text(text = language.label(), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) { Text(stringResource(Res.string.common_cancel)) }
        },
    )
}

@Composable
internal fun Language.label(): String =
    if (this == Language.System) stringResource(Res.string.language_system) else nativeName
