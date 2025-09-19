package com.example.myapplication.ui.formFillout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.myapplication.ui.navigation.AppDestination
import com.example.myapplication.ui.navigation.navigateTopLevel

@Composable
fun FormFilloutScreen (
    navController: NavHostController,
    modifier: Modifier = Modifier) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Button(
            onClick = {navController.navigateTopLevel(AppDestination.HomeDestination)},
            modifier = Modifier.padding(16.dp)
        ) {
            Text("back")
        }

        Text("Form Fillout")

        Button(
            onClick = {navController.navigateTopLevel(AppDestination.HomeDestination)} ,
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Save"
            )
        }
    }
}