package io.github.mrrobashcroft.timekeeper.data.model

enum class WatchMode(val title: String) {
    STOPWATCH("STOPWATCH"),
    INTERVALS("INTERVALS"),
    TIMER("TIMER"),
    LOG("LOG");

    fun next(): WatchMode = when (this) {
        STOPWATCH -> INTERVALS
        INTERVALS -> TIMER
        TIMER -> LOG
        LOG -> STOPWATCH
    }
}
