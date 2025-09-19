package com.example.myapplication.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController // Import NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.navigation.AppDestination
import com.example.myapplication.ui.navigation.navigateTopLevel

@Composable
fun HomeScreen (
    navController: NavHostController,
    modifier: Modifier = Modifier) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Text("HomePage")

        Button(
            onClick = {
                navController.navigateTopLevel(AppDestination.ShowObjectsDestination)
            },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Show Objects")
        }
    }
}