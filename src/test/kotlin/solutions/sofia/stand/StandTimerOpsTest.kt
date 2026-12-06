package solutions.sofia.stand

import org.junit.Assert.*
import org.junit.Test

class StandTimerOpsTest {
    @Test fun defaultFocusIsTwentyFiveMinutes() {
        val initial = StandTimerData()
        assertEquals(TimerMode.FOCUS, initial.mode)
        assertEquals(1_500_000L, StandTimerOps.remaining(initial, 0L))
        assertEquals("25:00", StandTimerOps.clock(initial.remainingMs))
    }

    @Test fun runningUsesElapsedWallClockAndSurvivesUiRecreation() {
        val started = StandTimerOps.toggle(StandTimerData(), 1_000_000L)
        assertTrue(StandTimerOps.running(started, 1_020_000L))
        assertEquals(1_440_000L, StandTimerOps.remaining(started, 1_060_000L))
        assertEquals(1_440_000L, StandTimerOps.remaining(started.copy(), 1_060_000L))
    }

    @Test fun pausingPreservesRemainingTime() {
        val started = StandTimerOps.toggle(StandTimerData(), 1_000_000L)
        val paused = StandTimerOps.toggle(started, 1_123_000L)
        assertFalse(StandTimerOps.running(paused, 1_123_000L))
        assertEquals(1_377_000L, paused.remainingMs)
        assertEquals(1_377_000L, StandTimerOps.remaining(paused, 1_500_000L))
    }

    @Test fun resumeStartsAtSavedRemainingTime() {
        val started = StandTimerOps.toggle(StandTimerData(), 1_000_000L)
        val paused = StandTimerOps.toggle(started, 1_123_000L)
        val resumed = StandTimerOps.toggle(paused, 2_000_000L)
        assertEquals(1_377_000L, StandTimerOps.remaining(resumed, 2_000_000L))
        assertTrue(StandTimerOps.running(resumed, 2_000_001L))
    }

    @Test fun expiredTimerCanStartANewCycle() {
        val started = StandTimerOps.toggle(StandTimerData(), 1000L)
        assertEquals(0L, StandTimerOps.remaining(started, 1_502_000L))
        assertFalse(StandTimerOps.running(started, 1_502_000L))
        val again = StandTimerOps.toggle(started, 1_502_000L)
        assertEquals(1_500_000L, StandTimerOps.remaining(again, 1_502_000L))
    }

    @Test fun breakResetAndClockAreBounded() {
        val short = StandTimerOps.setMode(TimerMode.BREAK)
        assertEquals(300_000L, short.remainingMs)
        assertEquals(short, StandTimerOps.reset(short))
        assertEquals(300_000L, StandTimerOps.remaining(
            short.copy(remainingMs = Long.MAX_VALUE), 1000L))
        assertEquals("01:01", StandTimerOps.clock(60_001L))
        assertEquals("00:00", StandTimerOps.clock(-5L))
    }
}
