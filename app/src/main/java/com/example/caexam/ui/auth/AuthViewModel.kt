package com.example.caexam.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caexam.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _loginResult = MutableLiveData<Result<Unit>>()
    val loginResult: LiveData<Result<Unit>> = _loginResult

    private val _registerResult = MutableLiveData<Result<Unit>>()
    val registerResult: LiveData<Result<Unit>> = _registerResult

    val isLoggedIn: Boolean
        get() = repository.isLoggedIn

    fun login(email: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.login(email, password)
            _isLoading.postValue(false)
            if (result.isSuccess) {
                _loginResult.postValue(Result.success(Unit))
            } else {
                _loginResult.postValue(
                    Result.failure(
                        result.exceptionOrNull()
                            ?: Exception("Login failed")
                    )
                )
            }
        }
    }

    fun register(email: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.register(email, password)
            _isLoading.postValue(false)
            if (result.isSuccess) {
                _registerResult.postValue(Result.success(Unit))
            } else {
                _registerResult.postValue(
                    Result.failure(
                        result.exceptionOrNull()
                            ?: Exception("Registration failed")
                    )
                )
            }
        }
    }

    fun logout() {
        repository.logout()
    }
}
