package com.aitrainer.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aitrainer.app.ui.ChatScreen
import com.aitrainer.app.ui.CameraWorkoutScreen
import com.aitrainer.app.ui.HistoryScreen
import com.aitrainer.app.ui.HomeScreen

@Composable
fun AiTrainerApp(viewModel: MainViewModel = viewModel()) {
    val navController = rememberNavController()
    val messages by viewModel.messages.collectAsState()
    val isSending by viewModel.isSending.collectAsState()
    val sessions by viewModel.sessions.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                sessions = sessions,
                onStartWorkout = { navController.navigate("camera") },
                onOpenChat = { navController.navigate("chat") },
                onOpenHistory = { navController.navigate("history") }
            )
        }
        composable("chat") {
            ChatScreen(
                messages = messages,
                isSending = isSending,
                onSend = viewModel::sendMessage,
                onBack = { navController.popBackStack() }
            )
        }
        composable("camera") {
            CameraWorkoutScreen(
                onSave = { reps, durationSeconds ->
                    viewModel.saveWorkout(reps, durationSeconds)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable("history") {
            HistoryScreen(
                sessions = sessions,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
