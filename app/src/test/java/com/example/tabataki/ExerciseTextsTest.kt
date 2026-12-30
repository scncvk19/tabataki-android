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
                assertEquals(it, ExerciseTexts.edited(lang, it, ExerciseTexts.localized(lang, it).copy(category = it.category)))
                assertEquals(it.category, ExerciseTexts.category(lang, ExerciseTexts.term(lang, it.category), listOf(it.category)))
            }
        }
        val shown = ExerciseTexts.localized(Language.DE, stored)
        assertEquals("Liegestütze", shown.name)
        val changed = ExerciseTexts.edited(Language.DE, stored, shown.copy(description = "Langsam absenken",
            category = ExerciseTexts.category(Language.DE, "Tennis", listOf("GYM"))))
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
            own.filterKeys { it !in boxingMovements }.forEach { (key, text) ->
                assertSame("$lang $key", movementFor(key), movementFor(text.name))
            }
        }
    }

    // Name in the plan, expected sketch and a part of the German instruction.
    private val plan = listOf(
        // Mobility
        Triple("Hüftbeuger lösen L/R (je Seite)", "Lunge Stretch", "Hüfte vorschieben"),
        Triple("Hüfte kreisen L/R", "standing hip circles", "Aufrecht stehen"),
        Triple("Brustkorb drehen L/R", "Torso Twists", "Oberkörper"),
        Triple("Arme an der Wand hoch", "Scapular Wall Slides", "an der Wand"),
        Triple("Knie zur Wand L/R", "knee to wall", "Ferse bleibt am Boden"),
        Triple("Waden mobil L/R", "Calf Stretch", "Ferse in den Boden"),
        Triple("Schultern kreisen", "shoulder circles", "Schultern langsam kreisen"),
        Triple("Kopf sanft drehen L/R", "head turns", "den Kopf sanft"),
        Triple("Seitneigung L/R", "Side Bends", "Seite"),
        Triple("Seitlich verlagern", "weight shift", "das Gewicht"),
        Triple("Locker marschieren", "walking", "Tempo gehen"),
        Triple("Seitliche Schritte", "side steps", "seitwärts"),
        // Strength
        Triple("Kniebeuge zügig hoch", "Squats", "Hüfte absenken"),
        Triple("Hüftknick", "hip hinge", "nach hinten schieben"),
        Triple("Rudern mit Hanteln", "Dumbbell Rows", "zur Hüfte ziehen"),
        Triple("Seitheben mit Hanteln", "lateral raise", "Schulterhöhe"),
        Triple("Ausfallschritt zurück", "Reverse Lunges", "nach hinten"),
        Triple("Liegestütz", "Push-ups", "hochdrücken"),
        Triple("Becken heben", "Glute Bridge", "Hüfte nach oben"),
        Triple("Vierfüßler diagonal", "Bird-Dog", "Vierfüßlerstand"),
        Triple("Dead Bug", "Dead Bugs", "ohne ins Hohlkreuz"),
        Triple("Seitstütz links", "side plank", "Ellbogen unter der Schulter"),
        // Boxing and running
        Triple("Knieheben L/R", "High Knees", "Knie hochziehen"),
        Triple("Seitsteps · Stopp", "side steps", "seitwärts"),
        Triple("Arme mitschwingen", "arm swings", "schwingen lassen"),
        Triple("Arme ausschütteln", "arm shake", "ausschütteln"),
        Triple("Schnelle Füße", "fast feet", "kleine Schritte"),
        Triple("Schatten · Fußarbeit", "boxing footwork", "ohne die Füße zu kreuzen"),
        Triple("Schatten · locker", "easy shadow boxing", "Schläge frei wählen"),
        Triple("Freie Technik locker", "easy shadow boxing", "Schläge frei wählen"),
        Triple("Freie saubere Kombis", "easy shadow boxing", "Schläge frei wählen"),
        Triple("Joggen · 3 Minuten", "jogging", "Locker laufen"),
        Triple("Locker joggen", "jogging", "Locker laufen"),
        Triple("Laufen oder gehen", "jogging", "Locker laufen"),
        Triple("Locker ausgehen", "walking", "Tempo gehen")
    )

    @Test fun shoulderBladePushUpsKeepArmsStraightAndShowUpperBackMotion() {
        val key = "Scapular Push-ups"
        val sketch = requireNotNull(movementFor(key))
        for (name in listOf("Schulterblatt Liegestützen", "Schulterblatt-Liegestütze",
            "Schulterblattliegestütz", "Schulterblatt-Liegestützen · 10x", "Schulterblatt Liege Stütze")) {
            assertSame(name, sketch, movementFor(name))
            assertEquals(name, ExerciseTexts.guide(Language.DE, key), ExerciseTexts.guide(Language.DE, name))
        }
        assertNotSame(sketch, movementFor("Liegestütze"))
        assertNotSame(sketch, movementFor("Schulterblatt-Liegestützen an der Wand"))
        assertNotEquals(sketch.pose(0f).spine, sketch.pose(1f).spine)
        repeat(20) { step ->
            val pose = sketch.pose(step / 10f)
            for (arm in listOf(0, 2)) {
                assertEquals(Point(84f, 94f), pose.end(arm))
                val middle = pose.shoulder.towards(pose.end(arm), .5f)
                assertEquals(middle.x, pose.joint(arm).x, .001f)
                assertEquals(middle.y, pose.joint(arm).y, .001f)
            }
        }
    }

    @Test fun scapularVariantsAreNotMistakenForRegularPushUps() {
        val key = "Scapular Push-ups"
        for (name in listOf("Scapula Push-ups", "Scapular Push-up", "Scapula Pushups",
            "Scapula Liegestütze", "Skapula-Liegestütze", "Schulterblätter Liegestütze",
            "Schulterblätter-Liegestützen · 8x")) {
            assertEquals(name, key, movementKey(name))
            assertSame(name, movementFor(key), movementFor(name))
            assertEquals(name, ExerciseTexts.guide(Language.DE, key), ExerciseTexts.guide(Language.DE, name))
        }
        assertEquals("Push-ups", movementKey("Push-ups · 8x"))
        assertEquals("Scapular Wall Slides", movementKey("Scapular Wall Slides · 8x"))
        assertNull(movementKey("Scapula Push-ups an der Wand"))
        assertNull(movementKey("Schulterblätter Liegestütze einarmig"))
    }

    @Test fun planNamesShowTheirOwnSketchAndInstruction() {
        plan.forEach { (name, key, instruction) ->
            assertEquals(name, key, movementKey(name))
            assertTrue(name, movementFor(name)!!.names.contains(key))
            val guide = ExerciseTexts.guide(Language.DE, name)
            assertTrue("$name: $guide", instruction in guide)
            Language.entries.forEach {
                assertEquals(name, texts.exercises.getValue(it).getValue(key).description, ExerciseTexts.guide(it, name))
            }
        }
    }

    // The sketch goes through all actions in the order of the name, the instruction as well.
    @Test fun boxingCombinationsKeepEveryActionInOrder() {
        val sentence = mapOf(
            "jab" to "Mit der Führhand gerade schlagen.", "cross" to "Mit der Schlaghand gerade schlagen.",
            "lead hook" to "Mit gebeugtem Führarm den Haken schlagen.", "uppercut" to "Mit der Schlaghand von unten nach oben schlagen.",
            "lead uppercut" to "Mit der Führhand von unten nach oben schlagen.", "slip" to "Mit dem Oberkörper leicht zur Seite ausweichen.",
            "roll" to "In den Knien unter dem Schlag abrollen.", "pivot" to "Auf dem vorderen Fußballen drehen und das hintere Bein mitnehmen.",
            "block" to "Beide Hände eng am Kopf halten und den Schlag blocken.", "feint" to "Einen Schlag nur andeuten.",
            "angle" to "Mit einem Schritt seitlich aus der Linie gehen.", "counter" to "Mit einem Schlag deiner Wahl kontern.",
            "left hook" to "Mit gebeugtem linken Arm den Haken schlagen.", "right hook" to "Mit gebeugtem rechten Arm den Haken schlagen.",
            "left uppercut" to "Mit der linken Hand von unten nach oben schlagen.",
            "right uppercut" to "Mit der rechten Hand von unten nach oben schlagen.",
            "step back" to "Mit einem Schritt nach hinten aus der Reichweite gehen.",
            "low jab" to "In die Knie gehen und mit der Führhand gerade zum Körper schlagen.",
            "low cross" to "In die Knie gehen und mit der Schlaghand gerade zum Körper schlagen.",
            "body shot" to "In die Knie gehen und zum Körper schlagen.", "head shot" to "Zum Kopf schlagen.")
        assertEquals(boxingMovements, sentence.keys)
        mapOf(
            "Jab" to "jab", "Jab · zügig zurück" to "jab", "Jab · Distanz halten" to "jab",
            "Doppeljab · zurück" to "jab,jab", "Doppeljab · Cross" to "jab,jab,cross", "Double Jab" to "jab,jab",
            "Jab – Cross · raus" to "jab,cross", "Cross – Jab" to "cross,jab", "Jab – Cross – Jab" to "jab,cross,jab",
            "Cross – Haken hoch" to "cross,lead hook", "Haken – Cross" to "lead hook,cross", "Jab – Haken" to "jab,lead hook",
            "Roll · Haken – Cross" to "roll,lead hook,cross", "Haken – Cross – Haken" to "lead hook,cross,lead hook",
            "Jab · Pivot · Jab" to "jab,pivot,jab", "Jab · Block · Cross" to "jab,block,cross", "Finte · Jab – Cross" to "feint,jab,cross",
            "Jab – Cross · Pivot" to "jab,cross,pivot", "Pivot · Cross – Haken" to "pivot,cross,lead hook",
            "Doppeljab · Pivot" to "jab,jab,pivot", "Jab – Cross · Winkel" to "jab,cross,angle",
            "Jab tief · Jab hoch" to "low jab,jab", "Jab hoch · Cross tief" to "jab,low cross",
            "Rechter Haken – Cross" to "right hook,cross", "Linker Haken" to "left hook", "Cross – Haken links" to "cross,left hook",
            "Haken links – Haken rechts" to "left hook,right hook", "Jab – rechter Aufwärtshaken – linker Haken" to "jab,right uppercut,left hook",
            "Jab – Aufwärtshaken links" to "jab,left uppercut", "Left hook – Cross" to "left hook,cross", "Gancho derecho" to "right hook",
            "Haken L – Haken R" to "left hook,right hook", "Haken R" to "right hook", "Aufwärtshaken L" to "left uppercut",
            "L Haken – R Haken" to "left hook,right hook", "Cross – Haken R · raus" to "cross,right hook", "Jab – Cross L/R" to "jab,cross",
            "Doppeljab · seitlich" to "jab,jab,angle", "Jab · Schritt raus" to "jab,step back", "Jab · direkt zurück" to "jab",
            "Konter · Winkel raus" to "counter,angle", "Jab · Slip · Cross" to "jab,slip,cross",
            "Slip · Cross – Haken" to "slip,cross,lead hook", "Jab – Aufwärtshaken" to "jab,uppercut",
            "Aufwärtshaken – Cross" to "lead uppercut,cross", "Haken · Pivot · Jab" to "lead hook,pivot,jab",
            "Jab · Roll · Haken" to "jab,roll,lead hook", "Cross · Slip · Cross" to "cross,slip,cross",
            "Jab · Slip · Konter" to "jab,slip,counter", "Körper – Kopf · raus" to "body shot,head shot"
        ).forEach { (name, list) ->
            val actions = list.split(",")
            assertEquals(name, actions.joinToString(" + "), movementKey(name))
            assertEquals(name, actions.flatMap { step -> movements.first { step in it.names }.poses }.map { it.values }, movementFor(name)!!.poses.map { it.values })
            assertEquals(name, actions.joinToString(" ") { sentence.getValue(it) } + " Zurück in die Deckung.",
                ExerciseTexts.guide(Language.DE, name))
            Language.entries.forEach { assertTrue("$it $name", ExerciseTexts.guide(it, name).isNotEmpty()) }
        }
        // The user's own description still wins.
        val own = Exercise(9, "Jab · Pivot · Jab", "BOXEN", "Meine Anleitung", "", true)
        assertEquals("Meine Anleitung", ExerciseTexts.guide(Language.EN, own.name, listOf(own)))
    }

    @Test fun selfMadeNamesInOtherLanguagesFindTheirSketch() {
        mapOf("Sentadillas lentas" to "Squats", "Pompes lentes" to "Push-ups", "Squat lento" to "Squats",
            "Yavaş şınav" to "Push-ups", "İp atlama hızlı" to "Jump Rope", "Медленные приседания" to "Squats",
            "Trizeps dehnen" to "Triceps Stretch", "Schnelle Sprungkniebeugen" to "Jump Squats",
            "Breite Liegestütze langsam" to "Wide Grip Push-ups", "Frontkniebeugen mit Hanteln" to "Front Squat"
        ).forEach { (name, key) -> assertEquals(name, key, movementKey(name)) }
    }

    @Test fun uncertainNamesShowNoForeignSketchOrInstruction() {
        listOf("Zähne putzen", "Combate libre", "In die Hocke gehen", "Bizeps lösen", "Cross – Kick", "Jab – Cross – Ausweichen", "Jab · Clinch · Cross",
            "Haken – rechts – Haken", "Linker und rechter Haken", "Jab rechts", "Jab R", "Jab – Cross L",
            "Haken L/R", "Aufwärtshaken L/R", "Haken – R – Haken", "Jab · Schritt · Cross", "Jab · Slip seitlich", "Jab – Körper – Kopf", "Block", "Pivot", "Trinken · bereit", "Trinken · wechseln", "Pause · wechseln",
            "Ruhig ausatmen", "Locker in Bewegung", "Optional zügiger", "Locker zurück", "Cross Training", "Wall Push-ups", "Single Leg Glute Bridge", "Einbeiniges Wadenheben",
            "Kettlebell Rudern aufrecht", "Knieheben im Hang", "Split Squat", "Crosstraining", "Seitliches Beinheben",
            "Plank Jacks", "Rumänisches Kreuzheben", "Runden zählen", "Atmen · Pause").forEach { name ->
            assertNull(name, movementKey(name))
            assertEquals(name, "", ExerciseTexts.guide(Language.DE, name))
        }
    }

    // The words are only needed for self-made names, but library names are a good check for wrong matches.
    @Test fun wordsNeverContradictALibraryName() {
        val wrong = texts.exercises.flatMap { (lang, own) ->
            own.mapNotNull { (key, text) ->
                val found = movementByWords(text.name + " · 3 x L/R")
                if (found == null || found == key || (key to found) in similar) null else "$lang ${text.name}: $found"
            }
        }
        assertEquals("", wrong.joinToString("\n"))
        (mobilityRules + trainingRules).forEach { assertNotNull(it.movement, movementFor(it.movement)) }
        boxingMovements.forEach { action -> assertTrue(action, movements.any { action in it.names }) }
    }

    private val similar = setOf(
        "Hammer Curls" to "Bicep Curls", "Bridge Pose" to "Glute Bridge", "Hip Circles" to "standing hip circles")

    @Test fun ownDescriptionAppearsInTheTimer() {
        val stock = texts.library.getValue("Push-ups")
        val mine = Exercise(9, "Rudern mit Hanteln", "GYM", "Mit 12 kg", "Rücken", true)
        val list = listOf(stock.copy(description = "Knie am Boden"), mine)
        assertEquals("Knie am Boden", ExerciseTexts.guide(Language.DE, "Liegestütze", list))
        assertEquals("Mit 12 kg", ExerciseTexts.guide(Language.RU, "rudern mit hanteln", list))
        // Without a unique exercise the text of the movement remains.
        val twice = list + mine.copy(id = 10, description = "Anders")
        assertTrue("zur Hüfte" in ExerciseTexts.guide(Language.DE, "Rudern mit Hanteln", twice))
        assertEquals(ExerciseTexts.localized(Language.FR, stock).description,
            ExerciseTexts.guide(Language.FR, "Push-ups", listOf(stock)))
    }

    // Catalog selection, unchanged saving and timer, with a self-made exercise that is named like a translated one.
    @Test fun ownExerciseKeepsItsNameAndInstructionInAPlan() {
        val stock = texts.library.getValue("Bob and Weave")
        val own = Exercise(9, "Abtauchen und Pendeln", "BOXEN", "Meine Anleitung", "Beine", true)
        val list = listOf(stock, own)
        Language.entries.forEach { lang ->
            assertEquals(own.name, ExerciseTexts.name(lang, own.name, list))
            val saved = ExerciseTexts.planName(lang, ExerciseTexts.name(lang, own.name, list), own.name, list)
            assertEquals(own.name, saved)
            Language.entries.forEach { assertEquals("Meine Anleitung", ExerciseTexts.guide(it, saved, list)) }
            // The built-in exercise is shown translated, but stored with its own name.
            val shown = ExerciseTexts.name(lang, stock.name, list)
            assertEquals(texts.exercises.getValue(lang).getValue(stock.name).name, shown)
            assertEquals(stock.name, ExerciseTexts.planName(lang, shown, stock.name, list))
            assertEquals("Neu", ExerciseTexts.planName(lang, "Neu", own.name, list))
        }
    }

    @Test fun ownExercisesKeepTheirWordsAndCategory() {
        val own = Exercise(7, "Jab", "RUMPF", "Alt", "Core", true)
        Language.entries.forEach { lang ->
            val shown = ExerciseTexts.localized(lang, own)
            assertEquals(own, shown)
            // The dialog hands over the stored category while the selection is unchanged.
            val saved = ExerciseTexts.edited(lang, own, shown.copy(category = own.category, description = "Neu"))
            assertEquals(own.copy(description = "Neu"), saved)
            // The next import still recognizes the exercise by category and name.
            val file = decodeBackup(Backup(emptyList(), listOf(own)).encode())
            assertTrue(file.additions(emptyList(), listOf(saved)).exercises.isEmpty())
            assertEquals(saved, ExerciseTexts.edited(Language.FR, saved, ExerciseTexts.localized(Language.FR, saved)))
        }
        // Typing the name of an own category keeps it, otherwise the built-in category is meant.
        assertEquals("RUMPF", ExerciseTexts.category(Language.DE, "rumpf", listOf("CORE", "RUMPF")))
        assertEquals("CORE", ExerciseTexts.category(Language.DE, "rumpf", listOf("CORE")))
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
