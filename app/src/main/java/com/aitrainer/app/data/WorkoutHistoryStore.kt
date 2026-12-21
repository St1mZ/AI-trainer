package com.aitrainer.app.data

import android.content.Context
import com.aitrainer.app.domain.WorkoutSession
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class WorkoutHistoryStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun load(): List<WorkoutSession> {
        val raw = preferences.getString(KEY_SESSIONS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        WorkoutSession(
                            id = item.optLong("id"),
                            exerciseName = item.optString("exerciseName"),
                            reps = item.optInt("reps"),
                            durationSeconds = item.optLong("durationSeconds"),
                            createdAt = item.optLong("createdAt")
                        )
                    )
                }
            }
        } catch (_: JSONException) {
            emptyList()
        }
    }

    fun add(session: WorkoutSession) {
        val sessions = load().toMutableList()
        sessions += session
        val array = JSONArray()
        sessions.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("exerciseName", item.exerciseName)
                    put("reps", item.reps)
                    put("durationSeconds", item.durationSeconds)
                    put("createdAt", item.createdAt)
                }
            )
        }
        preferences.edit().putString(KEY_SESSIONS, array.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "workout_history"
        const val KEY_SESSIONS = "sessions"
    }
}
