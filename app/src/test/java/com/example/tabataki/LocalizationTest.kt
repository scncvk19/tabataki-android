package com.example.tabataki

import org.junit.Assert.*
import org.junit.Test

class LocalizationTest {
    @Test fun returnsSelectedLanguageTranslation() {
        assertEquals("Arbeitszeit", AppStrings.get(Language.DE, "work"))
        assertEquals("Verlauf", AppStrings.get(Language.DE, "history"))
        assertEquals("Удалить категорию?", AppStrings.get(Language.RU, "del_cat_title"))
    }

    @Test fun everyLanguageHasEveryText() {
        val keys = AppStrings.strings.getValue(Language.EN).keys
        Language.entries.forEach { lang ->
            val texts = AppStrings.strings.getValue(lang)
            assertEquals(lang.name, keys, texts.keys)
            assertTrue(lang.name, texts.values.none { it.isBlank() })
        }
        uiTexts.forEach { (key, texts) ->
            assertEquals(key, Language.entries.size, texts.size)
            assertTrue(key, texts.none { it.isBlank() })
            assertFalse(key, key in keys)
        }
    }

    @Test fun everyRequestedTextExists() {
        val known = AppStrings.strings.getValue(Language.EN).keys + uiTexts.keys
        val calls = Regex("""(?:\bstr\(|\.text\(|AppStrings\.get\(\w+, )"(\w+)"""")
        val used = sources().flatMap { file -> calls.findAll(file.readText()).map { it.groupValues[1] } }.toSet()
        assertTrue(used.size > 60)
        assertEquals(emptySet<String>(), used - known)
    }

    @Test fun onboardingIsCompleteInEveryLanguage() {
        val keys = Regex("""getOnboardingString\(lang, "(\w+)"""").findAll(
            sources().first { it.name == "Onboarding.kt" }.readText()).map { it.groupValues[1] }.toSet()
        assertTrue(keys.size > 20)
        Language.entries.forEach { lang ->
            keys.forEach { assertNotEquals("${lang.name} $it", it, getOnboardingString(lang, it)) }
        }
    }

    @Test fun returnsBlankForUnknownKey() {
        assertEquals(" ", AppStrings.get(Language.EN, "unknown_key"))
    }

    private fun sources() = java.io.File("src/main/java/com/example/tabataki").listFiles().orEmpty().toList()
}
