package solutions.sofia.stand

import kotlin.math.ceil

enum class TimerMode(val label: String, val durationMs: Long) {
    FOCUS("Concentración", 25 * 60_000L),
    BREAK("Descanso", 5 * 60_000L)
}

data class StandTimerData(
    val mode: TimerMode = TimerMode.FOCUS,
    val remainingMs: Long = mode.durationMs,
    val deadlineMs: Long = 0L
)

/** No background service: wall-clock deadline survives activity recreation and restarts. */
object StandTimerOps {
    fun remaining(data: StandTimerData, nowMs: Long): Long =
        if (data.deadlineMs > 0L)
            (data.deadlineMs - nowMs).coerceIn(0L, data.mode.durationMs)
        else data.remainingMs.coerceIn(0L, data.mode.durationMs)

    fun running(data: StandTimerData, nowMs: Long): Boolean =
        data.deadlineMs > nowMs && remaining(data, nowMs) > 0L

    fun toggle(data: StandTimerData, nowMs: Long): StandTimerData {
        val remainder = remaining(data, nowMs)
        if (running(data, nowMs)) {
            return data.copy(remainingMs = remainder, deadlineMs = 0L)
        }
        val duration = if (remainder == 0L) data.mode.durationMs else remainder
        return data.copy(remainingMs = duration, deadlineMs = nowMs + duration)
    }

    fun reset(data: StandTimerData): StandTimerData =
        data.copy(remainingMs = data.mode.durationMs, deadlineMs = 0L)

    fun setMode(mode: TimerMode): StandTimerData = StandTimerData(mode)

    fun clock(remainingMs: Long): String {
        val seconds = ceil(remainingMs.coerceAtLeast(0L) / 1000.0).toInt()
        return "%02d:%02d".format(seconds / 60, seconds % 60)
    }
}
