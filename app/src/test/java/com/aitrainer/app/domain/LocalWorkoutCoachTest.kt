package com.aitrainer.app.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalWorkoutCoachTest {
    @Test
    fun givesSquatTechniqueAdvice() = runBlocking {
        val reply = LocalWorkoutCoach().reply(
            listOf(ChatMessage(role = "user", content = "Как правильно приседать?"))
        )
        assertTrue(reply.contains("колени"))
    }

    @Test
    fun givesStarterPlan() = runBlocking {
        val reply = LocalWorkoutCoach().reply(
            listOf(ChatMessage(role = "user", content = "Составь план"))
        )
        assertTrue(reply.contains("3 подхода"))
    }
}
