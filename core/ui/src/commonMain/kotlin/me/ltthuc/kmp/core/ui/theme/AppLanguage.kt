package me.ltthuc.kmp.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.unit.LayoutDirection
import me.ltthuc.kmp.core.model.Language

/**
 * The resolved app language tag ("en", "vi", "id"...) chosen by the user. Only text on the
 * parent-facing screens follows it, through [ParentLocale]; kid-facing text is always English.
 *
 * Not for audio: most languages have no recorded prompts. Use [LocalPromptLanguage].
 */
val LocalAppLanguage = staticCompositionLocalOf { DEFAULT_LANGUAGE }

/**
 * Language folder of the bundled voice prompts (`files/sfx/prompts/<lang>/`): the app language when
 * it has recordings, English otherwise. Asking for a folder that does not exist plays nothing.
 */
val LocalPromptLanguage = staticCompositionLocalOf { DEFAULT_LANGUAGE }

private const val DEFAULT_LANGUAGE = "en"
private val PROMPT_LANGUAGES = setOf("en", "vi")
private val RTL_LANGUAGES = setOf("ar", "ur")

/** Codes some Android versions still report for languages that were renamed. */
private val LEGACY_CODES = mapOf("in" to "id", "tl" to "fil")
private val TRADITIONAL_CHINESE_REGIONS = setOf("TW", "HK", "MO")

/** Resolve a [Language] choice to a shipped tag, falling back to [deviceTag] for System. */
fun resolveAppLanguage(language: Language, deviceTag: String): String =
    language.tag ?: shippedTagFor(deviceTag)

private fun shippedTagFor(deviceTag: String): String {
    val parts = deviceTag.split('-', '_')
    val code = parts.first().lowercase().let { LEGACY_CODES[it] ?: it }
    if (code == "zh") {
        // Only Traditional is shipped; a Simplified reader is better served by English.
        val simplified = parts.any { it.equals("Hans", ignoreCase = true) }
        val traditional = parts.any { it.equals("Hant", ignoreCase = true) } ||
            (!simplified && parts.any { it.uppercase() in TRADITIONAL_CHINESE_REGIONS })
        return if (traditional) "zh-TW" else DEFAULT_LANGUAGE
    }
    return Language.entries.firstOrNull { it.tag == code }?.tag ?: DEFAULT_LANGUAGE
}

fun promptLanguageFor(appLanguage: String): String =
    if (appLanguage in PROMPT_LANGUAGES) appLanguage else DEFAULT_LANGUAGE

internal fun isRtlLanguage(appLanguage: String): Boolean = appLanguage in RTL_LANGUAGES

/** Separator between items of a short list, in the punctuation the language uses. */
internal fun listSeparatorFor(appLanguage: String): String = when (appLanguage) {
    "ar", "ur" -> "\u060C "
    "ja", "zh-TW" -> "\u3001"
    else -> ", "
}

/**
 * Keeps a formatted price ("$4.99") in one left-to-right piece inside an Arabic or Urdu sentence;
 * without the isolate marks the currency sign jumps to the other side of the number.
 */
fun String.isolatedLtr(): String = "\u2066$this\u2069"

/** Uppercase by the rules of [appLanguage]: Turkish "iki" becomes "İKİ", not "IKI". */
fun String.uppercaseIn(appLanguage: String): String = toUpperCase(Locale(appLanguage))

/**
 * Shows [content] in the parent's language and reading direction. Wrap every parent-facing screen
 * (Settings, Parental Gate, Paywall, Onboarding, the internet gate, the update banner).
 */
@Composable
fun ParentLocale(content: @Composable () -> Unit) {
    val language = LocalAppLanguage.current
    CompositionLocalProvider(
        LocalAppLocale provides language,
        LocalLayoutDirection provides if (isRtlLanguage(language)) LayoutDirection.Rtl else LayoutDirection.Ltr,
        content = content,
    )
}

/**
 * Forces English text on kid-facing screens regardless of the chosen app language (immersion), and
 * left-to-right layout: on an Arabic or Urdu phone a mirrored row would spell c-a-t as t-a-c.
 *
 * Must wrap each kid-facing nav entry: on Android [LocalAppLocale]`.provides` mutates a process-global
 * ([java.util.Locale.setDefault]), so a parent screen (Settings/Paywall/Onboarding) that switched the
 * locale to the user's language leaves it set; re-providing "en" here re-runs that side-effect when the
 * kid screen (re)composes, resetting it back to English.
 */
@Composable
fun ForceEnglishLocale(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalAppLocale provides "en",
        LocalLayoutDirection provides LayoutDirection.Ltr,
        content = content,
    )
}
