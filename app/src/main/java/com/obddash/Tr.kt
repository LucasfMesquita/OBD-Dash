package com.obddash

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** App language chosen in Profile. The names are shown in their own language. */
enum class AppLanguage(val label: String) { SYSTEM("System"), PORTUGUESE("Português"), ENGLISH("English") }

// Compose state, so everything on screen that reads a text is redrawn when the language changes.
private var changes by mutableIntStateOf(0)

/** Whether the app's texts are in Portuguese. */
val inPortuguese: Boolean get() = changes >= 0 && Locale.getDefault().language == "pt"

/**
 * Switches texts, dates and numbers to [language]. Android puts the phone's locale back when its
 * configuration changes, so this has to be called again then.
 */
fun useLanguage(language: AppLanguage, phone: Locale) {
    val locale = when (language) {
        AppLanguage.SYSTEM -> phone
        // Keep the phone's regional variant (date order, for example) when it's already right.
        AppLanguage.PORTUGUESE -> if (phone.language == "pt") phone else Locale("pt", "BR")
        AppLanguage.ENGLISH -> if (phone.language == "en") phone else Locale.UK
    }
    if (locale == Locale.getDefault()) return
    Locale.setDefault(locale)
    changes++
}

/**
 * [english] in the app's language: Portuguese from [PORTUGUESE], or as it is. With [args], it's
 * a format string ("%s", "%d"), where a plain percent sign is written "%%".
 *
 * The English text is the key, so texts that aren't translated yet still show. Saved data keeps
 * the English label (for example a trip's fuel type) and is only translated for display.
 */
fun tr(english: String, vararg args: Any?): String {
    val text = if (inPortuguese) PORTUGUESE[english] ?: english else english
    return if (args.isEmpty()) text else text.format(*args)
}
