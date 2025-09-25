package com.example.myapplication.ui.loginRegistration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions // Für die Tastatur-Einstellungen

import com.example.myapplication.ui.navigation.navigateTopLevel
import com.example.myapplication.ui.navigation.AppDestination

@Composable
fun LoginRegistrationScreen (
    navController: NavHostController,
    modifier : Modifier = Modifier
) {
    var login by remember { mutableStateOf("") }
    var passwort by remember { mutableStateOf("") }
    Column (
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Login/Registration")

        OutlinedTextField( //  TextField  zu Outlined geändert
            value = login,
            onValueChange = { newText -> login = newText },
            label = { Text("Name") }
        )

        // Das ist die Zeile, die das Passwort verbirgt:
        OutlinedTextField( //  TextField  zu Outlined geändert
            value = passwort,
            onValueChange = { newText -> passwort = newText },
            label = { Text("Passwort") },
            visualTransformation = PasswordVisualTransformation(), // Versteckt die Zeichen als Punkte
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password) // Optimiert die Tastatur
        )

        Button(
            onClick = {navController.navigateTopLevel(AppDestination.HomeDestination)},
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Login")
        }

    }
}