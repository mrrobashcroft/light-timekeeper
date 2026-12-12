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
import com.thelightphone.sdk.ui.lightClickable
import io.github.mrrobashcroft.timekeeper.data.model.WorkoutLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogView(
    workoutLogs: List<WorkoutLog>,
    selectedLog: WorkoutLog?,
    onSelectLog: (WorkoutLog?) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.US)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (selectedLog != null) {
            // Detailed View of Selected Workout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LightText(
                    text = "< BACK TO LOGS",
                    variant = LightTextVariant.Detail,
                    modifier = Modifier
                        .lightClickable { onSelectLog(null) }
                        .padding(end = 16.dp)
                )
            }

            LightText(
                text = "${selectedLog.type} SESSION",
                variant = LightTextVariant.Heading,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            LightText(
                text = dateFormat.format(Date(selectedLog.dateEpochMillis)),
                variant = LightTextVariant.Detail,
                lighten = true,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            val totalSec = selectedLog.totalDurationMillis / 1000
            val min = totalSec / 60
            val sec = totalSec % 60
            val cc = (selectedLog.totalDurationMillis % 1000) / 10

            LightText(
                text = "TOTAL TIME: ${String.format(Locale.US, "%02d:%02d.%02d", min, sec, cc)}",
                variant = LightTextVariant.Subtitle,
                monospace = true,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (selectedLog.laps.isNotEmpty()) {
                LightText(
                    text = "LAPS & SPLITS",
                    variant = LightTextVariant.Detail,
                    lighten = true,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LightLazyScrollView(
                    modifier = Modifier.weight(1f),
                    uniformItemHeightGridUnits = 3f
                ) {
                    items(selectedLog.laps.size) { index ->
                        val lap = selectedLog.laps[index]
                        val lapSec = lap.lapDurationMillis / 1000
                        val lapMin = lapSec / 60
                        val lapS = lapSec % 60
                        val lapCc = (lap.lapDurationMillis % 1000) / 10

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            LightText(
                                text = "LAP ${lap.lapNumber}",
                                variant = LightTextVariant.Paragraph,
                                modifier = Modifier.weight(1f)
                            )
                            LightText(
                                text = String.format(Locale.US, "%02d:%02d.%02d", lapMin, lapS, lapCc),
                                variant = LightTextVariant.Paragraph,
                                monospace = true
                            )
                        }
                    }
                }
            }
        } else {
            // Main 5-Session Workout History List
            LightText(
                text = "SAVED WORKOUTS (${workoutLogs.size} / 5)",
                variant = LightTextVariant.Detail,
                lighten = true,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (workoutLogs.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LightText(
                        text = "No saved workout logs yet.",
                        variant = LightTextVariant.Copy,
                        lighten = true,
                        modifier = Modifier.padding(top = 32.dp)
                    )
                    LightText(
                        text = "Stopwatch and Interval workouts save here automatically (max 5).",
                        variant = LightTextVariant.Detail,
                        lighten = true,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            } else {
                LightLazyScrollView(
                    modifier = Modifier.weight(1f),
                    uniformItemHeightGridUnits = 4f
                ) {
                    items(workoutLogs.size) { index ->
                        val log = workoutLogs[index]
                        val totalSec = log.totalDurationMillis / 1000
                        val min = totalSec / 60
                        val sec = totalSec % 60

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .lightClickable { onSelectLog(log) }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                LightText(
                                    text = "${log.type} WORKOUT",
                                    variant = LightTextVariant.Paragraph
                                )
                                LightText(
                                    text = dateFormat.format(Date(log.dateEpochMillis)),
                                    variant = LightTextVariant.Detail,
                                    lighten = true
                                )
                            }

                            LightText(
                                text = String.format(Locale.US, "%02d:%02d", min, sec),
                                variant = LightTextVariant.Subtitle,
                                monospace = true
                            )
                        }
                    }
                }
            }
        }
    }
}
