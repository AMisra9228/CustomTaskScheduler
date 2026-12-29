package com.sample.todoapp.home

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.sample.todoapp.R
import com.sample.todoapp.ai.AiAssistantActivity
import com.sample.todoapp.common.Utility
import com.sample.todoapp.data.entities.Item
import com.sample.todoapp.databinding.FragmentHomeBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var taskViewModel: ItemViewModel
    private lateinit var presentTaskAdapter: ItemAdapter
    private lateinit var upcomingTaskAdapter: ItemAdapter
    private lateinit var overdueTaskAdapter: ItemAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    @SuppressLint("ResourceType")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        binding.toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.mnuReport -> {
                    Toast.makeText(context, "Report", Toast.LENGTH_SHORT).show()
                    true
                }

                R.id.aiAssitant -> {
                    val intent = Intent(
                        requireContext(),
                        AiAssistantActivity::class.java
                    )
                    startActivity(intent)
                    true
                }

                R.id.mnuLogout -> {
                    Utility().clearUserLoginData(requireContext())
                    true
                }

                else -> false
            }
        }

        taskViewModel = ViewModelProvider(this)[ItemViewModel::class.java]

        presentTaskAdapter = createTaskAdapter()
        upcomingTaskAdapter = createTaskAdapter()
        overdueTaskAdapter = createTaskAdapter()

        val concatAdapter = ConcatAdapter(
            SectionHeaderAdapter("Present Tasks"),
            presentTaskAdapter,
            SectionHeaderAdapter("Upcoming Tasks"),
            upcomingTaskAdapter,
            SectionHeaderAdapter("Overdue Tasks"),
            overdueTaskAdapter
        )

        binding.productsRv.layoutManager = LinearLayoutManager(requireContext()).apply {
            initialPrefetchItemCount = 6
        }

        binding.productsRv.adapter = concatAdapter

        taskViewModel.allTodo.observe(viewLifecycleOwner) { todos ->
            todos?.let {
                arrangeTasksByDate(it)
            }
        }

        return binding.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.item_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    private fun showUpdateDialog(todo: Item) {

        val dialogView = layoutInflater.inflate(
            R.layout.dialog_update_todo, null
        )

        val titleEditText: EditText = dialogView.findViewById(R.id.editTextTitle)
        val descriptionEditText: EditText = dialogView.findViewById(R.id.editTextDes)
        val radioButtonLow: RadioButton = dialogView.findViewById(R.id.radioButton1)
        val radioButtonMedium: RadioButton = dialogView.findViewById(R.id.radioButton2)
        val radioButtonHigh: RadioButton = dialogView.findViewById(R.id.radioButton3)
        val jobDuration: CheckBox = dialogView.findViewById(R.id.taskDuration)
        val taskDate: TextView = dialogView.findViewById(R.id.taskDt)
        val dateSelect: ImageView = dialogView.findViewById(R.id.dt_select)

        var status = todo.priority

        when (todo.priority) {
            "L" -> radioButtonLow.isChecked = true
            "M" -> radioButtonMedium.isChecked = true
            "H" -> radioButtonHigh.isChecked = true
        }

        var duration = todo.jobStatus ?: "N"
        jobDuration.isChecked = duration == "C"

        jobDuration.setOnCheckedChangeListener { _, isChecked ->
            duration = if (isChecked) "C" else "P"
        }

        dialogView.findViewById<RadioGroup>(R.id.radioGroup1)
            .setOnCheckedChangeListener { _, checkedId ->
                status = when (checkedId) {
                    R.id.radioButton1 -> "L"
                    R.id.radioButton2 -> "M"
                    R.id.radioButton3 -> "H"
                    else -> status
                }
            }

        titleEditText.setText(todo.title)
        descriptionEditText.setText(todo.description)
        taskDate.text = todo.created

        dateSelect.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    val selectedDate = String.format(
                        Locale.getDefault(),
                        "%02d-%02d-%04d",
                        dayOfMonth,
                        month + 1,
                        year
                    )
                    taskDate.text = selectedDate
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        }

        taskDate.setOnClickListener {
            dateSelect.performClick()
        }

        val builder = AlertDialog.Builder(requireContext())
            .setTitle("Update Todo")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val updatedTodo = todo.copy(
                    title = titleEditText.text.toString(),
                    description = descriptionEditText.text.toString(),
                    priority = status,
                    created = taskDate.text.toString(),
                    jobStatus = duration
                )
                taskViewModel.updateToDo(updatedTodo)
            }
            .setNegativeButton("Cancel", null)

        builder.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun createTaskAdapter(): ItemAdapter {
        return ItemAdapter(
            onItemClick = { item ->
                if (item.completionStatus == "C") {
                    Toast.makeText(
                        requireContext(),
                        "Task is already completed",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    showUpdateDialog(item)
                }
            },
            onItemDelete = { item ->
                taskViewModel.deleteToDo(item)
            },
            onTaskCompletionChanged = { item, isChecked ->
                val newStatus = if (isChecked) "C" else "P"
                if (item.completionStatus != newStatus) {
                    val updatedTodo = item.copy(completionStatus = newStatus)
                    taskViewModel.updateToDo(updatedTodo)
                }
            }
        )
    }

    private fun arrangeTasksByDate(todos: List<Item>) {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.Default) {
            val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).apply {
                isLenient = false
            }

            val todayStr = dateFormat.format(Date())
            val todayTime = try {
                dateFormat.parse(todayStr)?.time ?: System.currentTimeMillis()
            } catch (_: Exception) {
                System.currentTimeMillis()
            }

            data class TaskWithTimestamp(val task: Item, val timestamp: Long)

            val presentTasks = mutableListOf<TaskWithTimestamp>()
            val upcomingTasks = mutableListOf<TaskWithTimestamp>()
            val overdueTasks = mutableListOf<TaskWithTimestamp>()

            todos.forEach { task ->
                val rawDate = task.created?.trim()?.replace(" ", "") ?: ""
                val timestamp = try {
                    dateFormat.parse(rawDate)?.time ?: Long.MAX_VALUE
                } catch (_: Exception) {
                    Long.MAX_VALUE
                }

                val itemWithTime = TaskWithTimestamp(task, timestamp)

                when {
                    timestamp == Long.MAX_VALUE -> upcomingTasks.add(itemWithTime)
                    timestamp < todayTime -> overdueTasks.add(itemWithTime)
                    timestamp == todayTime -> presentTasks.add(itemWithTime)
                    else -> upcomingTasks.add(itemWithTime)
                }
            }

            overdueTasks.sortBy { it.timestamp }
            presentTasks.sortBy { it.timestamp }
            upcomingTasks.sortBy { it.timestamp }

            val presentList = presentTasks.map { it.task }
            val upcomingList = upcomingTasks.map { it.task }
            val overdueList = overdueTasks.map { it.task }

            withContext(Dispatchers.Main) {
                presentTaskAdapter.submitList(presentList)
                upcomingTaskAdapter.submitList(upcomingList)
                overdueTaskAdapter.submitList(overdueList)
            }
        }
    }
}
