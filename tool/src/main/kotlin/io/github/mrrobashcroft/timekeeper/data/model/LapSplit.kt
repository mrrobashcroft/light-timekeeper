package io.github.mrrobashcroft.timekeeper.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LapSplit(
    val lapNumber: Int,
    val lapDurationMillis: Long,
    val splitTimeMillis: Long
)
