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
import com.example.myapplication.data.TokenManager
import com.example.myapplication.data.UserRepository
import com.example.myapplication.model.Attribute
import com.example.myapplication.model.Form
import com.example.myapplication.model.ValueType
import com.example.myapplication.network.NetworkModule
import com.example.myapplication.network.api.FormService
import com.example.myapplication.ui.loginRegistration.LoginRegistrationViewModel
import com.example.myapplication.ui.loginRegistration.LoginViewModelFactory
import com.example.myapplication.ui.navigation.AppNavHost
import com.example.myapplication.ui.navigation.AppDestination
import com.example.myapplication.ui.navigation.navigateTopLevel
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private lateinit var tokenManager: TokenManager
    private lateinit var userRepo: UserRepository
    private lateinit var loginViewModel: LoginRegistrationViewModel
    private lateinit var formService: FormService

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
                        loginViewModel = loginViewModel,
                        formService = formService
                    )
                }
            }
        }
    }

    private fun setupDependencies() {
        tokenManager = NetworkModule.provideTokenmanager(this)
        val okHttpClient = NetworkModule.provideOkHttpClient(tokenManager)
        val retrofit = NetworkModule.provideRetrofit(okHttpClient)

        val authService = NetworkModule.provideAuthService(retrofit)

        // NUR Fake, kein NetworkModule.provideFormService
        // Keine Ahnung warum aber es haben alle meldeformulare im Moment nur getFormId als übergabe
        formService = object : FormService {
            override suspend fun getAllForms(): List<Form> {
                return listOf(
                    Form(
                        formId = 1,
                        formName = "Hunde Registrierung",
                        description = "Formular zur Registrierung eines Hundes",
                        attributeList = listOf(
                            Attribute(name = "Hundename", value = ValueType.StringValue(""), required = true),
                            Attribute(name = "Alter", value = ValueType.IntValue(0), required = true),
                            Attribute(name = "Rasse", value = ValueType.StringValue(""), required = false)
                        )
                    ),
                    Form(
                        formId = 2,
                        formName = "Bike Brennen",
                        description = "Formular für ein Bikebrennen",
                        attributeList = listOf(
                            Attribute(name = "Ort", value = ValueType.StringValue(""), required = true),
                            Attribute(name = "Person", value = ValueType.StringValue(""), required = true),
                            Attribute(name = "Gemeinde", value = ValueType.StringValue(""), required = false),
                            Attribute(name = "Postleitzahl", value = ValueType.DoubleValue(0.0), required = false)
                        )
                    )
                )
            }

            override suspend fun getFormById(id: Long): Form {
                return Form(
                    formId = id,
                    formName = "Hunde AnmeldeFormular",
                    description = "Registrieren Sie ihren Hund",
                    attributeList = listOf(
                        Attribute(name = "Hundename", value = ValueType.StringValue(""), required = true),
                        Attribute(name = "Alter", value = ValueType.IntValue(0), required = true),
                        Attribute(name = "Postleitzahl", value = ValueType.DoubleValue(0.0), required = false)
                    )

                )
            }
        }

        val userRepository = UserRepository(authService, tokenManager)
        val factory = LoginViewModelFactory(userRepository)
        loginViewModel = ViewModelProvider(this, factory)[LoginRegistrationViewModel::class.java]
    }
}