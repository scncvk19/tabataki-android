package com.example.tabataki

import org.junit.Assert.*
import org.junit.Test

class TrainingTest {
    private val routine = Routine("r", "Test", 53, 0, 1)
    private fun day(name: String) = WorkoutDay(name, name, mutableListOf(routine))
    private fun done(day: WorkoutDay) = Session(dayId = day.id, name = day.name, finished = 42, seconds = 60)

    @Test fun weeksAdvanceOnceAndStopAtEnd() {
        val days = (1..12).flatMap { week -> "ABC".map { day("W${week.toString().padStart(2, '0')} $it · Day") } }
        val history = mutableListOf(done(day("Ruhetag")), done(days[1]))
        assertEquals(days[0], progress(days.reversed(), history)?.next)
        for (d in days) {
            history.add(done(d))
            history.add(done(d))
            assertEquals(days.firstOrNull { candidate -> history.none { it.dayId == candidate.id } },
                progress(days, history)?.next)
        }
        assertEquals(36, progress(days, history)?.count)
        assertNull(progress(days.take(2), history))
    }

    @Test fun backupRoundTripAndLegacy() {
        val d = day("A")
        val backup = Backup(listOf(d), listOf(Exercise(0, "Test", "K", "", "", true)), listOf(done(d)))
        assertEquals(backup, decodeBackup(backup.encode()))
        assertEquals(listOf(d), decodeBackup(encodeDays(listOf(d)).toString()).days)
        val delta = backup.additions(listOf(d.copy(name = "edited")), backup.exercises)
        assertTrue(delta.days.isEmpty())
        assertTrue(delta.exercises.isEmpty())
    }

    @Test fun invalidObjectsAreRejectedBeforeWriting() {
        val valid = Backup(listOf(day("A"))).encode()
        listOf("{}", valid + "garbage", valid.replace("53", "-1"),
            """{"days":[],"custom_exercises":[{}]}""",
            Backup(listOf(day("A").copy(routines = mutableListOf(routine, routine)))).encode()
        ).forEach { text -> assertTrue(runCatching { decodeBackup(text) }.isFailure) }
    }

    @Test fun mixedImportKeepsLocalChangesAndIncludesNewItemsOnce() {
        val existing = day("A")
        val incoming = day("B")
        val old = Exercise(1, "Squat", "Legs", "Edited", "", true)
        val conflict = old.copy(id = 0, name = " squat ", category = "LEGS", description = "Other")
        val extra = old.copy(id = 0, name = "Lunge")
        val merged = Backup(listOf(existing, incoming, incoming), listOf(conflict, extra, extra))
            .additions(listOf(existing.copy(name = "Local")), listOf(old))
        assertEquals(listOf(incoming), merged.days)
        assertEquals(listOf(extra), merged.exercises)
    }

    @Test fun backupPreservesRunAndReps() {
        val run = done(day("B")).copy(finished = 1798626000000L, meters = 4200, gpsSeconds = 2100, reps = 9)
        val backup = Backup(emptyList(), history = listOf(run))
        val input = ("\uFEFF" + backup.encode()).reader().use { it.readBackup() }
        assertEquals(backup, decodeBackup(input))
    }

    @Test fun eachMovementKeepsTheSameJointsInBothFrames() {
        val names = listOf("Kniebeuge", "Hüftknick", "Rudern mit Hanteln", "Ausfallschritt zurück",
            "Liegestütz", "Becken heben", "Vierfüßler diagonal", "Dead Bug", "Seitstütz", "Knieheben L/R", "Jab")
        names.forEach { name ->
            val guide = checkNotNull(movement(name, Language.DE))
            assertEquals(name, guide.start.size, guide.finish.size)
            assertTrue(guide.start.size == 14 || guide.start.size == 22)
        }
    }

    @Test fun gpsRejectsNoiseAndLargeGaps() {
        assertTrue(acceptedStep(5f, 2f, 6f))
        assertFalse(acceptedStep(1f, 1f, 4f))
        assertFalse(acceptedStep(150f, 2f, 5f))
        assertFalse(acceptedStep(30f, 30f, 4f))
        assertFalse(acceptedStep(10f, 2f, 40f))
        assertEquals(360, done(day("B")).copy(meters = 4000, gpsSeconds = 1440).pace)
        assertNull(done(day("A")).pace)
        assertEquals(1..2, runBlock(listOf("Warm-up", "Locker joggen", "Locker ausgehen", "Core")
            .map { routine.copy(name = it) }))
    }
}
