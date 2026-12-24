package me.ltthuc.kmp.gate

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import me.ltthuc.kmp.core.common.network.NetworkMonitor
import me.ltthuc.kmp.core.model.AppSetting
import me.ltthuc.kmp.core.repository.AudioRepository
import me.ltthuc.kmp.core.repository.SfxController
import me.ltthuc.kmp.core.repository.internetGateRequired
import me.ltthuc.kmp.core.resource.Res
import me.ltthuc.kmp.core.resource.common_reload
import me.ltthuc.kmp.core.resource.error_network_description
import me.ltthuc.kmp.core.resource.no_internet_offline_hint
import me.ltthuc.kmp.core.resource.no_internet_title
import me.ltthuc.kmp.core.ui.theme.LocalAppLanguage
import me.ltthuc.kmp.core.ui.theme.LocalAppLocale
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/**
 * Blocks the whole app while a non-buyer is offline (they see ads, and ads need the network).
 * Drawn ABOVE the nav host rather than instead of it, so the child's back stack and the screen
 * they were on survive a dropped connection; it lifts by itself when the network returns.
 *
 * A drop shorter than [GATE_DEBOUNCE_MS] never shows the gate, so a flaky connection does not
 * keep interrupting a lesson. Offline at the first frame shows it at once: there is no lesson
 * to protect yet, and letting the child in for three seconds only to yank them out is worse.
 */
@Composable
internal fun InternetGate(
    setting: AppSetting,
    modifier: Modifier = Modifier,
) {
    val monitor = koinInject<NetworkMonitor>()
    val online by monitor.isOnline.collectAsStateWithLifecycle()
    val required = internetGateRequired(setting, online)

    var visible by remember { mutableStateOf(required) }
    LaunchedEffect(required) {
        if (required) {
            delay(GATE_DEBOUNCE_MS)
            visible = true
        } else {
            visible = false
        }
    }

    if (visible) {
        GateAudioPause()
        InternetGateContent(onRetry = monitor::refresh, modifier = modifier)
    }
}

/** Same pause/resume the app uses when it goes to the background: nothing plays under the gate. */
@Composable
private fun GateAudioPause() {
    val audio = koinInject<AudioRepository>()
    val sfx = koinInject<SfxController>()
    DisposableEffect(audio, sfx) {
        audio.onAppHidden()
        sfx.onAppHidden()
        onDispose {
            audio.onAppShown()
            sfx.onAppShown()
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun InternetGateContent(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Swallow back: otherwise it pops the screen hidden underneath.
    BackHandler(enabled = true) {}

    // Parent-facing: follow the chosen app language, like the update banner and the paywall.
    CompositionLocalProvider(LocalAppLocale provides LocalAppLanguage.current) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                // Eat every touch so nothing underneath can be tapped.
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .safeDrawingPadding()
                .padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.WifiOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(72.dp),
                )
                Text(
                    text = stringResource(Res.string.no_internet_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.error_network_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(onClick = onRetry) {
                    Text(stringResource(Res.string.common_reload))
                }
                // Text, not a button: buying needs the network this screen says is missing.
                Text(
                    text = stringResource(Res.string.no_internet_offline_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private const val GATE_DEBOUNCE_MS = 3_000L
