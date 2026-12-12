package io.github.mrrobashcroft.timekeeper.ui.modes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import io.github.mrrobashcroft.timekeeper.ui.components.WatchDigitDisplay

enum class TimerSetupField { NONE, MINUTES, SECONDS }

@Composable
fun TimerView(
    timerRemainingMillis: Long,
    isRunning: Boolean,
    isEditing: Boolean,
    activeEditField: TimerSetupField,
    autoRepeatEnabled: Boolean,
    hourlyChimeEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LightText(
            text = when {
                isEditing -> "SET COUNTDOWN (DIAL/KEYS)"
                isRunning -> "COUNTDOWN RUNNING"
                timerRemainingMillis > 0 -> "PAUSED"
                else -> "TIMER READY"
            },
            variant = LightTextVariant.Detail,
            lighten = true,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        WatchDigitDisplay(
            millis = timerRemainingMillis,
            showHundredths = false,
            label = if (isEditing) "Editing Field: ${activeEditField.name}" else null,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LightText(
                    text = "AUTO-REPEAT",
                    variant = LightTextVariant.Micro,
                    lighten = true
                )
                LightText(
                    text = if (autoRepeatEnabled) "ON" else "OFF",
                    variant = LightTextVariant.Paragraph,
                    monospace = true
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LightText(
                    text = "HOURLY CHIME (SIG)",
                    variant = LightTextVariant.Micro,
                    lighten = true
                )
                LightText(
                    text = if (hourlyChimeEnabled) "ON" else "OFF",
                    variant = LightTextVariant.Paragraph,
                    monospace = true
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LightText(
                text = "Turn Rotary Wheel to adjust digits.",
                variant = LightTextVariant.Detail,
                lighten = true
            )
            LightText(
                text = "Press Wheel Button to switch Min / Sec.",
                variant = LightTextVariant.Superfine,
                lighten = true,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
