package com.sample.todoapp.ai

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.sample.todoapp.data.TaskDatabase
import com.sample.todoapp.databinding.ActivityAiAssistantBinding

class AiAssistantActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAiAssistantBinding
    private lateinit var viewModel: AiViewModel
    private lateinit var chatAdapter: AiChatAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAiAssistantBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupViewModel()
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.aiToolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupViewModel() {
        val itemDao = TaskDatabase.getInstance(applicationContext).itemDao()
        val repository = AiRepository(itemDao)
        val factory = AiViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AiViewModel::class.java]
    }

    private fun setupRecyclerView() {
        chatAdapter = AiChatAdapter()
        binding.rvChatMessages.apply {
            layoutManager = LinearLayoutManager(this@AiAssistantActivity).apply {
                stackFromEnd = true
            }
            adapter = chatAdapter
        }
    }

    private fun setupListeners() {
        binding.btnSend.setOnClickListener {
            sendUserMessage()
        }

        binding.etMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendUserMessage()
                true
            } else {
                false
            }
        }

        binding.btnTodayTasks.setOnClickListener {
            viewModel.sendMessage("Show my today's tasks")
        }

        binding.btnPendingTasks.setOnClickListener {
            viewModel.sendMessage("Show my pending tasks")
        }

        binding.btnPlanDay.setOnClickListener {
            viewModel.sendMessage("Plan my day")
        }
    }

    private fun sendUserMessage() {
        val message = binding.etMessage.text.toString().trim()
        if (message.isNotEmpty()) {
            viewModel.sendMessage(message)
            binding.etMessage.text?.clear()
        }
    }

    private fun observeViewModel() {
        viewModel.messages.observe(this) { messages ->
            if (messages.isNotEmpty()) {
                binding.welcomeLayout.visibility = View.GONE
            }
            chatAdapter.submitList(messages) {
                if (messages.isNotEmpty()) {
                    binding.rvChatMessages.smoothScrollToPosition(messages.size - 1)
                }
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSend.isEnabled = !isLoading
        }
    }
}
