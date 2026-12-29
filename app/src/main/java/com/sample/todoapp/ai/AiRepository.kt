package com.sample.todoapp.ai

import com.sample.todoapp.data.dao.ItemDao
import com.sample.todoapp.network.RetrofitClient

class AiRepository(private val itemDao: ItemDao? = null) {

    suspend fun sendMessage(userPrompt: String): String {
        return try {
            val response = RetrofitClient.apiService.sendMessage(AiChatRequest(userPrompt))
            if (response.isSuccessful && response.body() != null) {
                response.body()!!.response
            } else {
                generateFallbackResponse(userPrompt)
            }
        } catch (_: Exception) {
            generateFallbackResponse(userPrompt)
        }
    }

    private fun generateFallbackResponse(prompt: String): String {
        val lower = prompt.lowercase()
        val tasks = itemDao?.getAllTasks()?.value ?: emptyList()

        return when {
            lower.contains("today") -> {
                val pending = tasks.filter { it.completionStatus != "C" }
                if (pending.isEmpty()) {
                    "You have no tasks scheduled for today! Great job! 🎉"
                } else {
                    "Here are your tasks for today:\n" + pending.joinToString("\n") { "• ${it.title} (${it.priority ?: "Normal"})" }
                }
            }
            lower.contains("pending") -> {
                val pending = tasks.filter { it.completionStatus == "P" || it.completionStatus != "C" }
                if (pending.isEmpty()) {
                    "You have no pending tasks right now."
                } else {
                    "You have ${pending.size} pending task(s):\n" + pending.joinToString("\n") { "• ${it.title}" }
                }
            }
            lower.contains("plan") -> {
                "Here is a suggested plan for your day:\n1. Review your pending tasks.\n2. Focus on high priority items first.\n3. Take breaks to stay productive!"
            }
            lower.contains("hello") || lower.contains("hi") -> {
                "Hello! How can I assist you with your tasks today?"
            }
            else -> {
                "I'm your AI Todo Assistant. Ask me about your pending tasks, planning your day, or managing your schedule!"
            }
        }
    }
}
