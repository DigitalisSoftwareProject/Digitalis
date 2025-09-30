package com.example.myapplication.ui.formFillout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.myapplication.network.api.FormService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormFilloutScreen(
    navController: NavHostController,
    formService: FormService
) {
    // ViewModel mit FormService erstellen
    val nameViewModel = remember { NameViewModel(formService) }

    val names by nameViewModel.names.collectAsState()
    val isLoading by nameViewModel.isLoading.collectAsState()
    val error by nameViewModel.error.collectAsState()

    var showSearchDialog by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }

    // Gefilterte Namen basierend auf Suchtext
    val filteredNames = remember(names, searchText) {
        if (searchText.isBlank()) {
            names
        } else {
            names.filter { name ->
                name.contains(searchText, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Error Message
        error?.let { errorMessage ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { nameViewModel.clearError() }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Fehler schließen",
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // Loading Indicator
        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Verfügbare Namen",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                if (searchText.isNotBlank()) {
                    Text(
                        text = "Suche: \"$searchText\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row {
                // Clear Search Button (nur wenn gesucht wird)
                if (searchText.isNotBlank()) {
                    IconButton(onClick = { searchText = "" }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Suche löschen"
                        )
                    }
                }

                // Search Button
                IconButton(onClick = { showSearchDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Namen suchen"
                    )
                }

                // Refresh Button
                IconButton(onClick = { nameViewModel.refreshNames() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Namen aktualisieren"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Namen Liste
        if (filteredNames.isEmpty()) {
            // Empty State
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (searchText.isNotBlank()) {
                            "Keine Namen gefunden für \"$searchText\""
                        } else {
                            "Keine Namen verfügbar"
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (searchText.isNotBlank()) {
                        Button(onClick = { searchText = "" }) {
                            Text("Suche zurücksetzen")
                        }
                    } else {
                        Button(onClick = { nameViewModel.refreshNames() }) {
                            Text("Laden")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredNames.withIndex().toList()) { (index, name) ->
                    NameCard(
                        name = name,
                        onNameClick = { selectedName ->
                            nameViewModel.selectName(selectedName)
                            // Navigate zum Detail-Screen mit formId
                            val formId = (index + 1).toLong()
                            navController.navigate("formDetail/$formId")
                        }
                    )
                }
            }
        }
    }

    // Search Dialog
    if (showSearchDialog) {
        AlertDialog(
            onDismissRequest = {
                showSearchDialog = false
            },
            title = { Text("Namen suchen") },
            text = {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Suchbegriff") },
                    placeholder = { Text("z.B. HundeReg") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(onClick = { searchText = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Löschen"
                                )
                            }
                        }
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSearchDialog = false
                    }
                ) {
                    Text("Suchen")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSearchDialog = false
                    }
                ) {
                    Text("Abbrechen")
                }
            }
        )
    }
}

@Composable
fun NameCard(
    name: String,
    onNameClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        onClick = { onNameClick(name) },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Tippen zum Auswählen",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Optional: Icon oder Badge
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = "+",
                    modifier = Modifier.padding(8.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}