package com.sample.todoapp.ai

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class AiViewModel(private val repository: AiRepository = AiRepository()) : ViewModel() {

    private val _messages = MutableLiveData<List<AiMessage>>(emptyList())
    val messages: LiveData<List<AiMessage>> get() = _messages

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun sendMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty()) return

        val currentList = _messages.value.orEmpty().toMutableList()
        val userMsg = AiMessage(message = trimmed, isUser = true)
        currentList.add(userMsg)
        _messages.value = currentList

        _isLoading.value = true

        viewModelScope.launch {
            val responseText = repository.sendMessage(trimmed)
            val aiMsg = AiMessage(message = responseText, isUser = false)
            val updatedList = _messages.value.orEmpty().toMutableList()
            updatedList.add(aiMsg)
            _messages.value = updatedList
            _isLoading.value = false
        }
    }
}

class AiViewModelFactory(private val repository: AiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AiViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AiViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
