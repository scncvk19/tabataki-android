package com.example.tabataki

import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackgroundTimerTest {
    // Exercise the real onStop and foreground service, without granting location.
    // Actual screen-off power management still needs a device test.
    @Test fun timerAdvancesWhenActivityStopsWithoutGps() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var timer: TabataState
            scenario.onActivity { activity ->
                timer = ViewModelProvider(activity)[TabataState::class.java]
                timer.setManualMode()
                timer.startTimer()
                // Resume before the service has handled the first request.
                timer.togglePause()
                timer.togglePause()
            }
            scenario.moveToState(Lifecycle.State.CREATED)
            SystemClock.sleep(2500L)
            scenario.moveToState(Lifecycle.State.RESUMED)
            scenario.onActivity {
                try {
                    assertNull(timer.run)
                    assertFalse(timer.backgroundFailed)
                    assertFalse(timer.isPaused)
                    assertTrue(timer.currentState == TimerState.WORK || timer.timeLeft < 5)
                    timer.togglePause()
                    assertTrue(timer.isPaused)
                } finally {
                    timer.stopTimer()
                }
            }
        }
    }
}
