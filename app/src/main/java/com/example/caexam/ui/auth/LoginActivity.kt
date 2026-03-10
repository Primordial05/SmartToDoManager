package com.example.caexam.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.activity.viewModels
import com.google.android.material.snackbar.Snackbar
import com.example.caexam.databinding.ActivityLoginBinding
import com.example.caexam.ui.base.BaseActivity
import com.example.caexam.ui.main.MainActivity

class LoginActivity : BaseActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if already logged in before inflating UI
        if (viewModel.isLoggedIn) {
            goToMain()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.buttonLogin.setOnClickListener {
            val email = binding.editEmail.text.toString().trim()
            val password = binding.editPassword.text.toString().trim()

            if (validateInputs(email, password)) {
                binding.buttonLogin.isEnabled = false
                viewModel.login(email, password)
            }
        }

        binding.textRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun validateInputs(email: String, password: String): Boolean {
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

        return isValid
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.loginResult.observe(this) { result ->
            binding.buttonLogin.isEnabled = true
            if (result.isSuccess) {
                goToMain()
            } else {
                val message = result.exceptionOrNull()?.message ?: "Login failed"
                Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
