package com.trustify.app

import com.trustify.app.security.GestureStep
import com.trustify.app.security.SecretPatternDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecretPatternDetectorTest {

    @Test
    fun defaultPatternTapTapHoldTapMatches() {
        val detector = SecretPatternDetector(GestureStep.DEFAULT_PATTERN)
        var t = 1000L

        assertFalse(detector.onTouchCompleted(120L, t)) // TAP
        t += 300L
        assertFalse(detector.onTouchCompleted(150L, t)) // TAP
        t += 400L
        assertFalse(detector.onTouchCompleted(520L, t)) // HOLD
        t += 350L
        assertTrue(detector.onTouchCompleted(110L, t))  // TAP -> MATCH!
    }

    @Test
    fun strayTapsBeforePatternStillMatch() {
        val detector = SecretPatternDetector(GestureStep.DEFAULT_PATTERN)
        var t = 1000L

        // Friend randomly taps the black screen
        assertFalse(detector.onTouchCompleted(100L, t))
        t += 200L
        assertFalse(detector.onTouchCompleted(600L, t))
        t += 200L

        // Owner performs Tap-Tap-Hold-Tap
        assertFalse(detector.onTouchCompleted(100L, t))
        t += 200L
        assertFalse(detector.onTouchCompleted(110L, t))
        t += 200L
        assertFalse(detector.onTouchCompleted(500L, t))
        t += 200L
        assertTrue(detector.onTouchCompleted(90L, t))
    }

    @Test
    fun timeoutResetsPartialSequence() {
        val detector = SecretPatternDetector(
            targetPattern = GestureStep.DEFAULT_PATTERN,
            interStepTimeoutMs = 1500L
        )
        assertFalse(detector.onTouchCompleted(100L, 1000L)) // TAP
        assertFalse(detector.onTouchCompleted(100L, 1300L)) // TAP
        assertFalse(detector.onTouchCompleted(500L, 1600L)) // HOLD
        // Long pause exceeds timeout -> sequence resets
        assertFalse(detector.onTouchCompleted(100L, 5000L)) // TAP alone does not match
    }

    @Test
    fun serializationRoundTrip() {
        val custom = listOf(GestureStep.HOLD, GestureStep.TAP, GestureStep.HOLD)
        val raw = GestureStep.serialize(custom)
        assertEquals(custom, GestureStep.deserialize(raw))
    }
}
