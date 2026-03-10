package com.example.caexam.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.activity.viewModels
import com.google.android.material.snackbar.Snackbar
import com.example.caexam.databinding.ActivityRegisterBinding
import com.example.caexam.ui.base.BaseActivity
import com.example.caexam.ui.main.MainActivity

class RegisterActivity : BaseActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.buttonRegister.setOnClickListener {
            val email = binding.editEmail.text.toString().trim()
            val password = binding.editPassword.text.toString().trim()
            val confirm = binding.editConfirmPassword.text.toString().trim()

            if (validateInputs(email, password, confirm)) {
                binding.buttonRegister.isEnabled = false
                viewModel.register(email, password)
            }
        }

        binding.textLogin.setOnClickListener {
            finish()
        }
    }

    private fun validateInputs(
        email: String,
        password: String,
        confirm: String
    ): Boolean {
        var isValid = true

        if (email.isEmpty()) {
            binding.layoutEmail.error = "Email is required"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.layoutEmail.error = "Enter a valid email address"
            isValid = false
        } else {
            binding.layoutEmail.error = null
        }

        if (password.isEmpty()) {
            binding.layoutPassword.error = "Password is required"
            isValid = false
        } else if (password.length < 6) {
            binding.layoutPassword.error = "Password must be at least 6 characters"
            isValid = false
        } else {
            binding.layoutPassword.error = null
        }

        if (confirm.isEmpty()) {
            binding.layoutConfirmPassword.error = "Please confirm your password"
            isValid = false
        } else if (confirm != password) {
            binding.layoutConfirmPassword.error = "Passwords do not match"
            isValid = false
        } else {
            binding.layoutConfirmPassword.error = null
        }

        return isValid
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.registerResult.observe(this) { result ->
            binding.buttonRegister.isEnabled = true
            if (result.isSuccess) {
                Snackbar.make(
                    binding.root,
                    "Account created successfully!",
                    Snackbar.LENGTH_SHORT
                ).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                val message = result.exceptionOrNull()?.message ?: "Registration failed"
                Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
            }
        }
    }
}
