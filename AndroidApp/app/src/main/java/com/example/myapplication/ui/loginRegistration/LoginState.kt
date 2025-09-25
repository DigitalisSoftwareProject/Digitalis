package com.example.myapplication.ui.loginRegistration

sealed class LoginState {
    object Initial : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    object Error : LoginState()
}