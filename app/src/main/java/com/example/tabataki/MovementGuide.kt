package com.example.tabataki

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Side views in a 120 x 100 frame. Head, shoulder, hip, elbow, hand, knee, foot,
// followed by an optional far elbow, hand, knee and foot.
internal data class Guide(val start: List<Int>, val finish: List<Int>, val cue: String)

internal fun movement(name: String, lang: Language): Guide? {
    val stand = listOf(59,12, 59,24, 58,54, 60,39, 61,54, 59,74, 59,94)
    val bothSides = stand + stand.drop(6)
    val hinge = listOf(78,36, 68,42, 42,56, 68,57, 68,72, 58,72, 55,94)
    val plank = listOf(99,55, 87,59, 56,71, 87,76, 87,94, 34,81, 13,94)
    val guard = listOf(64,15, 60,27, 55,56, 67,42, 74,26, 74,71, 78,94, 54,43, 62,27, 44,74, 30,94)
    return when (name.trim().lowercase()) {
        "kniebeuge", "kniebeuge zügig hoch", "squat", "squats" -> Guide(stand,
            listOf(64,36, 58,46, 40,69, 74,46, 90,46, 64,72, 59,94),
            lang.word("Hüfte zurück und abwärts. Füße am Boden lassen.", "Sit back and down. Keep feet planted."))
        "hüftknick", "hip hinge" -> Guide(stand, hinge,
            lang.word("Hüfte zurückschieben. Rücken lang halten.", "Push hips back. Keep the spine long."))
        "rudern mit hanteln", "dumbbell row" -> Guide(hinge,
            listOf(78,36, 68,42, 42,56, 51,39, 56,54, 58,72, 55,94),
            lang.word("Ellbogen zur Hüfte ziehen. Oberkörper ruhig halten.", "Draw elbows towards hips. Keep torso still."))
        "ausfallschritt zurück", "reverse lunge" -> Guide(bothSides,
            listOf(58,28, 57,40, 55,69, 60,55, 61,69, 78,70, 78,94, 55,55, 54,69, 45,90, 22,94),
            lang.word("Einen Fuß zurücksetzen. Vorderen Fuß voll belasten.", "Step back. Keep the front foot planted."))
        "liegestütz", "push-up", "push-ups" -> Guide(plank,
            listOf(99,80, 87,81, 56,86, 73,90, 87,94, 34,90, 13,94),
            lang.word("Brust absenken. Körper in einer Linie halten.", "Lower the chest. Keep the body aligned."))
        "becken heben", "glute bridge" -> Guide(
            listOf(13,88, 25,91, 56,91, 42,93, 56,94, 71,71, 87,94),
            listOf(13,88, 25,91, 53,76, 42,93, 56,94, 76,64, 87,94),
            lang.word("Becken heben, bis Schulter, Hüfte und Knie eine Linie bilden.", "Raise hips to align shoulders, hips and knees."))
        "vierfüßler diagonal", "bird dog", "bird-dog" -> Guide(
            listOf(87,54, 76,60, 44,60, 76,77, 76,94, 44,91, 20,94, 72,77, 72,94, 40,91, 16,94),
            listOf(87,54, 76,60, 44,60, 93,60, 110,60, 24,60, 4,60, 72,77, 72,94, 40,91, 16,94),
            lang.word("Arm und gegenüberliegendes Bein strecken. Seite wechseln.", "Reach opposite arm and leg out. Alternate sides."))
        "dead bug" -> Guide(
            listOf(39,87, 50,91, 79,91, 50,75, 50,59, 79,68, 102,68, 46,75, 46,59, 75,68, 98,68),
            listOf(39,87, 50,91, 79,91, 34,78, 16,75, 96,77, 116,83, 46,75, 46,59, 75,68, 98,68),
            lang.word("Gegenüberliegenden Arm und Bein absenken. Rücken bleibt am Boden.", "Lower opposite arm and leg. Keep your back down."))
        "seitstütz", "seitstütz links", "seitstütz rechts", "side plank" -> Guide(
            listOf(14,65, 24,75, 54,91, 24,94, 42,94, 78,92, 102,94),
            listOf(12,68, 24,74, 55,82, 24,94, 42,94, 78,88, 102,94),
            lang.word("Ellbogen unter der Schulter. Hüfte anheben und halten.", "Elbow below shoulder. Lift hips and hold."))
        "knieheben l/r", "high knees" -> Guide(bothSides,
            listOf(59,12, 59,24, 58,54, 67,38, 82,35, 79,54, 79,74, 48,38, 53,52, 59,74, 59,94),
            lang.word("Knie abwechselnd anheben. Aufrecht bleiben.", "Alternate knee lifts. Stay tall."))
        "jab", "jab · zügig zurück", "jab · distanz halten", "jab – cross · raus", "jab – cross – jab" -> Guide(guard,
            listOf(67,15, 65,27, 55,56, 82,26, 100,25, 74,71, 78,94, 56,43, 65,27, 44,74, 30,94),
            lang.word("Jab · Führhand gerade vor und sofort zurück in die Deckung.", "Jab · extend the lead hand and return to guard."))
        else -> null
    }
}

@Composable
fun MovementGuide(name: String, lang: Language) {
    val guide = remember(name, lang) { movement(name, lang) } ?: return
    val accent = MaterialTheme.colorScheme.primary
    val body = MaterialTheme.colorScheme.onSurface
    val motion = rememberInfiniteTransition(label = "exercise")
    val phase by motion.animateFloat(0f, 1f, infiniteRepeatable(
        tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pose")
    Canvas(Modifier.fillMaxWidth().height(112.dp).semantics { contentDescription = guide.cue }) {
        val scale = minOf(size.width / 120f, size.height / 100f)
        fun coord(i: Int) = (guide.start[i] + (guide.finish[i] - guide.start[i]) * phase) * scale
        fun p(i: Int) = Offset(center.x - 60 * scale + coord(i * 2), coord(i * 2 + 1))
        fun link(i: Int, j: Int, far: Boolean = false) {
            val color = if (far) androidx.compose.ui.graphics.Color(0xFF74B6B3) else if (j >= 3) accent else body
            drawLine(color, p(i), p(j), scale * 5, StrokeCap.Round)
        }
        drawLine(body.copy(alpha = .35f), Offset(center.x - 57 * scale, 97 * scale),
            Offset(center.x + 57 * scale, 97 * scale), scale)
        if (guide.start.size == 22) {
            link(1, 7, true)
            link(7, 8, true)
            link(2, 9, true)
            link(9, 10, true)
        }
        link(0, 1)
        link(1, 2)
        link(1, 3)
        link(3, 4)
        link(2, 5)
        link(5, 6)
        drawCircle(body, 7 * scale, p(0))
    }
    Text(guide.cue, style = MaterialTheme.typography.bodyMedium)
}
