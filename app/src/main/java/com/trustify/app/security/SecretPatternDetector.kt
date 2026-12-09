package com.trustify.app.security

enum class GestureStep(val label: String) {
    TAP("Tap"),
    HOLD("Hold");

    companion object {
        val DEFAULT_PATTERN = listOf(TAP, TAP, HOLD, TAP)

        fun serialize(steps: List<GestureStep>): String =
            steps.joinToString(",") { it.name }

        fun deserialize(raw: String?): List<GestureStep> {
            if (raw.isNullOrBlank()) return DEFAULT_PATTERN
            val parsed = raw.split(",").mapNotNull { token ->
                entries.firstOrNull { it.name == token.trim() }
            }
            return if (parsed.size >= 3) parsed else DEFAULT_PATTERN
        }

        fun formatReadable(steps: List<GestureStep>): String =
            steps.joinToString(" - ") { it.label }
    }
}

/**
 * Recognizes a secret sequence of short taps and long holds on the fake-dead black screen.
 * Uses rolling suffix matching so accidental taps before the real pattern don't block unlocking.
 */
class SecretPatternDetector(
    private var targetPattern: List<GestureStep> = GestureStep.DEFAULT_PATTERN,
    private val holdThresholdMs: Long = 380L,
    private val interStepTimeoutMs: Long = 2200L
) {
    private val history = ArrayDeque<GestureStep>()
    private var lastEventTimeMs: Long = 0L

    fun updatePattern(pattern: List<GestureStep>) {
        if (pattern.size >= 3) {
            targetPattern = pattern.toList()
        }
        reset()
    }

    fun classifyDuration(durationMs: Long): GestureStep {
        return if (durationMs >= holdThresholdMs) GestureStep.HOLD else GestureStep.TAP
    }

    /**
     * Records a completed touch gesture with its press duration and timestamp.
     * Returns true if the target secret pattern was just matched.
     */
    fun onTouchCompleted(pressDurationMs: Long, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (lastEventTimeMs != 0L && (nowMs - lastEventTimeMs) > interStepTimeoutMs) {
            history.clear()
        }
        lastEventTimeMs = nowMs

        val step = classifyDuration(pressDurationMs)
        history.addLast(step)
        while (history.size > targetPattern.size) {
            history.removeFirst()
        }

        if (history.size == targetPattern.size && history.toList() == targetPattern) {
            history.clear()
            lastEventTimeMs = 0L
            return true
        }
        return false
    }

    fun reset() {
        history.clear()
        lastEventTimeMs = 0L
    }

    fun currentTarget(): List<GestureStep> = targetPattern
}
