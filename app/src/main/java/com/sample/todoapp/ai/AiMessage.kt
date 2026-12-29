package com.sample.todoapp.ai

data class AiMessage(
    val message: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
)
