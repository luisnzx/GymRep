package com.example.gymtracker.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

enum class AppLanguage(val code: String) {
    SPANISH("es"),
    ENGLISH("en")
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.SPANISH }

/**
 * Returns the English rendering of a Spanish UI literal when the user chose English.
 * Unknown strings fall back to the original text, so new labels can be added without
 * breaking the build.
 */
/** Last language chosen by the user, kept outside composition so callbacks can translate too. */
object AppLanguageState {
    @Volatile var english: Boolean = false
}

/** Non-composable lookup, for callbacks and string builders that are not in a composable context. */
fun translate(template: String, english: Boolean, vararg args: Any?): String {
    val source = if (english) EnglishStrings[template] ?: template else template
    return if (args.isEmpty()) source else source.format(*args)
}

/** Non-composable lookup using the last chosen language. */
fun tr(template: String, vararg args: Any?): String {
    val source = if (AppLanguageState.english) EnglishStrings[template] ?: template else template
    return if (args.isEmpty()) source else source.format(*args)
}

fun localized(template: String, vararg args: Any?): String = tr(template, *args)

fun readAppLanguage(prefs: android.content.SharedPreferences): AppLanguage {
    val lang = if (prefs.getString("app_language", "es") == "en") AppLanguage.ENGLISH else AppLanguage.SPANISH
    AppLanguageState.english = lang == AppLanguage.ENGLISH
    return lang
}

/** Single locale for every user-facing number/date format, derived from the in-app language. */
fun appLocale(): Locale = if (AppLanguageState.english) Locale.ENGLISH else Locale("es", "ES")