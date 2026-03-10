package com.example.caexam.ui.calendar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.caexam.adapter.TaskAdapter
import com.example.caexam.databinding.FragmentCalendarBinding
import com.example.caexam.ui.task.TaskViewModel
import com.example.caexam.ui.task.TaskViewModelFactory
import com.example.caexam.util.DateUtils

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels {
        TaskViewModelFactory(requireActivity().application)
    }

    private lateinit var calendarAdapter: TaskAdapter
    private var selectedDateMillis = System.currentTimeMillis()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapter()
        setupCalendar()
        observeViewModel()
    }

    private fun setupAdapter() {
        calendarAdapter = TaskAdapter(
            onCheckChanged = { task ->
                viewModel.toggleTaskCompletion(task)
            },
            onDeleteClick = { task ->
                viewModel.deleteTask(task.id)
            }
        )

        binding.recyclerCalendarTasks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = calendarAdapter
        }
    }

    private fun setupCalendar() {
        // Show tasks for today on first load
        updateTasksForDate(selectedDateMillis)

        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = java.util.Calendar.getInstance()
            calendar.set(year, month, dayOfMonth, 0, 0, 0)
            calendar.set(java.util.Calendar.MILLISECOND, 0)
            selectedDateMillis = calendar.timeInMillis
            updateTasksForDate(selectedDateMillis)
        }
    }

    private fun updateTasksForDate(dateMillis: Long) {
        binding.textSelectedDate.text = "Tasks for ${DateUtils.formatDate(dateMillis)}"
        val tasks = viewModel.getTasksForDate(dateMillis)
        calendarAdapter.submitList(tasks.toList())
    }

    private fun observeViewModel() {
        // Refresh calendar tasks when task list updates
        viewModel.allTasks.observe(viewLifecycleOwner) {
            updateTasksForDate(selectedDateMillis)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
