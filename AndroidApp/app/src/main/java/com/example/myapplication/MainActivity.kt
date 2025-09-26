package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.data.ConfigRepository
import com.example.myapplication.data.TokenManager
import com.example.myapplication.data.UserRepository
import com.example.myapplication.network.NetworkModule
import com.example.myapplication.ui.loginRegistration.LoginRegistrationViewModel
import com.example.myapplication.ui.loginRegistration.LoginViewModelFactory
import com.example.myapplication.ui.navigation.AppNavHost
import com.example.myapplication.ui.navigation.AppDestination
import com.example.myapplication.ui.navigation.navigateTopLevel
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private lateinit var tokenManager: TokenManager
    private lateinit var userRepo: UserRepository
    private lateinit var configRepository: ConfigRepository
    private lateinit var loginViewModel: LoginRegistrationViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupDependencies()

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AppNavHost(
                        navController = navController,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }
    }
    private fun setupDependencies() {
        configRepository = ConfigRepository(this)
        tokenManager = NetworkModule.provideTokenManager(this)
        val okHttpClient = NetworkModule.provideOkHttpClient(tokenManager)
        val retrofit = NetworkModule.provideRetrofit(okHttpClient)
        val authService = NetworkModule.provideAuthService(retrofit)
        val userRepository = UserRepository(authService, tokenManager)

        val factory = LoginViewModelFactory(userRepository, configRepository)
        loginViewModel = ViewModelProvider(this, factory)[LoginRegistrationViewModel::class.java]
    }
}