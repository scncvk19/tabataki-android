package com.example.tabataki

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File
import kotlin.math.hypot

class ExerciseTextsTest {
    private val texts = readCatalogTexts { File("src/main/assets", it).readText() }

    @Before fun load() { ExerciseTexts.loaded = texts }

    @Test fun everyLibraryExerciseIsTranslatedCompletely() {
        assertEquals(195, texts.library.size)
        val keys = texts.exercises.getValue(Language.EN).keys
        assertTrue(keys.containsAll(texts.library.keys))
        val terms = texts.library.values.flatMap { it.focus.split(", ") + it.category }.toSet() + "ALL"
        (Language.entries - Language.EN).forEach { lang ->
            val own = texts.exercises.getValue(lang)
            assertEquals(lang.name, keys, own.keys)
            assertTrue(lang.name, own.values.none { it.name.isBlank() || it.description.isBlank() })
            texts.library.values.forEach {
                assertNotEquals("$lang ${it.name}", it.description, own.getValue(it.name).description)
            }
            assertEquals(lang.name, terms, texts.terms.getValue(lang).keys)
            assertTrue(lang.name, texts.terms.getValue(lang).values.none { it.isBlank() })
        }
    }

    @Test fun aNameMeansTheSameExerciseInEveryLanguage() {
        texts.exercises.forEach { (lang, own) ->
            own.forEach { (key, text) -> assertEquals("$lang ${text.name}", key, ExerciseTexts.key(text.name)) }
        }
        assertEquals("Отжимания", ExerciseTexts.name(Language.RU, "liegestütze "))
        assertEquals("Meine Übung", ExerciseTexts.name(Language.RU, "Meine Übung"))
    }

    @Test fun editingKeepsStoredTextsAndOwnWords() {
        val stored = texts.library.getValue("Push-ups")
        Language.entries.forEach { lang ->
            texts.library.values.forEach {
                assertEquals(it, ExerciseTexts.edited(lang, it, ExerciseTexts.localized(lang, it)))
                assertEquals(it.category, ExerciseTexts.category(lang, it.category))
            }
        }
        val shown = ExerciseTexts.localized(Language.DE, stored)
        assertEquals("Liegestütze", shown.name)
        val changed = ExerciseTexts.edited(Language.DE, stored, shown.copy(description = "Langsam absenken", category = "Tennis"))
        assertEquals(stored.copy(description = "Langsam absenken", category = "TENNIS"), changed)
        assertEquals("Langsam absenken", ExerciseTexts.localized(Language.FR, changed).description)
    }

    @Test fun searchFindsShownAndStoredNames() {
        val stored = texts.library.getValue("Push-ups")
        assertTrue(ExerciseTexts.matches(Language.DE, stored, "liege"))
        assertTrue(ExerciseTexts.matches(Language.DE, stored, "push"))
        assertTrue(ExerciseTexts.matches(Language.DE, stored, "Brust"))
        assertFalse(ExerciseTexts.matches(Language.DE, stored, "Waden"))
    }

    @Test fun missingTranslationsFallBackToStoredTexts() {
        ExerciseTexts.loaded = null
        val stored = texts.library.getValue("Push-ups")
        assertEquals(stored, ExerciseTexts.localized(Language.DE, stored))
        assertEquals("Push-ups", ExerciseTexts.name(Language.DE, "Push-ups"))
        assertNotNull(movementFor("Push-ups"))
    }

    @Test fun everyLibraryExerciseHasASketchInEveryLanguage() {
        val exact = movements.flatMap { it.names }
        assertEquals(exact.size, exact.distinctBy { it.lowercase() }.size)
        texts.library.keys.forEach { assertTrue(it, it in exact) }
        texts.exercises.forEach { (lang, own) ->
            own.forEach { (key, text) -> assertSame("$lang $key", movementFor(key), movementFor(text.name)) }
        }
    }

    @Test fun planAndSelfMadeNamesFindTheirSketch() {
        mapOf(
            "Kniebeuge zügig hoch" to "Squats", "Hüftknick" to "hip hinge", "Rudern mit Hanteln" to "Dumbbell Rows",
            "Ausfallschritt zurück" to "Reverse Lunges", "Liegestütz" to "Push-ups", "Becken heben" to "Glute Bridge",
            "Vierfüßler diagonal" to "Bird-Dog", "Dead Bug" to "Dead Bugs", "Seitstütz links" to "side plank",
            "Knieheben L/R" to "High Knees", "Jab · zügig zurück" to "jab", "Jab – Cross – Jab" to "jab",
            "Joggen · 3 Minuten" to "jogging", "Locker joggen" to "jogging", "Laufen oder gehen" to "jogging",
            "Locker ausgehen" to "walking", "Sentadillas lentas" to "Squats", "Pompes lentes" to "Push-ups",
            "Squat lento" to "Squats", "Yavaş şınav" to "Push-ups", "İp atlama hızlı" to "Jump Rope",
            "Медленные приседания" to "Squats", "Combate libre" to null, "Zähne putzen" to null
        ).forEach { (name, key) ->
            assertEquals(name, key, movementKey(name))
            if (key != null) Language.entries.forEach { assertTrue(name, ExerciseTexts.guide(it, name).isNotBlank()) }
        }
        movementWords.forEach { (words, key) ->
            assertNotNull(key, movementFor(key))
            assertTrue(key, words.none { it.isBlank() })
        }
    }

    @Test fun limbsStayConnectedInEveryPhase() {
        movements.forEach { movement ->
            assertTrue(movement.names.first(), movement.poses.isNotEmpty())
            repeat(40) { step ->
                val pose = movement.pose(step / 40f * movement.poses.size)
                repeat(4) { limb ->
                    val end = pose.end(limb)
                    assertTrue(movement.names.first(), end.x in -5f..125f && end.y in -30f..97f)
                    val joint = pose.joint(limb)
                    assertTrue(movement.names.first(), hypot(end.x - joint.x, end.y - joint.y) < 24f)
                }
            }
        }
    }
}
