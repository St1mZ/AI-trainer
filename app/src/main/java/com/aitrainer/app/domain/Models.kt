package com.aitrainer.app.domain

data class ChatMessage(
    val role: String,
    val content: String
)

data class WorkoutSession(
    val id: Long,
    val exerciseName: String,
    val reps: Int,
    val durationSeconds: Long,
    val createdAt: Long
)
