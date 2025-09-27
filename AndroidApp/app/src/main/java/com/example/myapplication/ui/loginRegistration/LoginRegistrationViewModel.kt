package com.example.myapplication.ui.loginRegistration

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.ConfigRepository
import com.example.myapplication.data.UserRepository
import com.example.myapplication.network.NetworkModule
import kotlinx.coroutines.launch

class LoginRegistrationViewModel(
    private val repository: UserRepository,
    private val configRepository: ConfigRepository
) : ViewModel() {
    val loginState = mutableStateOf<LoginState>(LoginState.Initial)

    //function to login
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

    fun register(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            loginState.value = LoginState.Error
            return
        }

        viewModelScope.launch {
            loginState.value = LoginState.Loading
            try {
                val success = repository.register(username, password)
                loginState.value = if (success) LoginState.Success else LoginState.Error
            } catch (e: Exception) {
                loginState.value = LoginState.Error
            }
        }

    }

    //function to logout (not used currently)
    fun logout() {
        repository.logout()
        loginState.value = LoginState.Initial
    }

    fun resetState() {
        loginState.value = LoginState.Initial
    }

    //functio to update the BaseUrl
    fun updateBaseUrl(newBaseUrl: String) {
        //if the new Url is not empty
        if (newBaseUrl.isNotBlank()) {
            //set new Url
            NetworkModule.updateBaseUrl(newBaseUrl)
        }
    }

    //get the current BaseUrl (for displaying etc.)
    fun getCurrenetBaseURl(): String {
        return configRepository.getBaseUrl()
    }
}

// ViewModelFactory in the same file
class LoginViewModelFactory(
    private val repository: UserRepository,
    private val configRepository: ConfigRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginRegistrationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginRegistrationViewModel(repository, configRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}