package com.example.tabataki

import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

internal const val ARM = 14f
internal const val LEG = 20f

internal data class Point(val x: Float, val y: Float) {
    fun towards(other: Point, t: Float) = Point(x + (other.x - x) * t, y + (other.y - y) * t)
}

// hip x, hip y, torso angle, head tilt, torso length, spine curve, then x, y, bend for four limbs.
internal class Pose(val values: List<Float>) {
    fun towards(other: Pose, t: Float) = Pose(values.zip(other.values) { a, b -> a + (b - a) * t })

    val hip get() = Point(values[0], values[1])
    val shoulder get() = along(hip, values[2], values[4])
    val head get() = along(shoulder, values[2] + values[3], 11f)
    val spine: Point get() {
        val middle = hip.towards(shoulder, .5f)
        return along(middle, values[2] - 90, values[5])
    }

    // A hand or foot that is out of reach stays on the line towards its target.
    fun end(limb: Int): Point {
        val root = root(limb)
        val target = Point(values[6 + limb * 3], values[7 + limb * 3])
        val reach = 2 * length(limb) / hypot(target.x - root.x, target.y - root.y).coerceAtLeast(.01f)
        return if (reach < 1) root.towards(target, reach) else target
    }

    // Elbow or knee between a fixed root and the hand or foot.
    fun joint(limb: Int): Point {
        val root = root(limb)
        val end = end(limb)
        val length = length(limb)
        val dx = end.x - root.x
        val dy = end.y - root.y
        val distance = hypot(dx, dy).coerceAtLeast(.01f)
        val side = if (limb % 2 == 0) -1 else 1
        // Nearly stretched limbs are drawn straight, otherwise a small gap already looks like a bent knee.
        val slack = ((.93f - distance / (2 * length)) / .1f).coerceIn(0f, 1f)
        val height = sqrt((length * length - distance * distance / 4).coerceAtLeast(0f)) *
            values[8 + limb * 3] * side * slack
        return Point((root.x + end.x) / 2 + dy / distance * height,
            ((root.y + end.y) / 2 - dx / distance * height).coerceAtMost(94f))
    }

    private fun root(limb: Int) = if (limb % 2 == 0) shoulder else hip
    private fun length(limb: Int) = if (limb % 2 == 0) ARM else LEG

    private fun along(from: Point, degrees: Float, length: Float): Point {
        val angle = Math.toRadians(degrees.toDouble())
        return Point(from.x + length * sin(angle).toFloat(), from.y - length * cos(angle).toFloat())
    }
}

internal class Movement(val names: List<String>, val poses: List<Pose>, val props: List<List<String>>) {
    val stepMillis get() = when (poses.size) { 1, 2 -> 1400; 3 -> 1000; else -> 550 }

    // Runs through all poses and back to the first one.
    fun pose(progress: Float): Pose {
        val index = progress.toInt()
        val t = progress - index
        return poses[index % poses.size].towards(poses[(index + 1) % poses.size], t * t * (3 - 2 * t))
    }
}

internal val movements: List<Movement> by lazy {
    movementTable.lines().map { line ->
        val parts = line.split("|").map { it.trim() }
        Movement(
            names = parts[0].split(";").map { it.trim() },
            poses = parts[1].split(">").map(::parsePose),
            props = parts.getOrNull(2)?.split(";")?.map { it.trim().split(" ") }.orEmpty()
        )
    }
}

private fun parsePose(text: String): Pose {
    val groups = text.trim().split("/").map { group -> group.trim().split(" ").map { it.toFloat() } }
    val defaults = listOf(0f, 0f, 0f, 0f, 30f, 0f)
    fun limb(values: List<Float>) = if (values.size == 2) values + 1f else values
    val near = groups.drop(1).map(::limb)
    val far = listOf(near.getOrElse(2) { near[0] }, near.getOrElse(3) { near[1] })
    return Pose(groups[0] + defaults.drop(groups[0].size) + (near.take(2) + far).flatten())
}

private val byName by lazy { movements.flatMap { m -> m.names.map { it.lowercase() to m } }.toMap() }

// Exact catalog names in every language come first, then typical words of self-made exercises.
// Single boxing actions such as "block" are only used inside a combination.
internal fun movementKey(name: String): String? =
    (ExerciseTexts.key(name) ?: name.trim()).takeIf {
        it.lowercase() in byName && it.lowercase() !in boxingMovements && it.lowercase() != "guard"
    } ?: movementByWords(name)

internal fun movementFor(name: String): Movement? = movementKey(name)?.let { key ->
    byName[key.lowercase()] ?: key.split(STEP).map { byName.getValue(it) }.let { steps ->
        Movement(listOf(key), steps.flatMap { it.poses }, emptyList())
    }
}

@Composable
fun MovementGuide(name: String, description: String) {
    val texts = ExerciseTexts.loaded
    val movement = remember(name, texts) { movementFor(name) } ?: return
    val accent = MaterialTheme.colorScheme.primary
    val body = MaterialTheme.colorScheme.onSurface
    val transition = rememberInfiniteTransition(label = "exercise")
    val count = movement.poses.size
    val progress by transition.animateFloat(0f, count.toFloat(), InfiniteRepeatableSpec(
        tween(count * movement.stepMillis, easing = LinearEasing)), label = "pose")
    Canvas(Modifier.fillMaxWidth().height(140.dp).semantics { contentDescription = description }) {
        drawMovement(movement, progress, body, accent)
    }
}

private val farColor = Color(0xFF74B6B3)
private const val TOP = -18f

internal fun DrawScope.drawMovement(movement: Movement, progress: Float, body: Color, accent: Color) {
    val scale = minOf(size.width / 124f, size.height / 116f)
    val left = center.x - 60 * scale
    fun at(p: Point) = Offset(left + p.x * scale, (p.y - TOP) * scale)
    fun line(a: Point, b: Point, color: Color, width: Float) =
        drawLine(color, at(a), at(b), width * scale, StrokeCap.Round)
    fun dot(p: Point, radius: Float, color: Color) = drawCircle(color, radius * scale, at(p))
    fun ring(p: Point, radius: Float, color: Color) =
        drawCircle(color, radius * scale, at(p), style = Stroke(2 * scale))

    val pose = movement.pose(progress)
    val thing = body.copy(alpha = .45f)
    val load = Color(0xFFD9A441)
    line(Point(3f, 96.5f), Point(117f, 96.5f), body.copy(alpha = .3f), 1f)

    val hands = listOf(pose.end(0), pose.end(2))
    val middle = hands[0].towards(hands[1], .5f)
    // Equipment that stands behind the figure.
    movement.props.forEach { prop ->
        val n = prop.drop(1).mapNotNull { it.toFloatOrNull() }
        when (prop[0]) {
            "line" -> line(Point(n[0], n[1]), Point(n[2], n[3]), thing, 2f)
            "box" -> drawRect(thing, at(Point(n[0], n[1])), Size(n[2] * scale, n[3] * scale))
            "ring" -> if (n.isEmpty()) ring(hands[0], 4f, load) else ring(Point(n[0], n[1]), n[2], thing)
            "ball" -> dot(Point(n[0], n[1]), n[2], load)
            "dot" -> dot(Point(n[0], n[1]), 3f, load)
            "rope" -> line(middle, Point(n[0], n[1]), load, 1.2f)
            "handrope" -> line(hands[0], Point(n[0], n[1]), load, 1.2f)
            "ropes" -> hands.forEachIndexed { i, hand -> line(hand, Point(n[i * 2], n[i * 2 + 1]), load, 1.5f) }
            "skiprope" -> {
                // Passes below the feet while they are in the air and overhead on landing.
                val lift = (94f - pose.end(1).y) / 8f
                val bow = Path().apply {
                    val start = at(hands[0])
                    val end = at(hands[1])
                    val peak = at(Point(60f, -62f + lift * 210f))
                    moveTo(start.x, start.y)
                    quadraticTo(peak.x, peak.y, end.x, end.y)
                }
                drawPath(bow, load, style = Stroke(1.2f * scale))
            }
        }
    }

    listOf(2 to farColor, 3 to farColor, 0 to accent, 1 to accent).forEach { (limb, color) ->
        val root = if (limb % 2 == 0) pose.shoulder else pose.hip
        val joint = pose.joint(limb)
        line(root, joint, color, 4.5f)
        line(joint, pose.end(limb), color, 4.5f)
    }
    val back = Path().apply {
        val hip = at(pose.hip)
        val bend = at(pose.spine.let { Point(it.x * 2 - (pose.hip.x + pose.shoulder.x) / 2,
            it.y * 2 - (pose.hip.y + pose.shoulder.y) / 2) })
        val shoulder = at(pose.shoulder)
        moveTo(hip.x, hip.y)
        quadraticTo(bend.x, bend.y, shoulder.x, shoulder.y)
    }
    drawPath(back, body, style = Stroke(5.5f * scale, cap = StrokeCap.Round))
    dot(pose.head, 6.5f, body)

    // Equipment held or worn by the figure.
    fun plate(p: Point) {
        ring(p, 8f, load)
        dot(p, 2f, load)
    }
    movement.props.forEach { prop ->
        when (prop[0]) {
            "hands" -> when (prop[1]) {
                "plate" -> plate(middle)
                "ball" -> dot(middle, 6f, load)
                "grip" -> dot(middle, 3f, load)
                else -> hands.distinct().forEach { dot(it, 4f, load) }
            }
            "hand" -> dot(hands[0], 4f, load)
            // Highlight the moving upper back, with both elbows extended.
            "scapula" -> line(pose.spine, pose.spine.towards(pose.shoulder, .65f), load, 5f)
            "back" -> if (prop[1] == "plate") plate(pose.shoulder)
                else line(pose.hip, pose.shoulder, load, 1.5f)
            "hip" -> plate(Point(pose.hip.x, pose.hip.y - 5))
            "foot" -> pose.end(1).let { line(Point(it.x - 6, it.y - 11), Point(it.x + 8, it.y + 11), load, 2.5f) }
            "toe" -> line(pose.end(1), Point(prop[1].toFloat(), prop[2].toFloat()), accent, 4f)
            "band" -> line(hands[0], hands[1], load, 1.8f)
            "kneeband" -> line(pose.joint(1), pose.joint(3), load, 1.8f)
            "bar" -> {
                line(Point(22f, middle.y), Point(98f, middle.y), load, 1.8f)
                listOf(22f, 98f).forEach { line(Point(it, middle.y - 10), Point(it, middle.y + 10), load, 4f) }
            }
            "yoke" -> {
                val y = pose.shoulder.y - 1
                line(Point(24f, y), Point(96f, y), load, 3f)
                listOf(24f, 96f).forEach { line(Point(it, y - 12), Point(it, y + 58), load, 3f) }
            }
            // Shows where the head is turned to, taken from the slight curve of the spine.
            "face" -> line(pose.head, Point(pose.head.x + pose.values[5] * 11, pose.head.y + 1), body, 3f)
            "palm" -> hands[0].let { line(it, Point(it.x + (hands[1].x - 82) * .8f, it.y - 6), accent, 3.5f) }
        }
    }
}
