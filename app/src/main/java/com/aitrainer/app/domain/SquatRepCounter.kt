package com.aitrainer.app.domain

class SquatRepCounter {
    private enum class Phase {
        UP,
        DOWN
    }

    private var phase = Phase.UP

    var reps: Int = 0
        private set

    var currentAngle: Float? = null
        private set

    fun onSample(angle: Float?) {
        if (angle == null) return
        currentAngle = angle
        when (phase) {
            Phase.UP -> if (angle <= DOWN_ANGLE) {
                phase = Phase.DOWN
            }
            Phase.DOWN -> if (angle >= UP_ANGLE) {
                reps += 1
                phase = Phase.UP
            }
        }
    }

    fun reset() {
        phase = Phase.UP
        reps = 0
        currentAngle = null
    }

    private companion object {
        const val DOWN_ANGLE = 100f
        const val UP_ANGLE = 155f
    }
}
