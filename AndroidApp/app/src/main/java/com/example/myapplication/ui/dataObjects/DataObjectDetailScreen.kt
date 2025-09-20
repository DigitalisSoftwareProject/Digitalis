package com.example.myapplication.ui.dataObjects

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
import androidx.navigation.NavHostController // Import NavHostController
import com.example.myapplication.ui.navigation.AppDestination
import com.example.myapplication.ui.navigation.navigateTopLevel

@Composable
fun DataObjectDetailScreen (
    navController: NavHostController,
    modifier: Modifier = Modifier
)
{
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Ein DataObjekt angezeigt")

        Button(
            onClick = {navController.navigateTopLevel(AppDestination.ShowDataObjectsDestination)},
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Back to list")
        }
    }
}