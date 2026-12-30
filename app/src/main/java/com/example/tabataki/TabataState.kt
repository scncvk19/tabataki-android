package com.example.tabataki

import android.content.Context
import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// --- Tabata State & Logic ---

enum class TimerState { IDLE, PREPARE, WORK, REST, DONE }

class TabataState(private val context: Application) : AndroidViewModel(context) {
    val plans = RoutineRepository(context, viewModelScope)
    val journal = TabatakiDatabase.getDatabase(context).trainingDao()
    val coach = Coach(context)
    var run by mutableStateOf<RunTracker?>(null)
        private set
    var gps by mutableStateOf(false)
    var dayId by mutableStateOf("")
        private set
    var saveFailed by mutableStateOf(false)
    private var elapsed = 0
    private var runRange = IntRange.EMPTY
    private var clock: Job? = null

    private val settingsPrefs = context.getSharedPreferences("tabataki_settings", Context.MODE_PRIVATE)
    var speech by mutableStateOf(settingsPrefs.getBoolean("speech", true))
        private set

    fun changeSpeech(enabled: Boolean) {
        speech = enabled
        if (!enabled) coach.silence()
        settingsPrefs.edit().putBoolean("speech", enabled).apply()
    }

    private val deviceLanguage = Language.entries.firstOrNull {
        it.name.equals(java.util.Locale.getDefault().language, ignoreCase = true)
    } ?: Language.EN

    var appLang by mutableStateOf(
        try {
            Language.valueOf(settingsPrefs.getString("app_lang", deviceLanguage.name) ?: deviceLanguage.name)
        } catch (_: Exception) {
            Language.EN 
        }
    )
    
    fun setLanguage(l: Language) {
        appLang = l
        settingsPrefs.edit().putString("app_lang", l.name).apply()
    }

    var isManualMode by mutableStateOf(true)
    var manualWorkTime by mutableIntStateOf(20)
    var manualRestTime by mutableIntStateOf(10)
    var manualTotalRounds by mutableIntStateOf(8)

    var activeDayName by mutableStateOf(" ")
    var activePlaylist by mutableStateOf<kotlin.collections.List<Routine>>(emptyList())
    var currentRoutineIndex by mutableIntStateOf(0)

    var currentState by mutableStateOf(TimerState.IDLE)
        private set
    var currentRound by mutableIntStateOf(1)
        private set
    var timeLeft by mutableIntStateOf(0)
        private set
        
    var isPaused by mutableStateOf(false)
        private set

    val currentWorkTime: Int get() = if (isManualMode) manualWorkTime else activePlaylist.getOrNull(currentRoutineIndex)?.work ?: 20
    val currentRestTime: Int get() = if (isManualMode) manualRestTime else activePlaylist.getOrNull(currentRoutineIndex)?.rest ?: 10
    val currentTotalRounds: Int get() = if (isManualMode) manualTotalRounds else activePlaylist.getOrNull(currentRoutineIndex)?.rounds ?: 8
    val currentRoutineName: String get() = if (isManualMode) AppStrings.get(appLang, "custom") else activePlaylist.getOrNull(currentRoutineIndex)?.name ?: " "

    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    } catch (_: RuntimeException) {
        null
    }

    override fun onCleared() {
        run?.let { RunService.finish(context, it) }
        coach.close()
        toneGenerator?.release()
    }

    fun applyPlaylist(day: WorkoutDay) {
        stopTimer()
        dayId = day.id
        gps = false
        activePlaylist = day.routines
        activeDayName = day.name
        isManualMode = false
        currentRoutineIndex = 0
    }

    fun setManualMode() {
        stopTimer()
        dayId = ""
        gps = false
        isManualMode = true
        activePlaylist = emptyList()
        activeDayName = " "
        currentRoutineIndex = 0
    }

    fun startTimer() {
        if (clock?.isActive == true || (!isManualMode && activePlaylist.isEmpty())) return
        currentRoutineIndex = 0
        elapsed = 0
        runRange = runBlock(activePlaylist)
        run = if (gps && context.preciseLocation()) RunTracker().also {
            RunService.start(context, it)
        } else null
        gps = false
        currentState = TimerState.PREPARE
        timeLeft = 5
        currentRound = 1
        isPaused = false
        onPhase()
        launchClock()
    }

    private fun launchClock() {
        clock = viewModelScope.launch {
            runWorkoutClock(
                now = SystemClock::elapsedRealtime,
                sleep = { delay(it) },
                active = { !isPaused && currentState != TimerState.DONE && currentState != TimerState.IDLE },
                pause = ::pauseTimer,
                tick = ::tick
            )
        }
    }

    fun onBackground() {
        if (run?.foreground != true) pauseTimer()
    }

    private fun pauseTimer() {
        if (isPaused || currentState == TimerState.IDLE || currentState == TimerState.DONE) return
        isPaused = true
        clock?.cancel()
        coach.silence()
        onPhase()
    }

    private fun onPhase() {
        run?.updateState(running = !isPaused, inRunBlock = isManualMode || currentRoutineIndex in runRange)
        if (isPaused || !speech || isManualMode) return
        if (currentState == TimerState.PREPARE) coach.say(appLang, currentRoutineName)
        if (currentRoutineName.startsWith("Joggen ·")) {
            if (currentState == TimerState.REST) coach.say(appLang, "Gehen")
            if (currentState == TimerState.WORK) coach.say(appLang, "Joggen")
        }
    }

    private fun complete() {
        currentState = TimerState.DONE
        coach.silence()
        val track = run
        track?.let { RunService.finish(context, it) }
        val record = Session(dayId = dayId, name = if (isManualMode) currentRoutineName else activeDayName,
            finished = System.currentTimeMillis(), seconds = elapsed,
            meters = track?.meters?.roundToInt() ?: 0, gpsSeconds = track?.seconds ?: 0)
        saveFailed = false
        viewModelScope.launch {
            try {
                journal.add(listOf(record))
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                saveFailed = true
            }
        }
    }

    fun togglePause() {
        if (!isPaused) return pauseTimer()
        isPaused = false
        onPhase()
        launchClock()
    }

    fun stopTimer() {
        clock?.cancel()
        coach.silence()
        run?.let { RunService.finish(context, it) }
        run = null
        currentState = TimerState.IDLE
        timeLeft = 0
        currentRound = 1
        isPaused = false
        if (!isManualMode) currentRoutineIndex = 0
    }

    private fun tick() {
        elapsed++
        run?.tick()
        if (timeLeft > 0) {
            if (timeLeft in 1..3) {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 200)
            }
            timeLeft -= 1
        } else {
            when (currentState) {
                TimerState.PREPARE -> {
                    playOpeningBell()
                    currentState = TimerState.WORK
                    timeLeft = currentWorkTime
                }
                TimerState.WORK -> {
                    playFinishBell()
                    if (currentRound < currentTotalRounds) {
                        currentState = TimerState.REST
                        timeLeft = currentRestTime
                    } else {
                        if (!isManualMode && currentRoutineIndex < activePlaylist.size - 1) {
                            currentRoutineIndex++
                            currentRound = 1
                            currentState = TimerState.PREPARE
                            timeLeft = 5
                        } else {
                            complete()
                        }
                    }
                }
                TimerState.REST -> {
                    playOpeningBell()
                    currentRound += 1
                    currentState = TimerState.WORK
                    timeLeft = currentWorkTime
                }
                else -> return
            }
            if (currentState != TimerState.DONE) onPhase()
        }
    }

    private fun playOpeningBell() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 500)
    }

    private fun playFinishBell() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 800)
    }
}
