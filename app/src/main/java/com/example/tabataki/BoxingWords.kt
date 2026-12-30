package com.example.tabataki

// Reads boxing combinations such as "Jab · Slip · Cross" action by action. Sketch and instruction are put together
// from the single actions, so that they always follow the name. A combination with an unknown word gets neither.
internal const val STEP = " + "

private val words = mapOf(
    "jab" to "jab|jabs|джеб",
    "cross" to "cross|кросс",
    "lead hook" to "haken|hook|hooks|gancho|crochet|gancio|kroşe|хук",
    "uppercut" to "aufwärtshaken|uppercut|uppercuts|aparkat|апперкот",
    "slip" to "slip|slippen|слип",
    "roll" to "roll|rolle|rollen|abrollen|ролл",
    "pivot" to "pivot|пивот",
    "block" to "block|blocken|blocco|bloc|blok|bloqueo|блок",
    "feint" to "finte|finten|feint|finta|feinte|финт",
    "angle" to "seitlich|winkel|angle|ángulo|angolo|açı|угол",
    "counter" to "konter|kontern|counter|contra|contre|kontra|контратака",
    "body shot" to "körper",
    "head shot" to "kopf"
).flatMap { (action, names) -> names.split("|").map { it to action } }.toMap()

private val doubles = setOf("double", "doppel", "doppelter", "doble", "doppio", "çift", "двойной")
private val low = setOf("tief", "low", "bajo", "bas", "basso", "alçak", "низкий")

// A side belongs to a hook or an uppercut. Some words stand in front of it, some behind it, "links" can do both.
private val sidesBefore = mapOf("linker" to "left", "linken" to "left", "left" to "left", "sol" to "left", "левый" to "left",
    "rechter" to "right", "rechten" to "right", "right" to "right", "sağ" to "right", "правый" to "right")
private val sidesBehind = mapOf("izquierdo" to "left", "gauche" to "left", "sinistro" to "left",
    "derecho" to "right", "droit" to "right", "destro" to "right")
private val sidesAround = mapOf("links" to "left", "rechts" to "right", "l" to "left", "r" to "right")
private val sided = mapOf("lead hook" to "hook", "uppercut" to "uppercut")

private val steps = setOf("schritt", "step")
private val stepsBack = setOf("raus", "zurück", "out", "back")

// Words that do not change the movement.
private val neutral = ("hoch|high|raus|zurück|zügig|schnell|locker|sauber|langsam|distanz|halten|minute|minuten|min|sekunden|sek|runde|runden|" +
    "direkt|sofort|x|je|pro|seite|und|dann|and|then|y|et|e|ve|и").split("|").toSet()

private val straight = setOf("jab", "cross")
private val sidedPunches = listOf("left", "right").flatMap { side -> sided.values.map { "$side $it" } }.toSet()
private val punches = straight + sidedPunches + setOf("lead hook", "uppercut", "low jab", "low cross", "counter")
internal val boxingMovements = words.values.toSet() + sidedPunches + setOf("low jab", "low cross", "lead uppercut", "step back")

// Null: no boxing combination. Empty: a combination that is not fully understood.
internal fun boxingActions(text: String): List<String>? {
    val actions = mutableListOf<String>()
    var unknown = false
    val parts = text.trim().split(" ")
    fun isSided(i: Int) = words[parts.getOrNull(i)] in sided
    // Side of each hook and uppercut, and the side words that were understood. Anything unclear stays unknown.
    val sides = mutableMapOf<Int, String>()
    val used = mutableSetOf<Int>()
    parts.forEachIndexed { i, word ->
        // "Jab - Cross L/R" repeats the combination on both sides. "Haken L/R" does not say which hand.
        if (word == "l" && parts.getOrNull(i + 1) == "r" && !isSided(i - 1)) used += listOf(i, i + 1)
        if (i in used) return@forEachIndexed
        val target = when (word) {
            in sidesBefore -> i + 1
            in sidesBehind -> i - 1
            in sidesAround -> when {
                !isSided(i - 1) || i - 1 in sides -> i + 1
                // "Haken rechts Haken" could mean either one.
                isSided(i + 1) && parts.getOrNull(i + 2) !in sidesAround -> return@forEachIndexed
                else -> i - 1
            }
            else -> return@forEachIndexed
        }
        if (isSided(target) && target !in sides) {
            sides[target] = sidesBefore[word] ?: sidesBehind[word] ?: sidesAround.getValue(word)
            used += i
        }
    }
    parts.forEachIndexed { i, word ->
        val action = words[word]?.let { punch -> sides[i]?.let { "$it ${sided[punch]}" } ?: punch }
        when {
            word == "doppeljab" || action == "jab" && parts.getOrNull(i - 1) in doubles -> repeat(2) { actions += "jab" }
            // After a slip or a hook, "seitlich" could describe the punch or the slip instead of a step.
            word == "seitlich" && actions.lastOrNull() !in straight && parts.getOrNull(i - 1) !in steps -> unknown = true
            action != null -> actions += action
            // "low" belongs to the straight punch before it.
            word in low && actions.lastOrNull() in straight -> actions += "low " + actions.removeAt(actions.lastIndex)
            word in doubles && words[parts.getOrNull(i + 1)] == "jab" -> Unit
            i in used -> Unit
            // "Schritt raus" is footwork, a single "raus" only ends the combination.
            word in steps -> when (parts.getOrNull(i + 1)) {
                in stepsBack -> actions += "step back"
                "seitlich" -> Unit
                else -> unknown = true
            }
            word in neutral || word.all { it.isDigit() } -> Unit
            else -> unknown = true
        }
    }
    // Without a named punch, "body - head" is understood only on its own.
    val targets = actions.any { it == "body shot" || it == "head shot" }
    if (targets && (unknown || actions != listOf("body shot", "head shot"))) unknown = true
    if (actions.none { it in punches } && (!targets || unknown)) return null
    if (unknown || actions.size > 6) return emptyList()
    // The hands alternate: next to a cross the uppercut comes from the lead hand.
    return actions.mapIndexed { i, action ->
        val near = listOfNotNull(actions.getOrNull(i - 1), actions.getOrNull(i + 1))
        if (action == "uppercut" && near.any { it == "cross" || it == "low cross" }) "lead uppercut" else action
    }
}
