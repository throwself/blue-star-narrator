package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AddPlaceDialog(
    onDismiss: () -> Unit,
    onAddPlace: (String, Int, Int, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var acronym by remember { mutableStateOf("") }
    var industryHours by remember { mutableStateOf("") }
    var nsStr by remember { mutableStateOf("") }
    var ewStr by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Plot Industry Spot") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Establishment Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = acronym,
                    onValueChange = { acronym = it },
                    label = { Text("2-3 Letter Code (e.g. GSI, TOT)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = industryHours,
                    onValueChange = { industryHours = it },
                    label = { Text("Industry Hours (e.g. Mondays 11pm-1am)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = nsStr,
                    onValueChange = { nsStr = it },
                    label = { Text("N/S (+North / -South, e.g. 4914)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ewStr,
                    onValueChange = { ewStr = it },
                    label = { Text("E/W (+East / -West, e.g. -5400)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                val err = errorMessage
                if (err != null) {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Quick Presets:",
                    style = MaterialTheme.typography.labelMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            name = "Gale Street Inn"
                            acronym = "GSI"
                            industryHours = "Mondays 11:00 PM – 1:00 AM"
                            nsStr = "4914"
                            ewStr = "-5400"
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("GSI", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            name = "Timothy O'Toole's"
                            acronym = "TOT"
                            industryHours = "Sundays & Mondays 9:00 PM – Close"
                            nsStr = "622"
                            ewStr = "250"
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("TOT", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            name = "Scofflaw"
                            acronym = "SCO"
                            industryHours = "Wednesdays 10:00 PM – Close"
                            nsStr = "2000"
                            ewStr = "-3200"
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("SCO", fontSize = 11.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val nsVal = nsStr.toIntOrNull()
                    val ewVal = ewStr.toIntOrNull()
                    if (name.isBlank() || acronym.isBlank() || nsVal == null || ewVal == null) {
                        errorMessage = "Please enter name, acronym, and valid coordinates."
                    } else {
                        onAddPlace(name.trim(), nsVal, ewVal, acronym.trim().uppercase(), industryHours.ifBlank { "Industry Night: Check schedule" })
                        onDismiss()
                    }
                }
            ) {
                Text("Plot Pin")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
