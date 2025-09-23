package com.example.myapplication.ui.loginRegistration

import android.R.attr.text
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import com.example.myapplication.ui.navigation.navigateTopLevel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import com.example.myapplication.ui.home.HomeScreen
import com.example.myapplication.ui.navigation.AppDestination

@Composable
fun LoginRegistrationScreen (
    navController: NavHostController,
    viewModel: LoginRegistrationViewModel,
    modifier : Modifier = Modifier
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column (
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Login/Registration")

        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Name") }
        )

        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Passwort") }
        )

        Button(
            onClick = {viewModel.login(username, password)},
            modifier = Modifier.padding(16.dp)

        ) {
            Text("Login")
        }

    }
}