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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myapplication.model.Form
import com.example.myapplication.ui.formFillout.FormFilloutViewModel.FormFilloutViewModel
import com.example.myapplication.ui.navigation.AppDestination
import com.example.myapplication.ui.openDataObjects.ShowDataObjectsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormFilloutScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    vm: FormFilloutViewModel = viewModel(factory = FormFilloutViewModel.Factory)
) {
    val uiState by if (LocalInspectionMode.current) {
        vm.uiState.collectAsState()
    } else {
        vm.uiState.collectAsStateWithLifecycle()
    }

    val forms = uiState.forms
    var showSearchDialog by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }

    // Gefilterte Forms basierend auf Suchtext
    val filteredForms = remember(forms, searchText) {
        if (searchText.isBlank()) {
            forms
        } else {
            forms.filter { form ->
                form.name.contains(searchText, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Verfügbare Formulare",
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
                        contentDescription = "Form suchen"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Form Liste
        if (filteredForms.isEmpty()) {
            // Empty State
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (searchText.isNotBlank()) {
                            "Keine Forms gefunden für \"$searchText\""
                        } else {
                            "Keine Forms verfügbar"
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (searchText.isNotBlank()) {
                        Button(onClick = { searchText = "" }) {
                            Text("Suche zurücksetzen")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredForms) { form ->
                    FormCard(
                        form = form,
                        onFormClick = { clickedForm ->
                            navController.navigate(AppDestination.FormDetailDestination.createRoute(clickedForm.name))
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
                    placeholder = { Text("z.B. Hunde Meldeformualr") },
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
fun FormCard(
    form: Form,
    onFormClick: (Form) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        onClick = { onFormClick(form) },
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
                    text = form.name,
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