package com.aitrainer.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aitrainer.app.domain.WorkoutSession

@Composable
fun HomeScreen(
    sessions: List<WorkoutSession>,
    onStartWorkout: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val totalReps = sessions.sumOf { it.reps }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "AI Trainer",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "MVP: приседания с анализом техники на устройстве",
            style = MaterialTheme.typography.bodyLarge
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Стартовая тренировка",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(text = "3 подхода × 12 повторений")
                Text(text = "Отдых: 60–90 секунд")
                Text(text = "Камера считает повторения по углу колена")
            }
        }
        Button(
            onClick = onStartWorkout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Начать тренировку")
        }
        Button(
            onClick = onOpenChat,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Спроосить коуча")
        }
        TextButton(
            onClick = onOpenHistory,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "История: ${sessions.size} тренировок · $totalReps повторений")
        }
    }
}
