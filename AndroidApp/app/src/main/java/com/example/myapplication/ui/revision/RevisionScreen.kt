package com.example.myapplication.ui.revision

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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.myapplication.model.AttributeType
import com.example.myapplication.model.DataObjectAttribute
import com.example.myapplication.ui.navigation.AppDestination
import com.example.myapplication.ui.navigation.navigateTopLevel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevisionScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    oldDataObjectId: Long,
    navigateBack: () -> Unit,
    vm: RevisionViewModel = viewModel(factory = RevisionViewModel.createFactory(oldDataObjectId))
) {
    val uiState by if (LocalInspectionMode.current) {
        vm.uiState.collectAsState()
    } else {
        vm.uiState.collectAsStateWithLifecycle()
    }

    val oldDataObject = uiState.oldDataObject
    val isLoading = oldDataObject == null

    val isSaving by vm.isSaving.collectAsStateWithLifecycle()
    val saveSuccess by vm.saveSuccess.collectAsStateWithLifecycle()
    val saveError by vm.saveError.collectAsStateWithLifecycle()

    // Initialize attribute values from old data object
    var attributeValues by remember {
        mutableStateOf<Map<String, String>>(emptyMap())
    }

    // Update attribute values when oldDataObject changes
    LaunchedEffect(oldDataObject) {
        oldDataObject?.let { dataObj ->
            attributeValues = dataObj.objectAttributes.associate {
                it.name to it.attributevalue
            }
        }
    }

    // Handle save success
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            navController.popBackStack()
            vm.resetSaveState()
        }
    }

    // Show error snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(saveError) {
        saveError?.let {
            snackbarHostState.showSnackbar(it)
            vm.resetSaveState()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Revision erstellen") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateTopLevel(AppDestination.ShowMyDataObjectsDestination) }) {
                        Icon(Icons.Default.ArrowBack, "Zurück")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            vm.saveRevision(attributeValues)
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
            oldDataObject?.let { dataObject ->
                val attributes = dataObject.objectAttributes

                if (attributes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Dieses Objekt hat keine Attribute",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { navController.popBackStack() }) {
                                Text("Zurück")
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Info Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Revision erstellen",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Sie bearbeiten die Werte des Objekts #${dataObject.objectID}. " +
                                            "Eine neue Version wird erstellt.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Attribute als Eingabefelder
                        attributes.forEach { attribute ->
                            RevisionAttributeInputField(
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
                                vm.saveRevision(attributeValues);
                                navController.navigateTopLevel(AppDestination.ShowMyDataObjectsDestination)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isSaving
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Revision speichern")
                            }
                        }
                    }
                }
            } ?: run {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Datenobjekt nicht gefunden")
                }
            }
        }
    }
}

@Composable
fun RevisionAttributeInputField(
    attribute: DataObjectAttribute,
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
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Unterschiedliche Eingabefelder je nach ValueType
        when (attribute.attributeType) {
            AttributeType.STRING -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("${attribute.name} eingeben") },
                    label = { Text(attribute.name) }
                )
            }
            AttributeType.INTEGER -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.all { it.isDigit() || it == '-' }) {
                            onValueChange(newValue)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Zahl eingeben") },
                    label = { Text(attribute.name) }
                )
            }
            AttributeType.DOUBLE -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.matches(Regex("^-?\\d*\\.?\\d*$"))) {
                            onValueChange(newValue)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Dezimalzahl eingeben") },
                    label = { Text(attribute.name) }
                )
            }
            AttributeType.DATE -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("JJJJ.MM.TT") },
                    label = { Text(attribute.name) }
                )
            }
            AttributeType.REFERENCE -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("ReferenceId") },
                    label = { Text(attribute.name) }
                )
            }
        }
    }
}

