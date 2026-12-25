package me.ltthuc.kmp.core.model

/**
 * App language chosen by the parent. Entry names are persisted (DataStore stores [name]), so
 * never rename one.
 *
 * @property tag BCP-47 tag that selects `values-<tag>` strings. `null` = follow the device.
 * @property nativeName What the language picker shows: each language in its own script, so a
 *   parent can find theirs even when the app is currently in one they cannot read.
 */
enum class Language(val tag: String?, val nativeName: String) {
    /** Follow the device locale; a device language we do not ship falls back to English. */
    System(null, ""),
    English("en", "English"),
    Vietnamese("vi", "Tiếng Việt"),
    Indonesian("id", "Bahasa Indonesia"),
    Malay("ms", "Bahasa Melayu"),
    German("de", "Deutsch"),
    Spanish("es", "Español"),
    Filipino("fil", "Filipino"),
    French("fr", "Français"),
    Italian("it", "Italiano"),
    Polish("pl", "Polski"),
    Portuguese("pt", "Português"),
    Romanian("ro", "Română"),
    Turkish("tr", "Türkçe"),
    Russian("ru", "Русский"),
    Ukrainian("uk", "Українська"),
    Arabic("ar", "العربية"),
    Urdu("ur", "اردو"),
    Hindi("hi", "हिन्दी"),
    Bengali("bn", "বাংলা"),
    Thai("th", "ไทย"),
    Korean("ko", "한국어"),
    Japanese("ja", "日本語"),
    TraditionalChinese("zh-TW", "繁體中文"),
}
