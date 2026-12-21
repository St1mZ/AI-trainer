package com.aitrainer.app.data

import com.aitrainer.app.domain.ChatMessage
import com.aitrainer.app.domain.WorkoutCoach
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class HttpCoachClient(
    private val endpoint: String
) : WorkoutCoach {
    private val client = OkHttpClient()

    override suspend fun reply(messages: List<ChatMessage>): String = withContext(Dispatchers.IO) {
        val payload = JSONObject().apply {
            put(
                "messages",
                JSONArray(
                    messages.map { message ->
                        JSONObject().apply {
                            put("role", message.role)
                            put("content", message.content)
                        }
                    }
                )
            )
        }
        val request = Request.Builder()
            .url(endpoint)
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Coach server returned ${response.code}")
            }
            val responseBody = response.body?.string().orEmpty()
            JSONObject(responseBody).optString("reply").ifBlank {
                throw IllegalStateException("Coach response does not contain reply")
            }
        }
    }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
