package com.example.tabataki

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ReviewRegressionTest {
    @Test fun lockingWithoutGpsDoesNotPauseAnActiveTimer() {
        var pauses = 0
        val timer = WorkoutBackground(null, Language.DE) { pauses++ }
        repeat(3) {
            timer.visibilityChanged(visible = false)
            timer.visibilityChanged(visible = true)
        }
        assertNull(timer.run)
        assertEquals(0, pauses)
        timer.unavailable()
        assertTrue(timer.failed)
        assertEquals(0, pauses)
        timer.visibilityChanged(visible = false)
        assertEquals(1, pauses)
    }

    @Test fun failureAfterImmediateLockPausesWithAndWithoutGps() {
        for (run in listOf(null, RunTracker())) {
            var pauses = 0
            val timer = WorkoutBackground(run, Language.DE) { pauses++ }
            timer.visibilityChanged(visible = false)
            assertEquals(0, pauses)
            timer.unavailable()
            assertEquals(1, pauses)
        }
    }

    @Test fun halfHourInterruptionPausesBeforeFinalTickAndResumeStartsFresh() = runBlocking {
        var now = 0L
        var paused = false
        var gpsSeconds = 0
        val history = mutableListOf<Int>()
        suspend fun runUntilDone() = runWorkoutClock(
            now = { now },
            sleep = { delay ->
                now += delay
                if (now == 31_000L) now += 1_800_000L
            },
            active = { !paused && history.isEmpty() },
            pause = { paused = true },
            tick = {
                gpsSeconds++
                if (gpsSeconds == 31) history.add(gpsSeconds)
            }
        )
        runUntilDone()
        assertTrue(paused)
        assertTrue(history.isEmpty())
        assertEquals(30, gpsSeconds)
        now += 900_000L
        val resumedAt = now
        paused = false
        runUntilDone()
        assertEquals(1000L, now - resumedAt)
        assertEquals(listOf(31), history)
    }

    @Test fun delayedTickDoesNotTriggerRapidCatchUp() = runBlocking {
        var now = 0L
        val ticks = mutableListOf<Long>()
        runWorkoutClock({ now }, { now += it + if (ticks.isEmpty()) 950L else 0L },
            { ticks.size < 3 }, { fail("unexpected pause") }, { ticks.add(now) })
        // One shortened interval, then a full second on the new schedule.
        assertEquals(listOf(1950L, 2850L, 3850L), ticks)
    }

    @Test fun stopWhileSleepingDoesNotTick() = runBlocking {
        var running = true
        runWorkoutClock({ 0L }, { running = false }, { running },
            { fail("already stopped") }, { fail("tick after stop") })
    }

    private val routine = """{"id":"r","name":"Test","work":"20","rest":"0","rounds":"3"}"""
    private fun read(json: String) = decodeLegacyDays(json, "Unbenannt")

    @Test fun legacyNumericTextIsConvertedOnlyForStoredDays() {
        val json = """[{"id":"d","name":"Tag","routines":[$routine]}]"""
        val days = read(json)
        assertEquals(Routine("r", "Test", 20, 0, 3), days.single().routines.single())
        assertTrue(runCatching { decodeBackup(json) }.isFailure)
        assertEquals(days, decodeBackup(Backup(days).encode()).days)
    }

    @Test fun missingRoutineListDoesNotHideTheFollowingDay() {
        val json = """[{"id":"d","name":"A"},{"id":"e","name":"B","routines":[$routine]}]"""
        val days = read(json)
        assertEquals(listOf("A", "B"), days.map { it.name })
        assertTrue(days.first().routines.isEmpty())
        assertEquals(1, days.last().routines.size)
    }

    @Test fun blankDayGetsAName() {
        assertEquals("Unbenannt", read("""[{"id":"d","name":"  ","routines":[]}]""").single().name)
    }

    @Test fun duplicateKeysStayStableAndDoNotDisplaceRealIds() {
        val json = """[{"id":"d","name":"A","routines":[$routine,$routine]},
            {"id":"d","name":"B"},{"id":"legacy-1","name":"C"}]"""
        val days = read(json)
        assertEquals(3, days.map { it.id }.distinct().size)
        assertEquals("d", days.first().id)
        assertEquals("legacy-1", days.last().id)
        assertEquals(2, days.first().routines.map { it.id }.distinct().size)
        assertEquals(days, read(json))
        assertEquals(days, decodeBackup(Backup(days).encode()).days)
    }
}
