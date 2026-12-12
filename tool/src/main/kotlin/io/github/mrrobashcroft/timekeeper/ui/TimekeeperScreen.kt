package io.github.mrrobashcroft.timekeeper.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.thelightphone.sdk.InitialScreen
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.audio.DefaultLightAudio
import io.github.mrrobashcroft.timekeeper.data.model.WatchMode
import io.github.mrrobashcroft.timekeeper.data.repository.TimekeeperRepository
import io.github.mrrobashcroft.timekeeper.ui.components.HardwareBarLabels
import io.github.mrrobashcroft.timekeeper.ui.components.ModeHeader
import io.github.mrrobashcroft.timekeeper.ui.modes.IntervalsView
import io.github.mrrobashcroft.timekeeper.ui.modes.LogView
import io.github.mrrobashcroft.timekeeper.ui.modes.StopwatchView
import io.github.mrrobashcroft.timekeeper.ui.modes.TimerView

@InitialScreen
class TimekeeperScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, TimekeeperViewModel>(sealedActivity) {

    private val activeSealedActivity = sealedActivity

    override val viewModelClass: Class<TimekeeperViewModel>
        get() = TimekeeperViewModel::class.java

    override fun createViewModel(): TimekeeperViewModel {
        val repository = TimekeeperRepository(lightContext.dataStore)
        return TimekeeperViewModel(repository)
    }

    @Composable
    override fun Content() {
        viewModel.setAudioAndVibrator(activeSealedActivity.vibrator, DefaultLightAudio(activeSealedActivity))

        val themeColors by LightThemeController.colors.collectAsState()
        val currentMode by viewModel.currentMode.collectAsState()
        val hourlyChimeEnabled by viewModel.hourlyChimeEnabled.collectAsState()

        // Stopwatch state
        val stopwatchElapsed by viewModel.stopwatchElapsedMillis.collectAsState()
        val stopwatchLaps by viewModel.stopwatchLaps.collectAsState()
        val isStopwatchRunning by viewModel.isStopwatchRunning.collectAsState()

        // Intervals state
        val intervalPreset by viewModel.activeIntervalPreset.collectAsState()
        val intervalPhase by viewModel.intervalPhase.collectAsState()
        val intervalRemainingSec by viewModel.intervalPhaseRemainingSec.collectAsState()
        val intervalRep by viewModel.intervalCurrentRep.collectAsState()
        val intervalSet by viewModel.intervalCurrentSet.collectAsState()
        val isIntervalRunning by viewModel.isIntervalRunning.collectAsState()

        // Timer state
        val timerRemainingMillis by viewModel.timerRemainingMillis.collectAsState()
        val isTimerRunning by viewModel.isTimerRunning.collectAsState()
        val isTimerEditing by viewModel.isTimerEditing.collectAsState()
        val timerEditField by viewModel.timerEditField.collectAsState()
        val autoRepeatEnabled by viewModel.timerAutoRepeat.collectAsState()

        // Workout Log state
        val workoutLogs by viewModel.workoutLogs.collectAsState()
        val selectedLog by viewModel.selectedLog.collectAsState()

        // Keep Screen Awake while active timer/chrono is running
        val isAnyTimerActive = isStopwatchRunning || isIntervalRunning || isTimerRunning
        DisposableEffect(isAnyTimerActive) {
            onDispose { }
        }

        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background)
            ) {
                // Top Action & Title Bar
                LightTopBar(
                    leftButton = LightBarButton.Text(
                        text = "TIMEKEEPER",
                        onClick = { viewModel.cycleMode() }
                    ),
                    center = LightTopBarCenter.Text(currentMode.title),
                    rightButton = when (currentMode) {
                        WatchMode.TIMER -> LightBarButton.Text(
                            text = if (isTimerEditing) "DONE" else "EDIT",
                            onClick = { viewModel.toggleTimerEdit() }
                        )
                        else -> LightBarButton.LightIcon(
                            icon = LightIcons.SETTINGS,
                            onClick = { viewModel.toggleHourlyChime() }
                        )
                    }
                )

                // Casio/Decathlon Style Mode Header & Status Indicators
                ModeHeader(
                    mode = currentMode,
                    hourlyChimeEnabled = hourlyChimeEnabled,
                    subStatus = when (currentMode) {
                        WatchMode.STOPWATCH -> if (isStopwatchRunning) "RUN" else if (stopwatchElapsed > 0) "PAUSE" else null
                        WatchMode.INTERVALS -> if (isIntervalRunning) "COACHING" else "PAUSE"
                        WatchMode.TIMER -> if (isTimerEditing) "SETUP" else if (isTimerRunning) "RUN" else null
                        WatchMode.LOG -> if (selectedLog != null) "DETAILS" else null
                    }
                )

                // Main Mode Content Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (currentMode) {
                        WatchMode.STOPWATCH -> StopwatchView(
                            elapsedMillis = stopwatchElapsed,
                            laps = stopwatchLaps,
                            isRunning = isStopwatchRunning
                        )
                        WatchMode.INTERVALS -> IntervalsView(
                            preset = intervalPreset,
                            activePhase = intervalPhase,
                            phaseRemainingSec = intervalRemainingSec,
                            currentRep = intervalRep,
                            currentSet = intervalSet,
                            isRunning = isIntervalRunning
                        )
                        WatchMode.TIMER -> TimerView(
                            timerRemainingMillis = timerRemainingMillis,
                            isRunning = isTimerRunning,
                            isEditing = isTimerEditing,
                            activeEditField = timerEditField,
                            autoRepeatEnabled = autoRepeatEnabled,
                            hourlyChimeEnabled = hourlyChimeEnabled
                        )
                        WatchMode.LOG -> LogView(
                            workoutLogs = workoutLogs,
                            selectedLog = selectedLog,
                            onSelectLog = { viewModel.selectLog(it) }
                        )
                    }
                }

                // On-Screen Bottom Action Bar (Aligns 1:1 with Hardware Buttons)
                HardwareBarLabels(
                    leftLabel = "MODE",
                    onLeftClick = { viewModel.cycleMode() },
                    centerLabel = when (currentMode) {
                        WatchMode.STOPWATCH -> if (isStopwatchRunning) "STOP" else "START"
                        WatchMode.INTERVALS -> if (isIntervalRunning) "PAUSE" else "START"
                        WatchMode.TIMER -> if (isTimerEditing) "CONFIRM" else if (isTimerRunning) "PAUSE" else "START"
                        WatchMode.LOG -> "NEXT"
                    },
                    onCenterClick = {
                        when (currentMode) {
                            WatchMode.STOPWATCH -> viewModel.toggleStopwatch()
                            WatchMode.INTERVALS -> viewModel.toggleIntervals()
                            WatchMode.TIMER -> viewModel.toggleTimer()
                            WatchMode.LOG -> viewModel.cycleMode()
                        }
                    },
                    rightLabel = when (currentMode) {
                        WatchMode.STOPWATCH -> if (isStopwatchRunning) "LAP" else if (stopwatchElapsed > 0) "RESET" else "LAP"
                        WatchMode.INTERVALS -> "RESET"
                        WatchMode.TIMER -> "RESET"
                        WatchMode.LOG -> if (selectedLog != null) "BACK" else "MODE"
                    },
                    onRightClick = {
                        when (currentMode) {
                            WatchMode.STOPWATCH -> viewModel.lapOrResetStopwatch()
                            WatchMode.INTERVALS -> viewModel.resetIntervals()
                            WatchMode.TIMER -> viewModel.resetTimer()
                            WatchMode.LOG -> selectedLog?.let { viewModel.selectLog(null) } ?: viewModel.cycleMode()
                        }
                    }
                )
            }
        }
    }
}
