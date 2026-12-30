package com.example.tabataki

// One invocation per uninterrupted period. Resuming always starts a new second.
internal suspend fun runWorkoutClock(
    now: () -> Long,
    sleep: suspend (Long) -> Unit,
    active: () -> Boolean,
    pause: () -> Unit,
    tick: () -> Unit
) {
    var last = now()
    var next = last + 1000L
    while (active()) {
        val remaining = next - now()
        if (remaining > 0) sleep(remaining)
        if (!active()) return
        val current = now()
        if (current - last > MAX_TICK_GAP_MS) {
            pause()
            return
        }
        if (current < next) continue
        last = current
        // Absorb normal scheduling jitter, never replay a backlog of ticks.
        next = maxOf(next + 1000L, current + 900L)
        tick()
    }
}

internal const val MAX_TICK_GAP_MS = 2000L
