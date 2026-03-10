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
import com.example.caexam.databinding.FragmentAddTaskBinding
import com.example.caexam.ui.main.MainActivity
import com.example.caexam.util.DateUtils
import com.example.caexam.util.PermissionHelper
import java.util.Calendar

class AddTaskFragment : Fragment() {

    private var _binding:
        FragmentAddTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by
        activityViewModels {
            TaskViewModelFactory(
                requireActivity().application
            )
        }

    private var selectedDateMillis = 0L
    private var selectedReminderMillis = 0L

    // Tracks whether a save was initiated
    // so we only navigate once per save
    private var isSaving = false

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts
                .RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                checkAlarmPermissionAndSave()
            } else {
                Snackbar.make(
                    binding.root,
                    "Notification permission " +
                    "denied. Task saved " +
                    "without reminder.",
                    Snackbar.LENGTH_LONG
                ).show()
                saveTaskWithoutReminder()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTaskBinding
            .inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)
        // Reset save flag every time the
        // fragment view is created fresh
        isSaving = false
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.buttonPickDate
            .setOnClickListener {
                showDatePicker()
            }
        binding.buttonPickReminder
            .setOnClickListener {
                showReminderDateTimePicker()
            }
        binding.buttonSaveTask
            .setOnClickListener {
                if (!isSaving) {
                    handleSaveTask()
                }
            }
    }

    private fun handleSaveTask() {
        if (!validateInputs()) return

        if (selectedReminderMillis == 0L) {
            proceedToSaveTask()
            return
        }

        if (Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {
            if (!PermissionHelper
                    .areNotificationsEnabled(
                        requireContext()
                    )
            ) {
                notificationPermissionLauncher
                    .launch(
                        android.Manifest
                            .permission
                            .POST_NOTIFICATIONS
                    )
            } else {
                checkAlarmPermissionAndSave()
            }
        } else {
            checkAlarmPermissionAndSave()
        }
    }

    private fun checkAlarmPermissionAndSave() {
        if (!PermissionHelper
                .canScheduleExactAlarms(
                    requireContext()
                )
        ) {
            MaterialAlertDialogBuilder(
                requireContext()
            )
                .setTitle(
                    "Alarm Permission Required"
                )
                .setMessage(
                    "To send you task reminders " +
                    "at the exact time you chose, " +
                    "this app needs permission to " +
                    "schedule exact alarms. Please " +
                    "enable it in the next screen."
                )
                .setPositiveButton(
                    "Open Settings"
                ) { _, _ ->
                    PermissionHelper
                        .openAlarmPermissionSettings(
                            requireContext()
                        )
                }
                .setNegativeButton(
                    "Save Without Reminder"
                ) { _, _ ->
                    saveTaskWithoutReminder()
                }
                .show()
        } else {
            proceedToSaveTask()
        }
    }

    private fun proceedToSaveTask() {
        isSaving = true
        val task = Task(
            title = binding.editTitle
                .text.toString().trim(),
            description = binding
                .editDescription
                .text.toString().trim(),
            dueDateMillis = selectedDateMillis,
            reminderMillis =
                selectedReminderMillis,
            priority = getPriority()
        )
        viewModel.addTask(task)
    }

    private fun saveTaskWithoutReminder() {
        isSaving = true
        val task = Task(
            title = binding.editTitle
                .text.toString().trim(),
            description = binding
                .editDescription
                .text.toString().trim(),
            dueDateMillis = selectedDateMillis,
            reminderMillis = 0L,
            priority = getPriority()
        )
        viewModel.addTask(task)
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                val selected =
                    Calendar.getInstance()
                selected.set(
                    year, month, day, 0, 0, 0
                )
                selected.set(
                    Calendar.MILLISECOND, 0
                )
                selectedDateMillis =
                    selected.timeInMillis
                binding.textSelectedDate.text =
                    DateUtils.formatDate(
                        selectedDateMillis
                    )
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(
                Calendar.DAY_OF_MONTH
            )
        ).show()
    }

    private fun showReminderDateTimePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                TimePickerDialog(
                    requireContext(),
                    { _, hour, minute ->
                        val reminderCal =
                            Calendar.getInstance()
                        reminderCal.set(
                            year, month, day,
                            hour, minute, 0
                        )
                        reminderCal.set(
                            Calendar.MILLISECOND,
                            0
                        )
                        val reminderMillis =
                            reminderCal
                                .timeInMillis

                        if (reminderMillis <=
                            System
                                .currentTimeMillis()
                        ) {
                            Snackbar.make(
                                binding.root,
                                "Reminder time " +
                                "must be in the " +
                                "future.",
                                Snackbar.LENGTH_LONG
                            ).show()
                            return@TimePickerDialog
                        }

                        selectedReminderMillis =
                            reminderMillis
                        binding
                            .textSelectedReminder
                            .text =
                            DateUtils
                                .formatDateTime(
                                    selectedReminderMillis
                                )
                    },
                    calendar.get(
                        Calendar.HOUR_OF_DAY
                    ),
                    calendar.get(
                        Calendar.MINUTE
                    ),
                    false
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(
                Calendar.DAY_OF_MONTH
            )
        ).show()
    }

    private fun getPriority(): String {
        return when (
            binding.radioGroupPriority
                .checkedRadioButtonId
        ) {
            binding.radioHigh.id ->
                Task.PRIORITY_HIGH
            binding.radioLow.id ->
                Task.PRIORITY_LOW
            else -> Task.PRIORITY_MEDIUM
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true

        val title = binding.editTitle
            .text.toString().trim()
        if (title.isEmpty()) {
            binding.layoutTitle.error =
                "Task title is required"
            isValid = false
        } else {
            binding.layoutTitle.error = null
        }

        if (title.length > 100) {
            binding.layoutTitle.error =
                "Title must be under " +
                "100 characters"
            isValid = false
        }

        if (selectedDateMillis == 0L) {
            Snackbar.make(
                binding.root,
                "Please select a due date",
                Snackbar.LENGTH_LONG
            ).show()
            isValid = false
        }

        return isValid
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(
            viewLifecycleOwner
        ) { isLoading ->
            binding.progressBar.visibility =
                if (isLoading == true)
                    View.VISIBLE
                else View.GONE
            binding.buttonSaveTask.isEnabled =
                isLoading != true
        }

        viewModel.operationResult.observe(
            viewLifecycleOwner
        ) { result ->
            // Only handle if we initiated
            // a save from this fragment
            if (!isSaving) return@observe

            if (result == null) return@observe

            if (result.isSuccess) {
                // Schedule reminder if set
                if (selectedReminderMillis > 0) {
                    val savedTask = viewModel
                        .allTasks.value
                        ?.firstOrNull {
                            it.reminderMillis ==
                                selectedReminderMillis
                        }
                    savedTask?.let { task ->
                        viewModel
                            .scheduleReminderIfNeeded(
                                task.id,
                                task.title,
                                task.reminderMillis
                            )
                    }
                }

                clearForm()

                // Navigate to dashboard
                // immediately after save
                (activity as? MainActivity)
                    ?.navigateToDashboard()

            } else {
                // Reset flag so user can
                // try again after failure
                isSaving = false
                Snackbar.make(
                    binding.root,
                    result.exceptionOrNull()
                        ?.message
                        ?: "Failed to save task",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun clearForm() {
        binding.editTitle.text?.clear()
        binding.editDescription.text?.clear()
        binding.textSelectedDate.text = ""
        binding.textSelectedReminder.text = ""
        binding.radioMedium.isChecked = true
        selectedDateMillis = 0L
        selectedReminderMillis = 0L
        isSaving = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
