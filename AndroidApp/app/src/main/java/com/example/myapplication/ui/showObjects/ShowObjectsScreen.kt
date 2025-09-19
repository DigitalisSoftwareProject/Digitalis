package com.example.myapplication.ui.showObjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.myapplication.ui.navigation.AppDestination
import com.example.myapplication.ui.navigation.RootGraph
import com.example.myapplication.ui.navigation.navigateTopLevel
import com.example.myapplication.ui.showObjects.ShowObjectsScreen

@Composable
fun ShowObjectsScreen (
    navController: NavHostController,
    modifier: Modifier = Modifier) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Show Objects")
        Button(
            onClick = {navController.navigateTopLevel(AppDestination.ObjectDetailDestination)},
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Ein Objekt")
        }

        Button(
            onClick = {navController.navigateTopLevel(AppDestination.HomeDestination)},
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Back to Home")
        }
    }
}