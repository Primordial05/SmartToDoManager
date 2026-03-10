package com.example.caexam.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.firebase.auth.FirebaseAuth
import com.example.caexam.databinding.FragmentProfileBinding
import com.example.caexam.ui.auth.AuthViewModel
import com.example.caexam.ui.auth.LoginActivity
import com.example.caexam.ui.task.TaskViewModel
import com.example.caexam.ui.task.TaskViewModelFactory

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val taskViewModel: TaskViewModel by activityViewModels {
        TaskViewModelFactory(requireActivity().application)
    }

    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)
        setupUserInfo()
        observeViewModel()
        setupSignOut()
    }

    private fun setupUserInfo() {
        val user = FirebaseAuth.getInstance().currentUser
        val email = user?.email ?: "Unknown"
        binding.textUserEmail.text = email

        // Show first letter of email as avatar initial
        val initial = email.firstOrNull()?.uppercaseChar()?.toString() ?: "U"
        binding.textAvatarInitial.text = initial
    }

    private fun observeViewModel() {
        taskViewModel.totalTasks.observe(viewLifecycleOwner) {
            binding.textProfileTotal.text = it.toString()
        }

        taskViewModel.completedTasks.observe(viewLifecycleOwner) {
            binding.textProfileCompleted.text = it.toString()
        }

        taskViewModel.pendingTasks.observe(viewLifecycleOwner) {
            binding.textProfilePending.text = it.toString()
        }
    }

    private fun setupSignOut() {
        binding.buttonSignOutProfile.setOnClickListener {
            authViewModel.logout()
            startActivity(
                Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
