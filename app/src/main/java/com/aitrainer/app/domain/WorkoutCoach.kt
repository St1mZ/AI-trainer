package com.aitrainer.app.domain

interface WorkoutCoach {
    suspend fun reply(messages: List<ChatMessage>): String
}
