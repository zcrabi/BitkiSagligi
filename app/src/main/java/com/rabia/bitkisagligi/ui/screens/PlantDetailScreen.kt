package com.rabia.bitkisagligi.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rabia.bitkisagligi.data.HealthCheck
import com.rabia.bitkisagligi.data.Plant
import com.rabia.bitkisagligi.ui.AnalysisState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailScreen(
    plant: Plant,
    checks: List<HealthCheck>,
    analysis: AnalysisState,
    onAnalyze: (Bitmap) -> Unit,
    onWater: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Kamera: küçük önizleme fotoğrafı döner (ek izin gerekmez)
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> if (bitmap != null) onAnalyze(bitmap) }

    // Galeri: Android'in fotoğraf seçicisi (ek izin gerekmez)
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { decodeUri(context, it) }?.let(onAnalyze) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(plant.name) },
                navigationIcon = { TextButton(onClick = onBack) { Text("← Geri") } },
                actions = { TextButton(onClick = { showDeleteDialog = true }) { Text("Sil") } }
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
            item {
                PlantPhoto(plant.photoPath, Modifier.fillMaxWidth().height(220.dp))
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(plant.species, style = MaterialTheme.typography.bodyMedium)
                        Text("Sulama: ${intervalText(plant.wateringIntervalMinutes)}", style = MaterialTheme.typography.bodySmall)
                        Text("Son sulama: ${formatTime(plant.lastWateredAt)}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            wateringText(plant, System.currentTimeMillis()),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (plant.isWateringOverdue()) Color(0xFFC62828) else Color(0xFF1565C0)
                        )
                    }
                    StatusBadge(plant.lastStatus)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { cameraLauncher.launch(null) },
                        enabled = !analysis.isRunning,
                        modifier = Modifier.weight(1f)
                    ) { Text("📷 Fotoğraf çek") }
                    OutlinedButton(
                        onClick = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !analysis.isRunning,
                        modifier = Modifier.weight(1f)
                    ) { Text("🖼 Galeriden") }
                }
            }
            item {
                OutlinedButton(onClick = onWater, modifier = Modifier.fillMaxWidth()) {
                    Text("💧 Suladım")
                }
            }
            item { AnalysisCard(analysis) }

            if (checks.isNotEmpty()) {
                item { Text("Kontrol geçmişi", style = MaterialTheme.typography.titleMedium) }
                items(checks, key = { it.id }) { check -> HistoryRow(check) }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Bitki silinsin mi?") },
            text = { Text("${plant.name} ve tüm kontrol geçmişi silinecek.") },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; onDelete() }) { Text("Sil") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Vazgeç") }
            }
        )
    }
}

@Composable
private fun AnalysisCard(analysis: AnalysisState) {
    val error = analysis.error
    val r = analysis.result
    when {
        analysis.isRunning -> Card(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
                Text("Model yaprağı analiz ediyor...")
            }
        }

        error != null -> Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0x22C62828))
        ) { Text(error, Modifier.padding(16.dp)) }

        r != null -> {
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = statusColor(r.label).copy(alpha = 0.12f))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Sonuç: ${statusTitle(r.label)} (%${(r.confidence * 100).toInt()})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusColor(r.label)
                    )
                    Text(statusAdvice(r.label), style = MaterialTheme.typography.bodyMedium)
                    r.probabilities.entries.sortedByDescending { it.value }.forEach { (label, p) ->
                        Text("${statusTitle(label)}: %${(p * 100).toInt()}", style = MaterialTheme.typography.labelMedium)
                        LinearProgressIndicator(
                            progress = { p },
                            color = statusColor(label),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(check: HealthCheck) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        PlantPhoto(check.photoPath, Modifier.size(48.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(statusTitle(check.status), fontWeight = FontWeight.SemiBold, color = statusColor(check.status))
            Text(formatTime(check.checkedAt), style = MaterialTheme.typography.bodySmall)
        }
        Text("%${(check.confidence * 100).toInt()}", style = MaterialTheme.typography.labelLarge)
    }
}

/** Galeriden seçilen fotoğrafı belleği şişirmeden (küçülterek) okur. */
private fun decodeUri(context: Context, uri: Uri): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= 512 && bounds.outHeight / (sample * 2) >= 512) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}
