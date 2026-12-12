package io.github.mrrobashcroft.timekeeper.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.mrrobashcroft.timekeeper.data.model.IntervalPreset
import io.github.mrrobashcroft.timekeeper.data.model.WorkoutLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class TimekeeperRepository(private val dataStore: DataStore<Preferences>) {

    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        private val KEY_WORKOUT_LOGS = stringPreferencesKey("workout_logs")
        private val KEY_INTERVAL_PRESETS = stringPreferencesKey("interval_presets")
        private val KEY_HOURLY_CHIME = booleanPreferencesKey("hourly_chime_enabled")
        const val MAX_LOG_ENTRIES = 5
    }

    val workoutLogs: Flow<List<WorkoutLog>> = dataStore.data.map { prefs ->
        val raw = prefs[KEY_WORKOUT_LOGS] ?: ""
        if (raw.isBlank()) emptyList()
        else runCatching { json.decodeFromString<List<WorkoutLog>>(raw) }.getOrDefault(emptyList())
    }

    val intervalPresets: Flow<List<IntervalPreset>> = dataStore.data.map { prefs ->
        val raw = prefs[KEY_INTERVAL_PRESETS] ?: ""
        if (raw.isBlank()) defaultPresets()
        else runCatching { json.decodeFromString<List<IntervalPreset>>(raw) }.getOrDefault(defaultPresets())
    }

    val hourlyChimeEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_HOURLY_CHIME] ?: false
    }

    suspend fun saveWorkoutLog(log: WorkoutLog) {
        dataStore.edit { prefs ->
            val currentRaw = prefs[KEY_WORKOUT_LOGS] ?: ""
            val currentList = if (currentRaw.isBlank()) emptyList()
            else runCatching { json.decodeFromString<List<WorkoutLog>>(currentRaw) }.getOrDefault(emptyList())

            // Prepend new log and keep only the latest 5 (rolling history)
            val updatedList = (listOf(log) + currentList).take(MAX_LOG_ENTRIES)
            prefs[KEY_WORKOUT_LOGS] = json.encodeToString(updatedList)
        }
    }

    suspend fun clearWorkoutLogs() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_WORKOUT_LOGS)
        }
    }

    suspend fun setHourlyChimeEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_HOURLY_CHIME] = enabled
        }
    }

    suspend fun saveIntervalPreset(preset: IntervalPreset) {
        dataStore.edit { prefs ->
            val currentRaw = prefs[KEY_INTERVAL_PRESETS] ?: ""
            val currentList = if (currentRaw.isBlank()) defaultPresets()
            else runCatching { json.decodeFromString<List<IntervalPreset>>(currentRaw) }.getOrDefault(defaultPresets())

            val index = currentList.indexOfFirst { it.id == preset.id }
            val updatedList = if (index >= 0) {
                currentList.toMutableList().apply { set(index, preset) }
            } else {
                currentList + preset
            }
            prefs[KEY_INTERVAL_PRESETS] = json.encodeToString(updatedList)
        }
    }

    private fun defaultPresets(): List<IntervalPreset> = listOf(
        IntervalPreset(id = "preset_1", name = "Decathlon W500 Coaching", warmupSec = 180, runSec = 30, restSec = 30, reps = 8, sets = 1, interSetRestSec = 60, cooldownSec = 180),
        IntervalPreset(id = "preset_2", name = "Tabata Sprint", warmupSec = 120, runSec = 20, restSec = 10, reps = 8, sets = 1, interSetRestSec = 0, cooldownSec = 120),
        IntervalPreset(id = "preset_3", name = "HIIT 1:1", warmupSec = 180, runSec = 60, restSec = 60, reps = 5, sets = 2, interSetRestSec = 120, cooldownSec = 180)
    )
}
