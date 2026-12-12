package io.github.mrrobashcroft.timekeeper.ui

import android.os.SystemClock
import android.view.KeyEvent
import androidx.lifecycle.viewModelScope
import com.thelightphone.lp3Keyboard.ui.LightDeviceKeys
import com.thelightphone.sdk.LightVibrator
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.audio.LightAudio
import io.github.mrrobashcroft.timekeeper.audio.WatchBeepPlayer
import io.github.mrrobashcroft.timekeeper.data.model.IntervalPhase
import io.github.mrrobashcroft.timekeeper.data.model.IntervalPreset
import io.github.mrrobashcroft.timekeeper.data.model.LapSplit
import io.github.mrrobashcroft.timekeeper.data.model.WatchMode
import io.github.mrrobashcroft.timekeeper.data.model.WorkoutLog
import io.github.mrrobashcroft.timekeeper.data.repository.TimekeeperRepository
import io.github.mrrobashcroft.timekeeper.ui.modes.TimerSetupField
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

class TimekeeperViewModel(
    private val repository: TimekeeperRepository
) : LightViewModel<Unit>() {

    private var beepPlayer: WatchBeepPlayer? = null

    fun setAudioAndVibrator(vibrator: LightVibrator, lightAudio: LightAudio?) {
        if (beepPlayer == null) {
            beepPlayer = WatchBeepPlayer(vibrator, lightAudio)
        }
    }

    // Current Mode State
    private val _currentMode = MutableStateFlow(WatchMode.STOPWATCH)
    val currentMode: StateFlow<WatchMode> = _currentMode.asStateFlow()

    // Hourly Chime (SIG)
    private val _hourlyChimeEnabled = MutableStateFlow(false)
    val hourlyChimeEnabled: StateFlow<Boolean> = _hourlyChimeEnabled.asStateFlow()

    // Workout Logs & Presets
    private val _workoutLogs = MutableStateFlow<List<WorkoutLog>>(emptyList())
    val workoutLogs: StateFlow<List<WorkoutLog>> = _workoutLogs.asStateFlow()

    private val _selectedLog = MutableStateFlow<WorkoutLog?>(null)
    val selectedLog: StateFlow<WorkoutLog?> = _selectedLog.asStateFlow()

    private val _intervalPresets = MutableStateFlow<List<IntervalPreset>>(emptyList())
    val intervalPresets: StateFlow<List<IntervalPreset>> = _intervalPresets.asStateFlow()

    // --- STOPWATCH STATE ---
    private val _stopwatchElapsedMillis = MutableStateFlow(0L)
    val stopwatchElapsedMillis: StateFlow<Long> = _stopwatchElapsedMillis.asStateFlow()

    private val _isStopwatchRunning = MutableStateFlow(false)
    val isStopwatchRunning: StateFlow<Boolean> = _isStopwatchRunning.asStateFlow()

    private val _stopwatchLaps = MutableStateFlow<List<LapSplit>>(emptyList())
    val stopwatchLaps: StateFlow<List<LapSplit>> = _stopwatchLaps.asStateFlow()

    private var stopwatchJob: Job? = null
    private var stopwatchStartTime = 0L
    private var stopwatchAccumulated = 0L
    private var lastLapSplitTime = 0L

    // --- INTERVALS STATE ---
    private val _activeIntervalPreset = MutableStateFlow(IntervalPreset(id = "default", name = "Coaching"))
    val activeIntervalPreset: StateFlow<IntervalPreset> = _activeIntervalPreset.asStateFlow()

    private val _intervalPhase = MutableStateFlow(IntervalPhase.WARM)
    val intervalPhase: StateFlow<IntervalPhase> = _intervalPhase.asStateFlow()

    private val _intervalPhaseRemainingSec = MutableStateFlow(180)
    val intervalPhaseRemainingSec: StateFlow<Int> = _intervalPhaseRemainingSec.asStateFlow()

    private val _intervalCurrentRep = MutableStateFlow(1)
    val intervalCurrentRep: StateFlow<Int> = _intervalCurrentRep.asStateFlow()

    private val _intervalCurrentSet = MutableStateFlow(1)
    val intervalCurrentSet: StateFlow<Int> = _intervalCurrentSet.asStateFlow()

    private val _isIntervalRunning = MutableStateFlow(false)
    val isIntervalRunning: StateFlow<Boolean> = _isIntervalRunning.asStateFlow()

    private var intervalJob: Job? = null

    // --- TIMER STATE ---
    private val _timerDurationMillis = MutableStateFlow(300_000L) // Default 5 mins
    private val _timerRemainingMillis = MutableStateFlow(300_000L)
    val timerRemainingMillis: StateFlow<Long> = _timerRemainingMillis.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private val _isTimerEditing = MutableStateFlow(false)
    val isTimerEditing: StateFlow<Boolean> = _isTimerEditing.asStateFlow()

    private val _timerEditField = MutableStateFlow(TimerSetupField.NONE)
    val timerEditField: StateFlow<TimerSetupField> = _timerEditField.asStateFlow()

    private val _timerAutoRepeat = MutableStateFlow(false)
    val timerAutoRepeat: StateFlow<Boolean> = _timerAutoRepeat.asStateFlow()

    private var timerJob: Job? = null
    private var hourlyChimeCheckJob: Job? = null
    private var lastChimeHour = -1

    init {
        viewModelScope.launch {
            repository.workoutLogs.collect { _workoutLogs.value = it }
        }
        viewModelScope.launch {
            repository.intervalPresets.collect { presets ->
                _intervalPresets.value = presets
                if (presets.isNotEmpty()) {
                    _activeIntervalPreset.value = presets.first()
                    resetIntervals()
                }
            }
        }
        viewModelScope.launch {
            repository.hourlyChimeEnabled.collect { _hourlyChimeEnabled.value = it }
        }
        startHourlyChimeObserver()
    }

    // --- MODE SWITCHING ---
    fun cycleMode() {
        beepPlayer?.playClick()
        _currentMode.value = _currentMode.value.next()
    }

    fun selectLog(log: WorkoutLog?) {
        beepPlayer?.playClick()
        _selectedLog.value = log
    }

    fun toggleHourlyChime() {
        beepPlayer?.playClick()
        val newStatus = !_hourlyChimeEnabled.value
        _hourlyChimeEnabled.value = newStatus
        viewModelScope.launch { repository.setHourlyChimeEnabled(newStatus) }
    }

    // --- STOPWATCH ACTIONS ---
    fun toggleStopwatch() {
        beepPlayer?.playClick()
        if (_isStopwatchRunning.value) {
            pauseStopwatch()
        } else {
            startStopwatch()
        }
    }

    private fun startStopwatch() {
        _isStopwatchRunning.value = true
        stopwatchStartTime = SystemClock.elapsedRealtime()
        stopwatchJob = viewModelScope.launch {
            while (_isStopwatchRunning.value) {
                _stopwatchElapsedMillis.value = stopwatchAccumulated + (SystemClock.elapsedRealtime() - stopwatchStartTime)
                delay(10)
            }
        }
    }

    private fun pauseStopwatch() {
        _isStopwatchRunning.value = false
        stopwatchAccumulated = _stopwatchElapsedMillis.value
        stopwatchJob?.cancel()
    }

    fun lapOrResetStopwatch() {
        beepPlayer?.playClick()
        if (_isStopwatchRunning.value) {
            // Add Lap
            val currentTotal = _stopwatchElapsedMillis.value
            val lapDuration = currentTotal - lastLapSplitTime
            lastLapSplitTime = currentTotal

            val newLap = LapSplit(
                lapNumber = _stopwatchLaps.value.size + 1,
                lapDurationMillis = lapDuration,
                splitTimeMillis = currentTotal
            )
            _stopwatchLaps.value = _stopwatchLaps.value + newLap
        } else {
            // If stopped and has data, save to log first then reset
            if (_stopwatchElapsedMillis.value > 0) {
                saveStopwatchSession()
            }
            resetStopwatch()
        }
    }

    private fun resetStopwatch() {
        pauseStopwatch()
        _stopwatchElapsedMillis.value = 0L
        stopwatchAccumulated = 0L
        lastLapSplitTime = 0L
        _stopwatchLaps.value = emptyList()
    }

    private fun saveStopwatchSession() {
        val total = _stopwatchElapsedMillis.value
        if (total <= 0) return
        val log = WorkoutLog(
            id = UUID.randomUUID().toString(),
            dateEpochMillis = System.currentTimeMillis(),
            type = "STOPWATCH",
            totalDurationMillis = total,
            laps = _stopwatchLaps.value
        )
        viewModelScope.launch { repository.saveWorkoutLog(log) }
    }

    // --- INTERVALS ACTIONS ---
    fun toggleIntervals() {
        beepPlayer?.playClick()
        if (_isIntervalRunning.value) {
            pauseIntervals()
        } else {
            startIntervals()
        }
    }

    private fun startIntervals() {
        _isIntervalRunning.value = true
        intervalJob = viewModelScope.launch {
            while (_isIntervalRunning.value) {
                delay(1000)
                if (_intervalPhaseRemainingSec.value > 1) {
                    _intervalPhaseRemainingSec.value -= 1
                } else {
                    advanceIntervalPhase()
                }
            }
        }
    }

    private fun pauseIntervals() {
        _isIntervalRunning.value = false
        intervalJob?.cancel()
    }

    fun resetIntervals() {
        beepPlayer?.playClick()
        pauseIntervals()
        val preset = _activeIntervalPreset.value
        _intervalPhase.value = IntervalPhase.WARM
        _intervalPhaseRemainingSec.value = preset.warmupSec
        _intervalCurrentRep.value = 1
        _intervalCurrentSet.value = 1
    }

    private fun advanceIntervalPhase() {
        val preset = _activeIntervalPreset.value
        when (_intervalPhase.value) {
            IntervalPhase.WARM -> {
                _intervalPhase.value = IntervalPhase.RUN
                _intervalPhaseRemainingSec.value = preset.runSec
                beepPlayer?.playPhaseBeep()
            }
            IntervalPhase.RUN -> {
                _intervalPhase.value = IntervalPhase.REST
                _intervalPhaseRemainingSec.value = preset.restSec
                beepPlayer?.playPhaseBeep()
            }
            IntervalPhase.REST -> {
                if (_intervalCurrentRep.value < preset.reps) {
                    _intervalCurrentRep.value += 1
                    _intervalPhase.value = IntervalPhase.RUN
                    _intervalPhaseRemainingSec.value = preset.runSec
                    beepPlayer?.playPhaseBeep()
                } else if (_intervalCurrentSet.value < preset.sets) {
                    _intervalCurrentSet.value += 1
                    _intervalCurrentRep.value = 1
                    _intervalPhase.value = IntervalPhase.SET_REST
                    _intervalPhaseRemainingSec.value = preset.interSetRestSec
                    beepPlayer?.playPhaseBeep()
                } else {
                    _intervalPhase.value = IntervalPhase.COOL
                    _intervalPhaseRemainingSec.value = preset.cooldownSec
                    beepPlayer?.playPhaseBeep()
                }
            }
            IntervalPhase.SET_REST -> {
                _intervalPhase.value = IntervalPhase.RUN
                _intervalPhaseRemainingSec.value = preset.runSec
                beepPlayer?.playPhaseBeep()
            }
            IntervalPhase.COOL -> {
                _intervalPhase.value = IntervalPhase.FINISHED
                _intervalPhaseRemainingSec.value = 0
                pauseIntervals()
                beepPlayer?.playPhaseBeep(isFinal = true)
                // Save completed interval session to history
                val log = WorkoutLog(
                    id = UUID.randomUUID().toString(),
                    dateEpochMillis = System.currentTimeMillis(),
                    type = "INTERVAL",
                    totalDurationMillis = preset.totalDurationSec * 1000L
                )
                viewModelScope.launch { repository.saveWorkoutLog(log) }
            }
            IntervalPhase.FINISHED -> resetIntervals()
        }
    }

    // --- TIMER ACTIONS ---
    fun toggleTimer() {
        beepPlayer?.playClick()
        if (_isTimerEditing.value) {
            confirmTimerEdit()
            return
        }
        if (_isTimerRunning.value) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    private fun startTimer() {
        if (_timerRemainingMillis.value <= 0) return
        _isTimerRunning.value = true
        var lastTime = SystemClock.elapsedRealtime()
        timerJob = viewModelScope.launch {
            while (_isTimerRunning.value) {
                delay(50)
                val now = SystemClock.elapsedRealtime()
                val delta = now - lastTime
                lastTime = now

                val newRemaining = _timerRemainingMillis.value - delta
                if (newRemaining > 0) {
                    _timerRemainingMillis.value = newRemaining
                } else {
                    _timerRemainingMillis.value = 0L
                    _isTimerRunning.value = false
                    beepPlayer?.playPhaseBeep(isFinal = true)

                    if (_timerAutoRepeat.value) {
                        delay(1000)
                        _timerRemainingMillis.value = _timerDurationMillis.value
                        startTimer()
                    }
                }
            }
        }
    }

    private fun pauseTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        beepPlayer?.playClick()
        pauseTimer()
        _timerRemainingMillis.value = _timerDurationMillis.value
    }

    fun toggleTimerEdit() {
        beepPlayer?.playClick()
        if (!_isTimerEditing.value) {
            pauseTimer()
            _isTimerEditing.value = true
            _timerEditField.value = TimerSetupField.MINUTES
        } else {
            cycleTimerEditField()
        }
    }

    private fun cycleTimerEditField() {
        when (_timerEditField.value) {
            TimerSetupField.MINUTES -> _timerEditField.value = TimerSetupField.SECONDS
            TimerSetupField.SECONDS -> confirmTimerEdit()
            TimerSetupField.NONE -> _timerEditField.value = TimerSetupField.MINUTES
        }
    }

    private fun confirmTimerEdit() {
        _isTimerEditing.value = false
        _timerEditField.value = TimerSetupField.NONE
        _timerRemainingMillis.value = _timerDurationMillis.value
    }

    fun adjustTimerDigits(delta: Int) {
        beepPlayer?.playClick()
        val currentMs = _timerDurationMillis.value
        val currentTotalSec = (currentMs / 1000).toInt()
        var minutes = currentTotalSec / 60
        var seconds = currentTotalSec % 60

        when (_timerEditField.value) {
            TimerSetupField.MINUTES -> minutes = (minutes + delta).coerceIn(0, 99)
            TimerSetupField.SECONDS -> seconds = (seconds + delta).coerceIn(0, 59)
            TimerSetupField.NONE -> return
        }

        val newTotalSec = minutes * 60 + seconds
        _timerDurationMillis.value = newTotalSec * 1000L
        _timerRemainingMillis.value = newTotalSec * 1000L
    }

    fun toggleAutoRepeat() {
        beepPlayer?.playClick()
        _timerAutoRepeat.value = !_timerAutoRepeat.value
    }

    // --- HOURLY CHIME (SIG) TICKER ---
    private fun startHourlyChimeObserver() {
        hourlyChimeCheckJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                if (_hourlyChimeEnabled.value) {
                    val cal = Calendar.getInstance()
                    val minute = cal.get(Calendar.MINUTE)
                    val second = cal.get(Calendar.SECOND)
                    val hour = cal.get(Calendar.HOUR_OF_DAY)

                    if (minute == 0 && second == 0 && hour != lastChimeHour) {
                        lastChimeHour = hour
                        beepPlayer?.playHourlyChime()
                    }
                }
            }
        }
    }

    // --- HARDWARE KEY HANDLING ---
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        return when (LightDeviceKeys.mapping[keyCode]) {
            LightDeviceKeys.RotaryButtonPress -> {
                if (_isTimerEditing.value) {
                    cycleTimerEditField()
                } else {
                    cycleMode()
                }
                true
            }
            LightDeviceKeys.ShutterPressed, LightDeviceKeys.VolumeUp -> {
                if (_isTimerEditing.value) {
                    adjustTimerDigits(1)
                } else {
                    when (_currentMode.value) {
                        WatchMode.STOPWATCH -> toggleStopwatch()
                        WatchMode.INTERVALS -> toggleIntervals()
                        WatchMode.TIMER -> toggleTimer()
                        WatchMode.LOG -> cycleMode()
                    }
                }
                true
            }
            LightDeviceKeys.VolumeDown, LightDeviceKeys.ShutterHalfPressed -> {
                if (_isTimerEditing.value) {
                    adjustTimerDigits(-1)
                } else {
                    when (_currentMode.value) {
                        WatchMode.STOPWATCH -> lapOrResetStopwatch()
                        WatchMode.INTERVALS -> resetIntervals()
                        WatchMode.TIMER -> resetTimer()
                        WatchMode.LOG -> _selectedLog.value?.let { selectLog(null) } ?: cycleMode()
                    }
                }
                true
            }
            LightDeviceKeys.RotaryTurnUp -> {
                if (_isTimerEditing.value) {
                    adjustTimerDigits(1)
                }
                true
            }
            LightDeviceKeys.RotaryTurnDown -> {
                if (_isTimerEditing.value) {
                    adjustTimerDigits(-1)
                }
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopwatchJob?.cancel()
        intervalJob?.cancel()
        timerJob?.cancel()
        hourlyChimeCheckJob?.cancel()
        beepPlayer?.release()
    }
}
