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
