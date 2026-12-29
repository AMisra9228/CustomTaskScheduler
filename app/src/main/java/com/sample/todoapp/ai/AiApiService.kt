package com.sample.todoapp.ai

import retrofit2.http.Body
import retrofit2.http.POST

interface AiApiService {

    @POST("api/ai/chat")
    suspend fun sendMessage(
        @Body request: AiChatRequest
    ): retrofit2.Response<AiChatResponse>
}