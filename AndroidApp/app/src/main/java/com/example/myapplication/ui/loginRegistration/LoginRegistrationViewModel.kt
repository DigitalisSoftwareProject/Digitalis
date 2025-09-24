package com.example.myapplication.ui.loginRegistration

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.UserRepository
import kotlinx.coroutines.launch

class LoginRegistrationViewModel(private val repository: UserRepository) : ViewModel() {
    val loginState = mutableStateOf<LoginState>(LoginState.Initial)

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            loginState.value = LoginState.Error
            return
        }

        viewModelScope.launch {
            loginState.value = LoginState.Loading
            try {
                val success = repository.login(username, password)
                loginState.value = if (success) LoginState.Success else LoginState.Error
            } catch (e: Exception) {
                loginState.value = LoginState.Error
            }
        }
    }

    fun logout() {
        repository.logout()
        loginState.value = LoginState.Initial
    }

    fun resetState() {
        loginState.value = LoginState.Initial
    }
}

// ViewModelFactory in the same file
class LoginViewModelFactory(
    private val repository: UserRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginRegistrationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginRegistrationViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}