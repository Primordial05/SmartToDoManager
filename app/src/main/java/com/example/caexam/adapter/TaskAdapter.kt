package com.example.caexam.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.caexam.R
import com.example.caexam.data.model.Task
import com.example.caexam.databinding.ItemTaskBinding
import com.example.caexam.util.DateUtils

class TaskAdapter(
    private val onCheckChanged: (Task) -> Unit,
    private val onDeleteClick: (Task) -> Unit,
    private val onItemClick: (Task) -> Unit = {}
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(
    TaskDiffCallback()
) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {
        // getItem from ListAdapter is always safe
        // because DiffUtil manages the list size
        holder.bind(getItem(position))
    }

    // getItemForSwipe is used by ItemTouchHelper
    // to identify which task was swiped
    fun getItemForSwipe(position: Int): Task {
        return getItem(position)
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {

            binding.textTaskTitle.text = task.title

            if (task.description.isNotEmpty()) {
                binding.textTaskDescription.text =
                    task.description
            } else {
                binding.textTaskDescription.text =
                    "No description"
            }

            binding.textTaskDueDate.text =
                "Due: ${DateUtils.formatDate(
                    task.dueDateMillis
                )}"

            // Priority color indicator on left edge
            val color = when (task.priority) {
                Task.PRIORITY_HIGH ->
                    itemView.context.getColor(
                        R.color.priority_high
                    )
                Task.PRIORITY_LOW ->
                    itemView.context.getColor(
                        R.color.priority_low
                    )
                else ->
                    itemView.context.getColor(
                        R.color.priority_medium
                    )
            }
            binding.viewPriorityIndicator
                .setBackgroundColor(color)

            // Apply strikethrough and fade for
            // completed tasks. Clear flags for
            // pending tasks to handle RecyclerView
            // view recycling correctly
            if (task.isCompleted) {
                binding.textTaskTitle.paintFlags =
                    binding.textTaskTitle.paintFlags or
                            Paint.STRIKE_THRU_TEXT_FLAG
                binding.root.alpha = 0.55f
            } else {
                binding.textTaskTitle.paintFlags =
                    binding.textTaskTitle.paintFlags and
                            Paint.STRIKE_THRU_TEXT_FLAG
                                .inv()
                binding.root.alpha = 1.0f
            }

            // Clear listener before setting checked
            // state to prevent recursive calls that
            // cause infinite Firestore update loops
            binding.checkBoxComplete
                .setOnCheckedChangeListener(null)
            binding.checkBoxComplete.isChecked =
                task.isCompleted
            binding.checkBoxComplete
                .setOnCheckedChangeListener {
                    _, _ -> onCheckChanged(task)
                }

            binding.buttonDeleteTask
                .setOnClickListener {
                    onDeleteClick(task)
                }

            // Whole card click opens edit screen
            binding.root.setOnClickListener {
                onItemClick(task)
            }
        }
    }

    class TaskDiffCallback :
        DiffUtil.ItemCallback<Task>() {

        override fun areItemsTheSame(
            oldItem: Task,
            newItem: Task
        ): Boolean = oldItem.id == newItem.id

        // data class equality checks all fields
        override fun areContentsTheSame(
            oldItem: Task,
            newItem: Task
        ): Boolean = oldItem == newItem
    }
}
