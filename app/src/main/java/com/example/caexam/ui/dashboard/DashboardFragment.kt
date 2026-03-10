package com.example.caexam.ui.dashboard

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.caexam.R
import com.example.caexam.adapter.TaskAdapter
import com.example.caexam.databinding.FragmentDashboardBinding
import com.example.caexam.ui.main.MainActivity
import com.example.caexam.ui.task.EditTaskFragment
import com.example.caexam.ui.task.TaskViewModel
import com.example.caexam.ui.task.TaskViewModelFactory
import com.example.caexam.util.SwipeToDeleteCallback
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? =
        null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by
        activityViewModels {
            TaskViewModelFactory(
                requireActivity().application
            )
        }

    private lateinit var pendingAdapter: TaskAdapter
    private lateinit var completedAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding
            .inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)
        setupGreeting()
        setupRecyclerViews()
        setupSearch()
        setupFilterChips()
        observeViewModel()
    }

    private fun setupGreeting() {
        val hour = java.util.Calendar.getInstance()
            .get(java.util.Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good Morning!"
            hour < 17 -> "Good Afternoon!"
            else -> "Good Evening!"
        }
        binding.textGreeting.text = greeting
        val fmt = SimpleDateFormat(
            "EEEE, MMMM dd yyyy",
            Locale.getDefault()
        )
        binding.textDate.text = fmt.format(Date())
    }

    private fun setupSearch() {
        binding.editSearch.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    viewModel.setSearchQuery(
                        s?.toString() ?: ""
                    )
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            }
        )
    }

    private fun setupFilterChips() {
        binding.chipAll.setOnClickListener {
            viewModel.setFilter("ALL")
        }
        binding.chipPending.setOnClickListener {
            viewModel.setFilter("PENDING")
        }
        binding.chipCompleted.setOnClickListener {
            viewModel.setFilter("COMPLETED")
        }
        binding.chipHigh.setOnClickListener {
            viewModel.setFilter("HIGH")
        }
        binding.chipMedium.setOnClickListener {
            viewModel.setFilter("MEDIUM")
        }
        binding.chipLow.setOnClickListener {
            viewModel.setFilter("LOW")
        }
    }

    private fun setupRecyclerViews() {
        pendingAdapter = TaskAdapter(
            onCheckChanged = { task ->
                viewModel.toggleTaskCompletion(task)
            },
            onDeleteClick = { task ->
                showDeleteDialog(task.id)
            },
            onItemClick = { task ->
                openEditScreen(task.id)
            }
        )

        completedAdapter = TaskAdapter(
            onCheckChanged = { task ->
                viewModel.toggleTaskCompletion(task)
            },
            onDeleteClick = { task ->
                showDeleteDialog(task.id)
            },
            onItemClick = { task ->
                openEditScreen(task.id)
            }
        )

        binding.recyclerPendingTasks.apply {
            layoutManager = LinearLayoutManager(
                requireContext()
            )
            adapter = pendingAdapter
        }

        binding.recyclerCompletedTasks.apply {
            layoutManager = LinearLayoutManager(
                requireContext()
            )
            adapter = completedAdapter
        }

        val swipeCallback =
            object : SwipeToDeleteCallback() {
                override fun onSwiped(
                    viewHolder: RecyclerView
                    .ViewHolder,
                    direction: Int
                ) {
                    val pos =
                        viewHolder.adapterPosition
                    val task =
                        pendingAdapter
                            .getItemForSwipe(pos)
                    showDeleteDialog(task.id)
                    pendingAdapter
                        .notifyItemChanged(pos)
                }
            }
        ItemTouchHelper(swipeCallback)
            .attachToRecyclerView(
                binding.recyclerPendingTasks
            )
    }

    private fun showDeleteDialog(taskId: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Task")
            .setMessage(
                "Are you sure you want to " +
                "delete this task?"
            )
            .setNegativeButton("Cancel") {
                dialog, _ -> dialog.dismiss()
            }
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteTask(taskId)
            }
            .show()
    }

    private fun openEditScreen(taskId: String) {
        val fragment = EditTaskFragment()
        val args = Bundle()
        args.putString("taskId", taskId)
        fragment.arguments = args

        val mainActivity =
            activity as? MainActivity ?: return
        mainActivity.showFragmentContainer()
        mainActivity.supportFragmentManager
            .beginTransaction()
            .replace(
                R.id.fragmentContainer,
                fragment
            )
            .addToBackStack("edit_task")
            .commit()
    }

    private fun observeViewModel() {
        viewModel.filteredTasks.observe(
            viewLifecycleOwner
        ) { tasks ->
            val pending = tasks.filter {
                !it.isCompleted
            }
            val completed = tasks.filter {
                it.isCompleted
            }

            pendingAdapter.submitList(
                pending.toList()
            )
            completedAdapter.submitList(
                completed.toList()
            )

            val totalTasks =
                viewModel.allTasks.value?.size ?: 0
            binding.cardWelcome.visibility =
                if (totalTasks == 0) View.VISIBLE
                else View.GONE

            val hasActiveSearch = viewModel
                .searchQuery.value
                ?.isNotEmpty() == true
            val hasActiveFilter = viewModel
                .activeFilter.value != "ALL"

            binding.textNoResults.visibility =
                if (tasks.isEmpty() &&
                    (hasActiveSearch ||
                            hasActiveFilter)
                ) View.VISIBLE
                else View.GONE

            binding.textNoPending.visibility =
                if (pending.isEmpty() &&
                    !binding.textNoResults.isShown
                ) View.VISIBLE
                else View.GONE

            binding.textNoCompleted.visibility =
                if (completed.isEmpty() &&
                    !binding.textNoResults.isShown
                ) View.VISIBLE
                else View.GONE
        }

        viewModel.totalTasks.observe(
            viewLifecycleOwner
        ) {
            binding.textTotalTasks.text =
                it.toString()
        }

        viewModel.completedTasks.observe(
            viewLifecycleOwner
        ) {
            binding.textCompletedTasks.text =
                it.toString()
        }

        viewModel.pendingTasks.observe(
            viewLifecycleOwner
        ) {
            binding.textPendingTasks.text =
                it.toString()
        }

        viewModel.completionPercentage.observe(
            viewLifecycleOwner
        ) { percentage ->
            binding.textPercentage.text =
                "$percentage%"
            binding.progressBarCompletion
                .progress = percentage
        }

        viewModel.highPriorityCount.observe(
            viewLifecycleOwner
        ) {
            binding.textHighCount.text =
                it.toString()
        }

        viewModel.mediumPriorityCount.observe(
            viewLifecycleOwner
        ) {
            binding.textMediumCount.text =
                it.toString()
        }

        viewModel.lowPriorityCount.observe(
            viewLifecycleOwner
        ) {
            binding.textLowCount.text =
                it.toString()
        }

        viewModel.isLoading.observe(
            viewLifecycleOwner
        ) { isLoading ->
            binding.progressBarLoading.visibility =
                if (isLoading == true) View.VISIBLE
                else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
