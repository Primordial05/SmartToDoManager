package com.example.caexam.ui.task

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.example.caexam.data.model.Task
import com.example.caexam.databinding.FragmentEditTaskBinding
import com.example.caexam.ui.main.MainActivity
import com.example.caexam.util.DateUtils
import com.example.caexam.util.PermissionHelper
import java.util.Calendar

class EditTaskFragment : Fragment() {

    private var _binding: FragmentEditTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels {
        TaskViewModelFactory(requireActivity().application)
    }

    private var currentTask: Task? = null
    private var selectedDateMillis = 0L
    private var selectedReminderMillis = 0L

    // Tracks whether the observer has already
    // handled a result. Without this flag the
    // operationResult observer fires again when
    // a new fragment is opened because LiveData
    // replays the last value to new observers.
    // This is the root cause of the edit-once bug.
    private var hasHandledResult = false

    // Runtime permission launcher for API 33+
    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                checkAlarmPermissionAndUpdate()
            } else {
                Snackbar.make(
                    binding.root,
                    "Notification permission denied. Task updated without reminder.",
                    Snackbar.LENGTH_LONG
                ).show()
                updateTaskWithoutReminder()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Reset the result handler flag every time
        // the view is created so the observer is
        // ready for a fresh operation
        hasHandledResult = false

        val taskId = arguments?.getString("taskId")
        if (taskId == null) {
            Snackbar.make(binding.root, "Task not found", Snackbar.LENGTH_SHORT).show()
            closeEditScreen()
            return
        }

        val task = viewModel.allTasks.value?.find { it.id == taskId }
        if (task == null) {
            Snackbar.make(binding.root, "Task not found", Snackbar.LENGTH_SHORT).show()
            closeEditScreen()
            return
        }

        currentTask = task
        prefillForm(task)
        setupClickListeners()
        observeViewModel()
    }

    private fun prefillForm(task: Task) {
        binding.editTitle.setText(task.title)
        binding.editDescription.setText(task.description)

        selectedDateMillis = task.dueDateMillis
        selectedReminderMillis = task.reminderMillis

        binding.textSelectedDate.text = DateUtils.formatDate(task.dueDateMillis)

        if (task.reminderMillis > 0) {
            binding.textSelectedReminder.text = DateUtils.formatDateTime(task.reminderMillis)
        } else {
            binding.textSelectedReminder.text = "No reminder set"
        }

        when (task.priority) {
            Task.PRIORITY_HIGH -> binding.radioHigh.isChecked = true
            Task.PRIORITY_LOW -> binding.radioLow.isChecked = true
            else -> binding.radioMedium.isChecked = true
        }
    }

    private fun setupClickListeners() {
        binding.buttonPickDate.setOnClickListener {
            showDatePicker()
        }
        binding.buttonPickReminder.setOnClickListener {
            showReminderDateTimePicker()
        }
        binding.buttonUpdateTask.setOnClickListener {
            handleUpdateTask()
        }
    }

    // Step 1 — validate then check permissions
    private fun handleUpdateTask() {
        if (!validateInputs()) return

        // Cancel the old reminder before scheduling
        // a new one to prevent duplicate alarms
        currentTask?.let { task ->
            if (task.reminderMillis > 0) {
                viewModel.cancelReminderForTask(task.id)
            }
        }

        if (selectedReminderMillis == 0L) {
            proceedToUpdateTask()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!PermissionHelper.areNotificationsEnabled(requireContext())) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            } else {
                checkAlarmPermissionAndUpdate()
            }
        } else {
            checkAlarmPermissionAndUpdate()
        }
    }

    // Step 2 — check exact alarm permission
    private fun checkAlarmPermissionAndUpdate() {
        if (!PermissionHelper.canScheduleExactAlarms(requireContext())) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Alarm Permission Required")
                .setMessage("To send you task reminders at the exact time you chose, this app needs permission to schedule exact alarms. Please enable it in the next screen.")
                .setPositiveButton("Open Settings") { _, _ ->
                    PermissionHelper.openAlarmPermissionSettings(requireContext())
                }
                .setNegativeButton("Update Without Reminder") { _, _ ->
                    updateTaskWithoutReminder()
                }
                .show()
        } else {
            proceedToUpdateTask()
        }
    }

    // Step 3 — save the updated task with reminder
    private fun proceedToUpdateTask() {
        val original = currentTask ?: return
        val updated = original.copy(
            title = binding.editTitle.text.toString().trim(),
            description = binding.editDescription.text.toString().trim(),
            dueDateMillis = selectedDateMillis,
            reminderMillis = selectedReminderMillis,
            priority = getPriority()
        )
        viewModel.updateTask(updated)
    }

    // Save updated task but strip reminder
    private fun updateTaskWithoutReminder() {
        val original = currentTask ?: return
        val updated = original.copy(
            title = binding.editTitle.text.toString().trim(),
            description = binding.editDescription.text.toString().trim(),
            dueDateMillis = selectedDateMillis,
            reminderMillis = 0L,
            priority = getPriority()
        )
        viewModel.updateTask(updated)
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        if (selectedDateMillis != 0L) {
            calendar.timeInMillis = selectedDateMillis
        }
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                val selected = Calendar.getInstance()
                selected.set(year, month, day, 0, 0, 0)
                selected.set(Calendar.MILLISECOND, 0)
                selectedDateMillis = selected.timeInMillis
                binding.textSelectedDate.text = DateUtils.formatDate(selectedDateMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showReminderDateTimePicker() {
        val calendar = Calendar.getInstance()
        if (selectedReminderMillis != 0L) {
            calendar.timeInMillis = selectedReminderMillis
        }
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                TimePickerDialog(
                    requireContext(),
                    { _, hour, minute ->
                        val reminderCal = Calendar.getInstance()
                        reminderCal.set(year, month, day, hour, minute, 0)
                        reminderCal.set(Calendar.MILLISECOND, 0)
                        val reminderMillis = reminderCal.timeInMillis

                        if (reminderMillis <= System.currentTimeMillis()) {
                            Snackbar.make(binding.root, "Reminder time must be in the future.", Snackbar.LENGTH_LONG).show()
                            return@TimePickerDialog
                        }

                        selectedReminderMillis = reminderMillis
                        binding.textSelectedReminder.text = DateUtils.formatDateTime(selectedReminderMillis)
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    false
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun getPriority(): String {
        return when (binding.radioGroupPriority.checkedRadioButtonId) {
            binding.radioHigh.id -> Task.PRIORITY_HIGH
            binding.radioLow.id -> Task.PRIORITY_LOW
            else -> Task.PRIORITY_MEDIUM
        }
    }

    private fun validateInputs(): Boolean {
        val title = binding.editTitle.text.toString().trim()
        if (title.isEmpty()) {
            binding.layoutTitle.error = "Task title is required"
            return false
        }
        binding.layoutTitle.error = null

        if (selectedDateMillis == 0L) {
            Snackbar.make(binding.root, "Please select a due date", Snackbar.LENGTH_LONG).show()
            return false
        }
        return true
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.buttonUpdateTask.isEnabled = !isLoading
        }

        viewModel.operationResult.observe(viewLifecycleOwner) { result ->

            // Skip if this result was already handled
            // This prevents the observer from firing
            // again when a new EditTaskFragment is
            // opened and LiveData delivers the last
            // cached value to the new observer
            if (hasHandledResult) return@observe
            hasHandledResult = true

            if (result.isSuccess) {
                // Schedule the new reminder after
                // the task is successfully updated
                if (selectedReminderMillis > 0) {
                    val updatedTask = viewModel.allTasks.value?.find { it.id == currentTask?.id }
                    updatedTask?.let { task ->
                        viewModel.scheduleReminderIfNeeded(
                            task.id,
                            task.title,
                            task.reminderMillis
                        )
                    }
                }

                Snackbar.make(binding.root, "Task updated successfully!", Snackbar.LENGTH_SHORT).show()
                closeEditScreen()

            } else {
                // Reset flag so the user can try
                // again after a failed update
                hasHandledResult = false

                Snackbar.make(
                    binding.root,
                    result.exceptionOrNull()?.message ?: "Update failed",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun closeEditScreen() {
        (activity as? MainActivity)?.hideFragmentContainer()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
