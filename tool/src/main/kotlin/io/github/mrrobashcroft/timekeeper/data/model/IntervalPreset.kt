package io.github.mrrobashcroft.timekeeper.data.model

import kotlinx.serialization.Serializable

@Serializable
data class IntervalPreset(
    val id: String,
    val name: String,
    val warmupSec: Int = 180,       // 3 min
    val runSec: Int = 30,           // 30 sec work
    val restSec: Int = 30,          // 30 sec rest
    val reps: Int = 8,              // 8 reps per set
    val sets: Int = 1,              // 1 set
    val interSetRestSec: Int = 60,  // 60 sec rest between sets
    val cooldownSec: Int = 180      // 3 min cool down
) {
    val totalDurationSec: Int
        get() {
            val singleSetSec = reps * (runSec + restSec)
            val allSetsSec = sets * singleSetSec + ((sets - 1).coerceAtLeast(0) * interSetRestSec)
            return warmupSec + allSetsSec + cooldownSec
        }
}

enum class IntervalPhase(val label: String) {
    WARM("WARM"),
    RUN("RUN"),
    REST("REST"),
    SET_REST("SET REST"),
    COOL("COOL"),
    FINISHED("COMPLETE")
}
