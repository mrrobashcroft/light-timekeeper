package io.github.mrrobashcroft.timekeeper.data.model

import kotlinx.serialization.Serializable

@Serializable
data class WorkoutLog(
    val id: String,
    val dateEpochMillis: Long,
    val type: String, // "STOPWATCH" or "INTERVAL"
    val totalDurationMillis: Long,
    val laps: List<LapSplit> = emptyList(),
    val notes: String = ""
)
