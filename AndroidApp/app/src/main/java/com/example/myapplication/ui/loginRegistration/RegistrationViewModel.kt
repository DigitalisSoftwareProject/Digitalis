package com.example.myapplication.ui.loginRegistration

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.ConfigRepository
import com.example.myapplication.data.UserRepository
import com.example.myapplication.network.NetworkModule
import kotlinx.coroutines.launch

class RegistrationViewModel(
    private val repository: UserRepository,
    private val configRepository: ConfigRepository
) : ViewModel() {
    val registrationState = mutableStateOf<RegistrationState>(RegistrationState.Initial)


    //function to register
    fun register(username: String, password: String, firstname: String, lastname: String, address: String, birthdate: String) {
        if (username.isBlank() || password.isBlank()) {
            registrationState.value = RegistrationState.Error
            return
        }

        viewModelScope.launch {
            registrationState.value = RegistrationState.Loading
            try {
                val success = repository.register(username, password, firstname, lastname, address, birthdate)
                registrationState.value = if (success) RegistrationState.Success else RegistrationState.Error
            } catch (e: Exception) {
                registrationState.value = RegistrationState.Error
            }
        }

    }

    fun resetState() {
        registrationState.value = RegistrationState.Initial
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

// Registration state sealed class
sealed class RegistrationState {
    object Initial : RegistrationState()
    object Loading : RegistrationState()
    object Success : RegistrationState()
    object Error: RegistrationState()
}

// ViewModelFactory in the same file
class RegistrationViewModelFactory(
    private val repository: UserRepository,
    private val configRepository: ConfigRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RegistrationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RegistrationViewModel(repository, configRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}