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
import com.thelightphone.sdk.ui.LightLazyScrollView
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import io.github.mrrobashcroft.timekeeper.data.model.LapSplit
import io.github.mrrobashcroft.timekeeper.ui.components.WatchDigitDisplay
import java.util.Locale

@Composable
fun StopwatchView(
    elapsedMillis: Long,
    laps: List<LapSplit>,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val fastestLapMillis = laps.minOfOrNull { it.lapDurationMillis }
    val slowestLapMillis = if (laps.size > 1) laps.maxOfOrNull { it.lapDurationMillis } else null

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        WatchDigitDisplay(
            millis = elapsedMillis,
            showHundredths = true,
            label = if (isRunning) "CHRONO RUNNING" else if (elapsedMillis > 0) "PAUSED" else "READY",
            modifier = Modifier.padding(vertical = 16.dp)
        )

        if (laps.isNotEmpty()) {
            LightText(
                text = "SPLITS (${laps.size})",
                variant = LightTextVariant.Detail,
                lighten = true,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LightLazyScrollView(
                modifier = Modifier.weight(1f),
                uniformItemHeightGridUnits = 3f
            ) {
                items(laps.size) { index ->
                    val lap = laps[laps.size - 1 - index] // Most recent lap first
                    val isFastest = laps.size > 1 && lap.lapDurationMillis == fastestLapMillis
                    val isSlowest = laps.size > 1 && lap.lapDurationMillis == slowestLapMillis

                    val badge = when {
                        isFastest -> " [FAST]"
                        isSlowest -> " [SLOW]"
                        else -> ""
                    }

                    val lapSec = lap.lapDurationMillis / 1000
                    val lapMin = lapSec / 60
                    val lapS = lapSec % 60
                    val lapCc = (lap.lapDurationMillis % 1000) / 10

                    val splitSec = lap.splitTimeMillis / 1000
                    val splitMin = splitSec / 60
                    val splitS = splitSec % 60
                    val splitCc = (lap.splitTimeMillis % 1000) / 10

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LightText(
                            text = String.format(Locale.US, "LAP %02d%s", lap.lapNumber, badge),
                            variant = LightTextVariant.Paragraph,
                            modifier = Modifier.weight(1f)
                        )

                        LightText(
                            text = String.format(Locale.US, "%02d:%02d.%02d", lapMin, lapS, lapCc),
                            variant = LightTextVariant.Paragraph,
                            monospace = true,
                            modifier = Modifier.padding(end = 12.dp)
                        )

                        LightText(
                            text = String.format(Locale.US, "(%02d:%02d.%02d)", splitMin, splitS, splitCc),
                            variant = LightTextVariant.Detail,
                            monospace = true,
                            lighten = true
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LightText(
                    text = "Press START to begin.",
                    variant = LightTextVariant.Copy,
                    lighten = true,
                    modifier = Modifier.padding(top = 32.dp)
                )
                LightText(
                    text = "Press LAP while running to capture splits.",
                    variant = LightTextVariant.Detail,
                    lighten = true,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
