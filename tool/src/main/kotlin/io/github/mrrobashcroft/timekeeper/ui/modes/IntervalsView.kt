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
import io.github.mrrobashcroft.timekeeper.data.model.IntervalPhase
import io.github.mrrobashcroft.timekeeper.data.model.IntervalPreset
import io.github.mrrobashcroft.timekeeper.ui.components.WatchDigitDisplay
import java.util.Locale

@Composable
fun IntervalsView(
    preset: IntervalPreset,
    activePhase: IntervalPhase,
    phaseRemainingSec: Int,
    currentRep: Int,
    currentSet: Int,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LightText(
            text = preset.name.uppercase(Locale.US),
            variant = LightTextVariant.Detail,
            lighten = true,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LightText(
            text = activePhase.label,
            variant = LightTextVariant.Heading,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        WatchDigitDisplay(
            millis = phaseRemainingSec * 1000L,
            showHundredths = false,
            label = if (isRunning) "COACHING ACTIVE" else "PAUSED",
            modifier = Modifier.padding(vertical = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LightText(
                    text = "REPETITION",
                    variant = LightTextVariant.Micro,
                    lighten = true
                )
                LightText(
                    text = "${currentRep.coerceAtMost(preset.reps)} / ${preset.reps}",
                    variant = LightTextVariant.Subtitle,
                    monospace = true
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LightText(
                    text = "SET",
                    variant = LightTextVariant.Micro,
                    lighten = true
                )
                LightText(
                    text = "${currentSet.coerceAtMost(preset.sets)} / ${preset.sets}",
                    variant = LightTextVariant.Subtitle,
                    monospace = true
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LightText(
                text = "WARM ${preset.warmupSec}s  •  RUN ${preset.runSec}s  •  REST ${preset.restSec}s",
                variant = LightTextVariant.Superfine,
                lighten = true
            )
            LightText(
                text = "COOL ${preset.cooldownSec}s  •  TOTAL ${preset.totalDurationSec / 60} MIN",
                variant = LightTextVariant.Superfine,
                lighten = true,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
