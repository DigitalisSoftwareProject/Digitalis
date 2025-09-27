package com.example.myapplication.ui.myDataObjects

import androidx.compose.foundation.lazy.items
import com.example.myapplication.ui.openDataObjects.ShowDataObjectsScreenUiState
import com.example.myapplication.ui.openDataObjects.ShowDataObjectsViewModel
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import com.example.myapplication.R
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myapplication.model.DataObject
import com.example.myapplication.ui.navigation.AppDestination

import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowMyDataObjectsScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    vm: ShowMyDataObjectsViewModel = viewModel(factory = ShowMyDataObjectsViewModel.Factory)
) {
    //synchronize dataObjects on start
    LaunchedEffect(Unit) {
        vm.synchronizeDataObjects()
    }

    val uiState by if (LocalInspectionMode.current) {
        vm.uiState.collectAsState()
    } else {
        vm.uiState.collectAsStateWithLifecycle()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {vm.synchronizeDataObjects()}) {
                Icon(Icons.Default.Refresh, null)
            }
        }
    ) { innerPadding ->
        ShowMyDataObjectsContent(
            uiState,
            onDataObjectClick = { id -> navController.navigate(AppDestination.DataObjectDetailDestination.createRoute(id))},
            onRefresh = {vm.synchronizeDataObjects()},
            modifier = modifier.padding(innerPadding)

        )
    }
}

@Composable
fun ShowMyDataObjectsContent(
    uiState: ShowMyDataObjectsScreenUiState,
    onDataObjectClick: (Long) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    ShowMyDataObjectsBody(
        uiState = uiState,
        onDataObjectClick = onDataObjectClick,
        onRefresh = onRefresh,
        modifier = modifier
    )
}

@Composable
private fun ShowMyDataObjectsBody(
    uiState: ShowMyDataObjectsScreenUiState,
    onDataObjectClick: (Long) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        if (uiState.dataObjects.isEmpty()) {
            Text(
                text = stringResource(R.string.dataObjects_empty_message),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(contentPadding)
            )
        } else {
            MyDataObjectList(
                uiState = uiState,
                onDataObjectClick = { id -> onDataObjectClick(id)},
                onRefresh = onRefresh,
                contentPadding = contentPadding,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_small))
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyDataObjectList(
    uiState: ShowMyDataObjectsScreenUiState,
    onDataObjectClick: (Long) -> Unit,
    onRefresh: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    PullToRefreshBox(
        isRefreshing = uiState.isSyncing,
        onRefresh = onRefresh,
        modifier = modifier
    ) {
        LazyColumn(
            modifier = modifier,
            contentPadding = contentPadding
        ) {
            items(uiState.dataObjects, {it.dataObjectId}) {item ->
                MyDataObjectItem(
                    dataObject = item,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_small)),
                    onClick = {onDataObjectClick(item.dataObjectId)}
                )
            }
        }
    }
}

@Composable
private fun MyDataObjectItem(
    dataObject: DataObject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
        ) {
            Row (
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = dataObject.form.formName,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = dataObject.userName,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = dataObject.state,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
