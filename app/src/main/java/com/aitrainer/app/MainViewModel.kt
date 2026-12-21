package com.aitrainer.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aitrainer.app.data.HttpCoachClient
import com.aitrainer.app.data.WorkoutHistoryStore
import com.aitrainer.app.domain.ChatMessage
import com.aitrainer.app.domain.LocalWorkoutCoach
import com.aitrainer.app.domain.WorkoutCoach
import com.aitrainer.app.domain.WorkoutSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val historyStore = WorkoutHistoryStore(application)
    private val coach: WorkoutCoach = if (BuildConfig.COACH_ENDPOINT.isBlank()) {
        LocalWorkoutCoach()
    } else {
        HttpCoachClient(BuildConfig.COACH_ENDPOINT)
    }

    private val _messages = MutableStateFlow(
        listOf(
            ChatMessage(
                role = "assistant",
                content = "Привет! Я коуч AI Trainer. Могу помочь с планом и техникой приседаний."
            )
        )
    )
    val messages = _messages.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending = _isSending.asStateFlow()

    private val _sessions = MutableStateFlow(historyStore.load())
    val sessions = _sessions.asStateFlow()

    fun sendMessage(text: String) {
        val content = text.trim()
        if (content.isEmpty() || _isSending.value) return
        _messages.value = _messages.value + ChatMessage(role = "user", content = content)
        _isSending.value = true
        viewModelScope.launch {
            try {
                val reply = coach.reply(_messages.value)
                _messages.value = _messages.value + ChatMessage(role = "assistant", content = reply)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _messages.value = _messages.value + ChatMessage(
                    role = "assistant",
                    content = "Не удалось получить ответ коуча. Проверь подключение и попробуй ещё раз."
                )
            } finally {
                _isSending.value = false
            }
        }
    }

    fun saveWorkout(reps: Int, durationSeconds: Long) {
        if (reps <= 0) return
        val now = System.currentTimeMillis()
        val session = WorkoutSession(
            id = now,
            exerciseName = "Приседания",
            reps = reps,
            durationSeconds = durationSeconds.coerceAtLeast(0),
            createdAt = now
        )
        historyStore.add(session)
        _sessions.value = historyStore.load()
    }
}
