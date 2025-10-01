package com.example.myapplication.ui.formDetail

import android.R.attr.enabled
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myapplication.model.Attribute
import com.example.myapplication.model.AttributeType
import com.example.myapplication.model.Form
import com.example.myapplication.network.api.FormService
import com.example.myapplication.ui.openDataObjects.DataObjectDetailViewModel
import kotlinx.coroutines.launch
import kotlin.collections.find

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormDetailScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    formName: String,
    navigateBack: () -> Unit,
    vm: FormDetailViewModel = viewModel(factory = FormDetailViewModel.createFactory(formName))
) {
    val uiState by if (LocalInspectionMode.current) {
        vm.uiState.collectAsState()
    } else {
        vm.uiState.collectAsStateWithLifecycle()
    }

    val form = uiState.forms.find {it.name == formName}
    val scope = rememberCoroutineScope()
    val isLoading = form == null && uiState.forms.isEmpty()

    val isSaving by vm.isSaving.collectAsStateWithLifecycle()
    val saveSuccess by vm.saveSuccess.collectAsStateWithLifecycle()
    val saveError by vm.saveError.collectAsStateWithLifecycle()

    // State for attribute values
    var attributeValues by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    // Handle save success
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            navController.popBackStack()
            vm.resetSaveState()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(saveError) {
        saveError?.let {
            snackbarHostState.showSnackbar(it)
            vm.resetSaveState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(form?.name ?: "Formular") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Zurück")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            // Daten Speichern
                            vm.saveFormData(attributeValues)
                        },
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Check, "Speichern")
                        }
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

                val attributes = currentForm.attributeList ?: emptyList()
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

                    // Attribute als Eingabefelder - für alle attribute in der Attribut Liste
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
                            vm.saveFormData(attributeValues)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSaving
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
            AttributeType.STRING -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("${attribute.name} eingeben") },
                    supportingText = {
                        if (attribute.required) {
                            Text("Pflichtfeld")
                        }
                    },
                    singleLine = true
                )
            }
            AttributeType.INTEGER -> {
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
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        autoCorrect = false
                    )
                )
            }
            AttributeType.DOUBLE -> {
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
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        autoCorrect = false
                    )
                )
            }
            AttributeType.DATE -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("yyyy-mm-dd") },
                    supportingText = {
                        if (attribute.required) {
                            Text("Pflichtfeld")
                        }
                    },
                    singleLine = true
                )
            }
            AttributeType.REFERENCE -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("ReferenceID") },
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

