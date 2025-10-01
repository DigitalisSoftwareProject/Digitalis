package com.example.myapplication.ui.openDataObjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.myapplication.R
import com.example.myapplication.model.DataObject
import com.example.myapplication.model.DataObjectAttribute
import com.example.myapplication.ui.navigation.AppDestination
import com.example.myapplication.ui.navigation.navigateTopLevel

@Composable
fun DataObjectDetailScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    dataObjectId: Long,
    navigateBack: () -> Unit,
    vm: DataObjectDetailViewModel = viewModel(factory = DataObjectDetailViewModel.createFactory(dataObjectId))
) {
    val uiState by if (LocalInspectionMode.current) {
        vm.uiState.collectAsState()
    } else {
        vm.uiState.collectAsStateWithLifecycle()
    }

    //get the currently needed DataObject
    val dataObject = uiState.dataObjects.find { it.objectID == dataObjectId }

    //check if the Object Exists
    if (dataObject != null) {
        DataObjectDetailContent(
            navController = navController,
            dataObject = dataObject,
            navigateBack = navigateBack,
            username = vm.getCurrentUsername(),
            modifier = modifier
        )
    } else {
        //does not exist
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "DataObject not found")
            Button(onClick = navigateBack) {
                Text(text = "Go back")
            }
            Text (text = "ID: $dataObjectId")
        }
    }
}

@Composable
private fun DataObjectDetailContent(
    navController: NavHostController,
    dataObject: DataObject,
    username: String,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
    ) {
        // Header Card
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = dataObject.form?.name ?: "No Form",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "User: ${dataObject.user?.username ?: "No User"}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "ID: ${dataObject.objectID}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Values Section
        if (dataObject.objectAttributes.isEmpty()) {
            Text(
                text = stringResource(R.string.dataObject_empty_message),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth().padding(32.dp)
            )
        } else {
            Text(
                text = "Values:",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(dataObject.objectAttributes) { value ->
                    ValueItem(
                        valueItem = value,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        //Edit Button if Its your DataObject
        if(dataObject.user?.username ?: "noUser" == username) {
            Button(
                onClick = {
                    val route = AppDestination.RevisionDestination.createRoute(dataObject.objectID)
                    navController.navigateTopLevel(route)
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Edit")
            }
        }

        // Back Button
        Button(
            onClick = navigateBack,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp)
        ) {
            Text("Back to List")
        }
    }
}

@Composable
private fun ValueItem(
    valueItem: DataObjectAttribute,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = valueItem.attributevalue,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = valueItem.attributevalue.toString(),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
    }
}
