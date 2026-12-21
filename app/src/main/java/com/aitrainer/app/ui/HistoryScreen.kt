package com.aitrainer.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aitrainer.app.domain.WorkoutSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    sessions: List<WorkoutSession>,
    onBack: () -> Unit
) {
    val orderedSessions = sessions.sortedByDescending { it.createdAt }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "История",
            style = MaterialTheme.typography.headlineSmall
        )
        TextButton(onClick = onBack) {
            Text(text = "Назад")
        }
        if (orderedSessions.isEmpty()) {
            Text(text = "Пока нет сохранённых тренировок.")
        } else {
            Text(
                text = "Тренировок: ${orderedSessions.size} · повторений: ${orderedSessions.sumOf { it.reps }}"
            )
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(orderedSessions, key = { it.id }) { session ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = session.exerciseName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(text = "${session.reps} повторений · ${session.durationSeconds} с")
                            Text(
                                text = formatDate(session.createdAt),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return formatter.format(Date(timestamp))
}
