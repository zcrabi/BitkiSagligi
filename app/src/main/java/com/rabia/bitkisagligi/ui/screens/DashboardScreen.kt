package com.rabia.bitkisagligi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rabia.bitkisagligi.data.Plant
import kotlinx.coroutines.delay

/** Kontrol merkezi: tüm bitkiler tek panelde. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    plants: List<Plant>,
    onPlantClick: (Plant) -> Unit,
    onAddClick: () -> Unit,
    onCheckReminders: () -> Unit
) {
    // Kalan süreler canlı görünsün diye 30 sn'de bir yenilenir
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = System.currentTimeMillis()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Bitki Sağlığı Kontrol Merkezi", fontWeight = FontWeight.Bold) },
                actions = { TextButton(onClick = onCheckReminders) { Text("🔔") } }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Text("+", style = MaterialTheme.typography.titleLarge) },
                text = { Text("Bitki ekle") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { SummaryRow(plants, now) }

            if (plants.isEmpty()) {
                item {
                    Text(
                        "Henüz bitki yok.\n\"Bitki ekle\" ile ilk bitkini ekle.",
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp)
                    )
                }
            } else {
                items(plants, key = { it.id }) { plant ->
                    PlantCard(plant, now) { onPlantClick(plant) }
                }
            }
            item { Spacer(Modifier.size(72.dp)) } // FAB kartların üstünü kapatmasın
        }
    }
}

@Composable
private fun SummaryRow(plants: List<Plant>, now: Long) {
    val needWater = plants.count { it.isWateringOverdue(now) }
    val sick = plants.count { it.lastStatus == "hastalikli" || it.lastStatus == "susuz" }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SummaryTile("Toplam", plants.size, Color(0xFF2E7D32), Modifier.weight(1f))
        SummaryTile("Sulanacak", needWater, Color(0xFF1565C0), Modifier.weight(1f))
        SummaryTile("Dikkat", sick, Color(0xFFC62828), Modifier.weight(1f))
    }
}

@Composable
private fun SummaryTile(title: String, value: Int, color: Color, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$value", style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun PlantCard(plant: Plant, now: Long, onClick: () -> Unit) {
    val overdue = plant.isWateringOverdue(now)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            PlantPhoto(plant.photoPath, Modifier.size(64.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(plant.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(plant.species, style = MaterialTheme.typography.bodySmall)
                Text(
                    wateringText(plant, now),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (overdue) Color(0xFFC62828) else Color(0xFF1565C0),
                    fontWeight = if (overdue) FontWeight.Bold else FontWeight.Normal
                )
            }
            Box { StatusBadge(plant.lastStatus) }
        }
    }
}
