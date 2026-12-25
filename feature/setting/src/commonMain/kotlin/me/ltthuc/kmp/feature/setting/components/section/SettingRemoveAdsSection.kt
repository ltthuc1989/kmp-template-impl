package me.ltthuc.kmp.feature.setting.components.section

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import me.ltthuc.kmp.core.resource.Res
import me.ltthuc.kmp.core.resource.paywall_buy_remove_ads
import me.ltthuc.kmp.core.resource.paywall_feature_no_ads_desc
import me.ltthuc.kmp.core.resource.paywall_restore
import me.ltthuc.kmp.core.resource.setting_remove_ads_buy
import me.ltthuc.kmp.core.resource.setting_remove_ads_owned
import me.ltthuc.kmp.core.resource.setting_remove_ads_title
import me.ltthuc.kmp.core.ui.theme.isolatedLtr
import me.ltthuc.kmp.feature.setting.components.SettingCard
import me.ltthuc.kmp.feature.setting.components.SettingTitleItem
import org.jetbrains.compose.resources.stringResource

/**
 * The only purchase: Remove ads. Not owned → a buy action (→ paywall, behind the parental gate);
 * owned → "Ads removed" (one-time purchase — never taken back). Restore recovers it on a new
 * device / reinstall (store-account based).
 */
@Composable
internal fun SettingRemoveAdsSection(
    owned: Boolean,
    price: String?,
    onBuy: () -> Unit,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        SettingTitleItem(
            modifier = Modifier.fillMaxWidth(),
            text = Res.string.setting_remove_ads_title,
        )
        SettingCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (owned) {
                            stringResource(Res.string.setting_remove_ads_owned)
                        } else {
                            stringResource(Res.string.setting_remove_ads_title)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(Res.string.paywall_feature_no_ads_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (owned) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    TextButton(onClick = onBuy) {
                        Text(
                            if (price != null) {
                                stringResource(Res.string.paywall_buy_remove_ads, price.isolatedLtr())
                            } else {
                                stringResource(Res.string.setting_remove_ads_buy)
                            },
                        )
                    }
                }
            }
        }
        TextButton(
            onClick = onRestore,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Text(stringResource(Res.string.paywall_restore))
        }
    }
}
