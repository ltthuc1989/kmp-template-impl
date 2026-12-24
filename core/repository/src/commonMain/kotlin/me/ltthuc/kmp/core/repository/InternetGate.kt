package me.ltthuc.kmp.core.repository

import me.ltthuc.kmp.core.model.AppSetting
import me.ltthuc.kmp.core.model.MONETIZATION_ENABLED

/**
 * Must the app be blocked until the device is online?
 *
 * Non-buyers see ads, and ads need the network — so for them the app only runs online. Buyers
 * of Remove ads (and developer mode, via `hasPrivilege`) are never gated. [setting] is null until
 * DataStore is read: no decision is taken on a user we have not loaded yet, otherwise an offline
 * buyer would see the gate flash on the `AppSetting.DEFAULT` frame.
 */
fun internetGateRequired(
    setting: AppSetting?,
    online: Boolean,
    monetizationEnabled: Boolean = MONETIZATION_ENABLED,
): Boolean = monetizationEnabled && setting != null && !setting.hasPrivilege && !online
