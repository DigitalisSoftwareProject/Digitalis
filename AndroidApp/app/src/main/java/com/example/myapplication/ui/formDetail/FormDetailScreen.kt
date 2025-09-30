package com.example.myapplication.ui.formDetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.myapplication.model.Attribute
import com.example.myapplication.model.Form
import com.example.myapplication.model.ValueType
import com.example.myapplication.network.api.FormService
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormDetailScreen(
    navController: NavHostController,
    formService: FormService,
    formId: Long
) {
    var form by remember { mutableStateOf<Form?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var attributeValues by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    val scope = rememberCoroutineScope()

    // Lade das Formular
    LaunchedEffect(formId) {
        isLoading = true
        try {
            form = formService.getFormById(formId)
            // Initialisiere leere Werte für alle Attribute
            form?.let { f ->
                attributeValues = f.attributeList.associate { it.name to "" }
            }
        } catch (e: Exception) {
            // Fehlerbehandlung
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(form?.formName ?: "Formular") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Zurück")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            // Hier kannst du die Daten speichern
                            scope.launch {
                                // TODO: Speichere attributeValues
                            }
                        }
                    ) {
                        Icon(Icons.Default.Check, "Speichern")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            form?.let { currentForm ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Beschreibung
                    Text(
                        text = currentForm.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Attribute als Eingabefelder
                    currentForm.attributeList.forEach { attribute ->
                        AttributeInputField(
                            attribute = attribute,
                            value = attributeValues[attribute.name] ?: "",
                            onValueChange = { newValue ->
                                attributeValues = attributeValues + (attribute.name to newValue)
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Speichern Button
                    Button(
                        onClick = {
                            scope.launch {
                                // TODO: Speichere die Daten
                                // Zeige Erfolg und navigiere zurück
                                navController.popBackStack()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Formular absenden")
                    }
                }
            } ?: run {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Formular nicht gefunden")
                }
            }
        }
    }
}

@Composable
fun AttributeInputField(
    attribute: Attribute,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = attribute.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            if (attribute.required) {
                Text(
                    text = " *",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Unterschiedliche Eingabefelder je nach ValueType
        when (attribute.type) {
            is ValueType.StringValue -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("${attribute.name} eingeben") },
                    supportingText = {
                        if (attribute.required) {
                            Text("Pflichtfeld")
                        }
                    }
                )
            }
            is ValueType.IntValue -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = { newValue ->
                        // Nur Zahlen erlauben
                        if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                            onValueChange(newValue)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Zahl eingeben") },
                    supportingText = {
                        if (attribute.required) {
                            Text("Pflichtfeld")
                        }
                    }
                )
            }
            is ValueType.DoubleValue -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = { newValue ->
                        // Zahlen und ein Punkt erlauben
                        if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                            onValueChange(newValue)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Dezimalzahl eingeben") },
                    supportingText = {
                        if (attribute.required) {
                            Text("Pflichtfeld")
                        }
                    }
                )
            }
            else -> {
                // Fallback für andere ValueTypes
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("${attribute.name} eingeben") },
                    supportingText = {
                        if (attribute.required) {
                            Text("Pflichtfeld")
                        }
                    }
                )
            }
        }
    }
}

