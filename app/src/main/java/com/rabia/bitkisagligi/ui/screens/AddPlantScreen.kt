package com.rabia.bitkisagligi.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Sulama aralığı seçenekleri (dakika). 1 dakika sunum/demo içindir. */
private val intervalOptions = listOf(
    1 to "1 dk (demo)",
    1440 to "1 gün",
    2880 to "2 gün",
    4320 to "3 gün",
    10080 to "7 gün"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddPlantScreen(
    onSave: (name: String, species: String, intervalMinutes: Int) -> Unit,
    onBack: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var species by rememberSaveable { mutableStateOf("") }
    var interval by rememberSaveable { mutableIntStateOf(2880) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Yeni bitki") },
                navigationIcon = { TextButton(onClick = onBack) { Text("← Geri") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Bitki adı (ör. Salondaki erik)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = species,
                onValueChange = { species = it },
                label = { Text("Tür (ör. Erik, Domates)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Sulama sıklığı", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                intervalOptions.forEach { (minutes, title) ->
                    FilterChip(
                        selected = interval == minutes,
                        onClick = { interval = minutes },
                        label = { Text(title) }
                    )
                }
            }
            Button(
                onClick = { onSave(name, species.ifBlank { "Belirtilmedi" }, interval) },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Kaydet") }
        }
    }
}
