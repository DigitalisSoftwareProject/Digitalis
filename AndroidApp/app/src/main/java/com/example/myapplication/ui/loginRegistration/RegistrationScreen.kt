package com.example.myapplication.ui.loginRegistration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.myapplication.ui.navigation.navigateTopLevel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.sp

import com.example.myapplication.ui.navigation.AppDestination

@Composable
fun RegistrationScreen(
    navController: NavHostController,
    viewModel: RegistrationViewModel,
    modifier: Modifier = Modifier
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var firstname by remember { mutableStateOf("") }
    var lastname by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var birthdate by remember { mutableStateOf("") }
    var baseUrl by remember { mutableStateOf(viewModel.getCurrenetBaseURl()) }

    // Observe the login state
    val registrationState by viewModel.registrationState

    // Handle navigation when login is successful
    LaunchedEffect(registrationState) {
        when (registrationState) {
            is RegistrationState.Success -> {
                // Navigate to home screen after successful login
                navController.navigateTopLevel(AppDestination.HomeDestination)
                // Reset the state to prevent re-navigation
                viewModel.resetState()
            }
            else -> {
                // Do nothing for other states
            }
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Login/Registration")

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Name") },
                enabled = registrationState !is RegistrationState.Loading
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Passwort") },
                enabled = registrationState !is RegistrationState.Loading,
                visualTransformation = PasswordVisualTransformation(), // Versteckt die Zeichen als Punkte
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password) // Optimiert die Tastatur
            )

            OutlinedTextField(
                value = firstname,
                onValueChange = { firstname = it },
                label = { Text("firstname") },
                enabled = registrationState !is RegistrationState.Loading,
            )

            OutlinedTextField(
                value = lastname,
                onValueChange = { lastname = it },
                label = { Text("lastname") },
                enabled = registrationState !is RegistrationState.Loading,
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("address") },
                enabled = registrationState !is RegistrationState.Loading,
            )

            OutlinedTextField(
                value = birthdate,
                onValueChange = { birthdate = it },
                label = { Text("birthdate") },
                placeholder = { Text("yyyy-mm-dd") },
                enabled = registrationState !is RegistrationState.Loading,
            )

            Button(
                onClick = { viewModel.register(username, password, firstname, lastname, address, birthdate) },
                modifier = Modifier.padding(16.dp),
                enabled = registrationState !is RegistrationState.Loading && baseUrl.isNotBlank()
            ) {
                if (registrationState is RegistrationState.Loading) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Text("Register")
                }
            }

            // Show error message if login failed
            if (registrationState is RegistrationState.Error) {
                Text(
                    text = "Registration failed. Please try again.",
                    color = Color.Red,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            Button(
                onClick = { navController.navigate(AppDestination.LoginDestination.route) },
                modifier = Modifier.padding(16.dp),
                enabled = registrationState !is RegistrationState.Loading
            ) {
                Text("Back to Login")
            }

        }

        OutlinedTextField(
            value = baseUrl,
            onValueChange = {
                baseUrl = it
                viewModel.updateBaseUrl(it)
            },
            label = {
                Text(text ="Base URL",
                    style = TextStyle(
                        color = Color.Gray,
                        fontSize = 10.sp,
                    )
                )
            },
            enabled = registrationState !is RegistrationState.Loading,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 8.dp),
            textStyle = TextStyle(
                fontSize = 10.sp,
                color = Color.Gray
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Gray,
                unfocusedTextColor = Color.Gray,
                focusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f),
                focusedLabelColor = Color.Gray,
                unfocusedLabelColor = Color.Gray.copy(alpha = 0.7f)
            )
        )
    }
}