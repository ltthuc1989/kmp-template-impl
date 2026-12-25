package me.ltthuc.kmp.core.ui.theme

import me.ltthuc.kmp.core.model.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppLanguageTest {
    private fun device(tag: String) = resolveAppLanguage(Language.System, tag)

    @Test
    fun deviceLanguageIsMatchedWhateverTheRegion() {
        assertEquals("vi", device("vi-VN"))
        assertEquals("ar", device("ar-EG"))
        assertEquals("es", device("es-MX"))
        assertEquals("pt", device("pt-PT"))
        assertEquals("fil", device("fil-PH"))
    }

    @Test
    fun legacyCodesStillResolve() {
        assertEquals("id", device("in-ID"))
        assertEquals("id", device("id-ID"))
        assertEquals("fil", device("tl-PH"))
    }

    @Test
    fun onlyTraditionalChineseIsShipped() {
        assertEquals("zh-TW", device("zh-TW"))
        assertEquals("zh-TW", device("zh-Hant-TW"))
        assertEquals("zh-TW", device("zh-HK"))
        assertEquals("en", device("zh-CN"))
        assertEquals("en", device("zh-Hans-HK"))
    }

    @Test
    fun unknownDeviceLanguageFallsBackToEnglish() {
        assertEquals("en", device("sw-KE"))
        assertEquals("en", device(""))
        // Must not prefix-match: "vi" is not "vie", "id" is not "idb".
        assertEquals("en", device("vie"))
    }

    @Test
    fun explicitChoiceBeatsTheDevice() {
        assertEquals("th", resolveAppLanguage(Language.Thai, "vi-VN"))
        assertEquals("en", resolveAppLanguage(Language.English, "vi-VN"))
    }

    @Test
    fun promptsOnlyUseRecordedLanguages() {
        assertEquals("vi", promptLanguageFor("vi"))
        Language.entries.mapNotNull { it.tag }.filter { it != "vi" }.forEach {
            assertEquals("en", promptLanguageFor(it))
        }
    }

    @Test
    fun arabicScriptLanguagesAreRightToLeft() {
        assertEquals(setOf("ar", "ur"), Language.entries.mapNotNull { it.tag }.filter(::isRtlLanguage).toSet())
        assertTrue(Language.entries.filter { it != Language.System }.all { it.nativeName.isNotBlank() })
    }

    @Test
    fun digitWordsUseLocalPunctuation() {
        assertEquals("\u060C ", listSeparatorFor("ar"))
        assertEquals("\u3001", listSeparatorFor("ja"))
        assertEquals(", ", listSeparatorFor("es"))
    }

    @Test
    fun priceIsIsolatedFromTheSentenceDirection() {
        assertEquals("\u2066$4.99\u2069", "$4.99".isolatedLtr())
    }

    @Test
    fun turkishKeepsTheDotWhenUppercased() {
        assertEquals("İKİ", "iki".uppercaseIn("tr"))
        assertEquals("BIG", "big".uppercaseIn("en"))
    }
}
