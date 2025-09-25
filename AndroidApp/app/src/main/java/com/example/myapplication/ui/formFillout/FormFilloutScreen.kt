package com.example.myapplication.ui.formFillout

import android.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.myapplication.ui.navigation.AppDestination
import com.example.myapplication.ui.navigation.navigateTopLevel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormFilloutScreen (
    navController: NavHostController,
    modifier: Modifier = Modifier) {

    // 1. Definiert die Optionen für das Dropdown
    val dropdownOptions = listOf("Antrag","Hunde Anmelden", "Bikebrennen Anmelden", "Option 3", "...")

    // 2. Zustand fürs Dropdown-Menü (ob es geöffnet ist oder nicht)
    var isExpanded by remember { mutableStateOf(false) }

    // 3. Zustand für die ausgewählte Option
    var selectedOptionText by remember { mutableStateOf(dropdownOptions[0]) }

    // Zustand für die Hundedaten
    var dogNameTextFieldValue by remember { mutableStateOf("") }
    var dogAgeTextFieldValue by remember {mutableStateOf(value = "") }
    var dogWeightTextValue by remember {mutableStateOf(value = "")}
    var dogOwnerTextValue by remember { mutableStateOf(value = "") }

    // Zustand für die Bikebrennen dinger
    var bikeDateTextFieldValue by remember { mutableStateOf("") }
    var bikeCommunityTextFieldValue by remember {mutableStateOf(value = "")}
    var bikeResPersonTextFieldValue by remember { mutableStateOf("") }
    var bikeNumParticipantsTextFieldValue by remember { mutableStateOf("") }

    // Konstanten für die Optionen, die ein Textfeld einblenden sollen
    // Sollten wir irgendwie anders machen
    val DOG_OPTION = "Hunde Anmelden"
    val BIKE_OPTION = "Bikebrennen Anmelden"

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        ExposedDropdownMenuBox(
            expanded = isExpanded,
            onExpandedChange = { isExpanded = !isExpanded },
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {

            TextField(
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                readOnly = true,
                value = selectedOptionText,
                onValueChange = { /* Nichts tun */ },
                label = { Text("Wählen Sie ihr Anliegen") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
                colors = ExposedDropdownMenuDefaults.textFieldColors()
            )

            ExposedDropdownMenu(
                expanded = isExpanded,
                onDismissRequest = { isExpanded = false }
            ) {
                dropdownOptions.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption) },
                        onClick = {
                            selectedOptionText = selectionOption // Auswahl aktualisieren
                            isExpanded = false // Menü schließen
                        },

                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }


        Spacer(modifier = Modifier.height(16.dp))

        if (selectedOptionText == DOG_OPTION) {
            // Anzeige für "Hunde Anmelden"
            TextField(
                value = dogNameTextFieldValue,
                onValueChange = { dogNameTextFieldValue = it },
                label = { Text("Name des Hundes") },
                placeholder = { Text("Lucy") },
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            TextField(
                value = dogAgeTextFieldValue,
                onValueChange = { dogAgeTextFieldValue = it },
                label = { Text("Alter des Hundes") },
                placeholder = { Text("3 Jahre") },
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            TextField(
                value = dogWeightTextValue,
                onValueChange = { dogWeightTextValue = it },
                label = { Text("Gewicht des Hundes") },
                placeholder = { Text("Angabe in kg") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(0.8f)
            )


            TextField(
                value = dogOwnerTextValue,
                onValueChange = { dogOwnerTextValue = it },
                label = { Text("Name des Halters") },
                placeholder = { Text("Max Mustermann") },
                modifier = Modifier.fillMaxWidth(0.8f)
            )


        } else if (selectedOptionText == BIKE_OPTION) {
            // Anzeige für "Bikebrennen Anmelden" (Datum)
            TextField(
                value = bikeDateTextFieldValue,
                onValueChange = { bikeDateTextFieldValue = it },
                label = { Text("Branddatum (TT.MM.JJJJ)") },
                //placeholder am Tag des nächstmöglichen Bikebrennens
                placeholder = { Text("21.02.2026") },
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            TextField(
                value = bikeCommunityTextFieldValue,
                onValueChange = { bikeCommunityTextFieldValue = it },
                label = { Text("Ort des Bikebrennens") },
                placeholder = { Text("Gemeinde") },
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            TextField(
                value = bikeResPersonTextFieldValue,
                onValueChange = { bikeResPersonTextFieldValue = it },
                label = { Text("Verantworliche Person") },
                placeholder = { Text("Vor- und Nachname") },
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            TextField(
                value = bikeNumParticipantsTextFieldValue,
                onValueChange = { bikeNumParticipantsTextFieldValue = it},
                label = { Text("Anzahl der Teilnehmer") },
                placeholder = { Text("Z.b 15 Personen") },
                modifier = Modifier.fillMaxWidth(0.8f)
            )
        }
        // Bei weiteren Optionen einfach ein 'else if' hinzu.

        // Speichern-Button mit Abfrage aller Werte
        Button(
            onClick = {
                println("Ausgewählte Option: $selectedOptionText")

                // Abfrage der spezifischen Werte
                if (selectedOptionText == DOG_OPTION) {
                    println("Eingegebener Hundename: $dogNameTextFieldValue")
                } else if (selectedOptionText == BIKE_OPTION) {
                    println("Eingegebenes Datum: $bikeDateTextFieldValue")
                }

                navController.navigateTopLevel(AppDestination.HomeDestination)
            } ,
            modifier = Modifier.padding(top = 32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Speichern"
            )
            Text(" Speichern")
        }
    }
}