package com.sample.todoapp.home

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sample.todoapp.data.entities.Item
import com.sample.todoapp.databinding.TaskItemBinding

class ItemAdapter(
    private val onItemClick: (Item) -> Unit,
    private val onItemDelete: (Item) -> Unit,
    private val onTaskCompletionChanged: (Item, Boolean) -> Unit
) : ListAdapter<Item, ItemAdapter.TodoViewHolder>(TodoDiffCallback()) {

    companion object {
        private val COLOR_HIGH_PRIORITY = Color.parseColor("#F54927")
        private val COLOR_MEDIUM_PRIORITY = Color.parseColor("#2967FF")
        private val COLOR_LOW_PRIORITY = Color.parseColor("#FFCD29")

        private val COLOR_COMPLETED_TEXT = Color.parseColor("#2E7D32")
        private val COLOR_COMPLETED_BG = ColorStateList.valueOf(Color.parseColor("#E8F5E9"))

        private val COLOR_PENDING_TEXT = Color.parseColor("#EF6C00")
        private val COLOR_PENDING_BG = ColorStateList.valueOf(Color.parseColor("#FFF3E0"))
    }

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long {
        return getItem(position).id?.toLong() ?: position.toLong()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TodoViewHolder {
        val binding = TaskItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TodoViewHolder(binding, onTaskCompletionChanged)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val todo = getItem(position)
        holder.bind(todo)

        holder.itemView.setOnClickListener {
            onItemClick(todo)
        }

        holder.itemView.setOnLongClickListener {
            onItemDelete(todo)
            true
        }
    }

    class TodoViewHolder(
        private val binding: TaskItemBinding,
        private val onTaskCompletionChanged: (Item, Boolean) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(todo: Item) {
            binding.taskItemName.text = todo.title
            binding.taskItemDes.text = todo.description
            binding.taskDate.text = todo.created
            binding.taskStatus.text = todo.priority

            val isCompleted = todo.completionStatus == "C"

            binding.checkTaskCompleted.setOnCheckedChangeListener(null)
            binding.checkTaskCompleted.isChecked = isCompleted

            binding.checkTaskCompleted.setOnCheckedChangeListener { buttonView, isChecked ->
                if (buttonView.isPressed) {
                    onTaskCompletionChanged(todo, isChecked)
                }
            }

            when (todo.priority) {
                "H" -> {
                    binding.cardViewProduct.setCardBackgroundColor(
                        binding.root.context.getColor(android.R.color.darker_gray)
                    )
                    binding.taskStatus.setTextColor(COLOR_HIGH_PRIORITY)
                }
                "M" -> {
                    binding.cardViewProduct.setCardBackgroundColor(
                        binding.root.context.getColor(android.R.color.darker_gray)
                    )
                    binding.taskStatus.setTextColor(COLOR_MEDIUM_PRIORITY)
                }
                "L" -> {
                    binding.cardViewProduct.setCardBackgroundColor(
                        binding.root.context.getColor(android.R.color.darker_gray)
                    )
                    binding.taskStatus.setTextColor(COLOR_LOW_PRIORITY)
                }
            }

            if (isCompleted) {
                binding.checkTaskCompleted.text = "Completed"
                binding.checkTaskCompleted.setTextColor(COLOR_COMPLETED_TEXT)
                binding.checkTaskCompleted.setBackgroundTintList(COLOR_COMPLETED_BG)
            } else {
                binding.checkTaskCompleted.text = "Pending"
                binding.checkTaskCompleted.setTextColor(COLOR_PENDING_TEXT)
                binding.checkTaskCompleted.setBackgroundTintList(COLOR_PENDING_BG)
            }
        }
    }

    class TodoDiffCallback : DiffUtil.ItemCallback<Item>() {
        override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean {
            return oldItem == newItem
        }
    }
}
