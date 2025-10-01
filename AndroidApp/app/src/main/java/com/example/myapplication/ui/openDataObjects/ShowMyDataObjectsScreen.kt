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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myapplication.model.DataObject
import com.example.myapplication.ui.navigation.AppDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowMyDataObjectsScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    vm: ShowMyDataObjectsViewModel = viewModel(factory = ShowMyDataObjectsViewModel.Factory)
) {
    val uiState by if (LocalInspectionMode.current) vm.uiState.collectAsState()
    else vm.uiState.collectAsStateWithLifecycle()

    var search by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("Alle") }

    val allStatuses = remember(uiState.dataObjects) {
        val s = uiState.dataObjects.map { it.status?.toString() ?: "Unbekannt" }.distinct().sorted()
        listOf("Alle") + s
    }

    val filtered = remember(uiState.dataObjects, search, selectedStatus) {
        uiState.dataObjects
            .asSequence()
            .filter { obj ->
                val matchesSearch =
                    search.isBlank() ||
                            (obj.form?.name?.contains(search, ignoreCase = true) == true) ||
                            (obj.user?.username?.contains(search, ignoreCase = true) == true) ||
                            obj.objectID.toString().contains(search, ignoreCase = true)
                val matchesStatus =
                    selectedStatus == "Alle" || (obj.status?.toString() ?: "Unbekannt") == selectedStatus
                matchesSearch && matchesStatus
            }
            .toList()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Meine Datenobjekte", color = Color.White) },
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
        ShowMyDataObjectsContent(
            uiState = uiState,
            search = search,
            onSearchChange = { search = it },
            selectedStatus = selectedStatus,
            onStatusChange = { selectedStatus = it },
            statuses = allStatuses,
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
private fun ShowMyDataObjectsContent(
    uiState: ShowMyDataObjectsScreenUiState,
    search: String,
    onSearchChange: (String) -> Unit,
    selectedStatus: String,
    onStatusChange: (String) -> Unit,
    statuses: List<String>,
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
                .padding(start = 16.dp, end= 16.dp, top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeroHeader()
            OutlinedTextField(
                value = search,
                onValueChange = onSearchChange,
                label = { Text("Suchen (Formular, Nutzer, ID)") },
                placeholder = { Text("z. B. Hunde Meldeformular") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (statuses.size > 1) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    statuses.forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { onStatusChange(status) },
                            label = { Text(status) }
                        )
                    }
                }
            }
            if (uiState.dataObjects.isNotEmpty()) {
                val count = list.size
                Text(
                    text = if (search.isBlank() && selectedStatus == "Alle")
                        "Gesamt: ${uiState.dataObjects.size} Objekte"
                    else
                        "Gefiltert: $count ${if (count == 1) "Objekt" else "Objekte"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (list.isEmpty()) {
                EmptyState(
                    title = if (search.isBlank() && selectedStatus == "Alle")
                        "Keine eigenen Datenobjekte gefunden"
                    else
                        "Keine Treffer für aktuelle Filter",
                    showReset = search.isNotBlank() || selectedStatus != "Alle",
                    onReset = {
                        onSearchChange("")
                        onStatusChange("Alle")
                    }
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
                        MyDataObjectItem(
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
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Deine Datenobjekte",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Filtern, suchen und tippen, um Details zu öffnen.",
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
            OutlinedButton(onClick = onReset) { Text("Filter zurücksetzen") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyDataObjectItem(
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
                // Bin mir nicht sicher ob wir das brauchen (Mark)
                val statusText = dataObject.status?.toString() ?: ""
                if (statusText.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    AssistChip(
                        onClick = {},
                        label = { Text(statusText) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = chipContainerForStatus(statusText),
                            labelColor = chipLabelForStatus(statusText)
                        )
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


@Composable
private fun chipContainerForStatus(s: String): Color {
    val key = s.lowercase()
    return when {
        listOf("approved","done","completed","accepted").any { key.contains(it) } ->
            Color(0xFF2E7D32).copy(alpha = 0.14f)
        listOf("pending","open","in_review","processing").any { key.contains(it) } ->
            Color(0xFFF57F17).copy(alpha = 0.16f)
        listOf("rejected","declined","closed","error","failed").any { key.contains(it) } ->
            Color(0xFFB71C1C).copy(alpha = 0.14f)
        else ->
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
    }
}

@Composable
private fun chipLabelForStatus(s: String): Color {
    val key = s.lowercase()
    return when {
        listOf("approved","done","completed","accepted").any { key.contains(it) } -> Color(0xFF1B5E20)
        listOf("pending","open","in_review","processing").any { key.contains(it) } -> Color(0xFF7E5109)
        listOf("rejected","declined","closed","error","failed").any { key.contains(it) } -> Color(0xFF7F0000)
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }
}
