package com.example.myapplication.ui.openDataObjects

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myapplication.R
import com.example.myapplication.model.DataObject
import com.example.myapplication.ui.navigation.AppDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDataObjectsScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    vm: ShowDataObjectsViewModel = viewModel(factory = ShowDataObjectsViewModel.Factory)
) {
    val uiState by if (LocalInspectionMode.current) vm.uiState.collectAsState()
    else vm.uiState.collectAsStateWithLifecycle()

    var searchText by remember { mutableStateOf("") }

    val filtered = remember(uiState.dataObjects, searchText) {
        if (searchText.isBlank()) uiState.dataObjects
        else uiState.dataObjects.filter { d ->
            (d.form?.name ?: "").contains(searchText, ignoreCase = true) ||
                    (d.user?.username ?: "").contains(searchText, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Datenobjekte", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Zurück", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: vm.refresh()? */ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Aktualisieren", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF2C4068),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* TODO: vm.refresh()? */ }) {
                Icon(Icons.Default.Refresh, contentDescription = "Aktualisieren")
            }
        }
    ) { innerPadding ->
        ShowDataObjectsContent(
            uiState = uiState,
            searchText = searchText,
            onSearchChange = { searchText = it },
            list = filtered,
            onDataObjectClick = { id ->
                navController.navigate(AppDestination.DataObjectDetailDestination.createRoute(id))
            },
            onRefresh = { /* TODO: vm.refresh()? */ },
            modifier = modifier.padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShowDataObjectsContent(
    uiState: ShowDataObjectsScreenUiState,
    searchText: String,
    onSearchChange: (String) -> Unit,
    list: List<DataObject>,
    onDataObjectClick: (Long) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    PullToRefreshBox(
        isRefreshing = uiState.isSyncing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top= 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeroHeader()
            OutlinedTextField(
                value = searchText,
                onValueChange = onSearchChange,
                label = { Text("Suchen (Name oder Nutzer)") },
                placeholder = { Text("z. B. Hunde Meldeformular") },
                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (uiState.dataObjects.isNotEmpty()) {
                val count = list.size
                Text(
                    text = if (searchText.isBlank())
                        "Verfügbar: ${uiState.dataObjects.size} Objekte"
                    else
                        "Gefunden: $count ${if (count == 1) "Objekt" else "Objekte"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (list.isEmpty()) {
                EmptyState(
                    title = if (searchText.isBlank())
                        stringResource(R.string.dataObjects_empty_message)
                    else
                        "Keine Treffer für „$searchText“",
                    showReset = searchText.isNotBlank(),
                    onReset = { onSearchChange("") }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(
                        items = list,
                        key = { it.objectID }
                    ) { item ->
                        DataObjectItem(
                            dataObject = item,
                            onClick = { onDataObjectClick(item.objectID) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}



@Composable
private fun HeroHeader() {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color(0xFF2C4068)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.06f), Color.Transparent)
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Alle Datenobjekte",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Suche oben oder tippe ein Objekt an, um Details zu sehen.",
                    color = Color.White.copy(alpha = 0.95f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun EmptyState(
    title: String,
    showReset: Boolean,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🗂️", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        if (showReset) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onReset) { Text("Suche zurücksetzen") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DataObjectItem(
    dataObject: DataObject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dataObject.form?.name ?: "Ohne Formular",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = dataObject.user?.username ?: "No User",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
