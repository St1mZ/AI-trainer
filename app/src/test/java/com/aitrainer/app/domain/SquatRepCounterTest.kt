package com.aitrainer.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SquatRepCounterTest {
    @Test
    fun countsCompleteRepetition() {
        val counter = SquatRepCounter()
        counter.onSample(170f)
        counter.onSample(90f)
        assertEquals(0, counter.reps)
        counter.onSample(160f)
        assertEquals(1, counter.reps)
    }

    @Test
    fun doesNotCountPartialRepetition() {
        val counter = SquatRepCounter()
        counter.onSample(170f)
        counter.onSample(90f)
        counter.onSample(140f)
        assertEquals(0, counter.reps)
    }

    @Test
    fun ignoresMissingAngle() {
        val counter = SquatRepCounter()
        counter.onSample(null)
        assertEquals(0, counter.reps)
        assertEquals(null, counter.currentAngle)
    }

    @Test
    fun resetsState() {
        val counter = SquatRepCounter()
        counter.onSample(90f)
        counter.onSample(160f)
        counter.reset()
        assertEquals(0, counter.reps)
        assertEquals(null, counter.currentAngle)
    }
}
