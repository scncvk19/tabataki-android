package com.example.tabataki

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import kotlin.math.roundToInt

@Entity
data class Session(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dayId: String,
    val name: String,
    val finished: Long,
    val seconds: Int,
    val meters: Int = 0,
    val gpsSeconds: Int = 0,
    val reps: Int? = null
) {
    val pace: Int? get() = if (meters >= 100 && gpsSeconds > 0)
        (gpsSeconds * 1000.0 / meters).roundToInt() else null
}

@Entity
data class Plan(@PrimaryKey val id: Int = 1, val json: String)

@Dao
interface TrainingDao {
    @Query("SELECT * FROM Session ORDER BY finished DESC")
    fun observe(): Flow<List<Session>>

    @Query("SELECT * FROM Session ORDER BY finished DESC")
    suspend fun sessions(): List<Session>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(sessions: List<Session>): List<Long>

    @Query("UPDATE Session SET reps = :reps WHERE id = :id")
    suspend fun recordReps(id: String, reps: Int?)

    @Query("DELETE FROM Session WHERE id = :id")
    suspend fun remove(id: String)

    @Query("SELECT json FROM Plan WHERE id = 1")
    suspend fun plan(): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(plan: Plan)
}

private val slot = Regex("""^W(0?[1-9]|1[0-2])\s+([ABC])\b""", RegexOption.IGNORE_CASE)

data class Progress(val count: Int, val total: Int, val next: WorkoutDay?)

// Only complete A/B/C weeks belong to the sequence. A replay never fills another slot.
fun progress(days: List<WorkoutDay>, history: List<Session>): Progress? {
    val weeks = days.filter { it.routines.isNotEmpty() }.mapNotNull { day ->
        val match = slot.find(day.name.trim()) ?: return@mapNotNull null
        Triple(match.groupValues[1].toInt(), match.groupValues[2].uppercase(), day)
    }.groupBy { it.first }.toSortedMap()
    val schedule = weeks.values.mapNotNull { entries ->
        val byLetter = entries.associateBy { it.second }
        if (byLetter.size != 3 || entries.size != 3) null
        else byLetter.toSortedMap().values.map { it.third }
    }.flatten()
    if (schedule.isEmpty()) return null
    val done = history.map { it.dayId }.toSet()
    return Progress(schedule.count { it.id in done }, schedule.size, schedule.firstOrNull { it.id !in done })
}

fun runBlock(routines: List<Routine>): IntRange {
    val start = routines.indexOfFirst {
        it.name.startsWith("Joggen ·") || it.name == "Locker joggen" || it.name == "Laufen oder gehen"
    }
    val end = routines.indexOfFirst { it.name == "Locker ausgehen" }
    return if (start >= 0 && end >= start) start..end else routines.indices
}

fun acceptedStep(meters: Float, seconds: Float, accuracy: Float): Boolean =
    accuracy in 0f..25f && seconds in 0.5f..20f &&
        meters >= maxOf(3f, accuracy * 0.5f) && meters <= seconds * 9f
