package com.rabia.bitkisagligi.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rabia.bitkisagligi.data.Plant
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Model etiketlerinin ekranda görünen karşılıkları */
fun statusTitle(label: String?): String = when (label) {
    "saglikli" -> "Sağlıklı"
    "susuz" -> "Susuz"
    "hastalikli" -> "Hastalıklı"
    else -> "Analiz yok"
}

fun statusColor(label: String?): Color = when (label) {
    "saglikli" -> Color(0xFF2E7D32)
    "susuz" -> Color(0xFFEF6C00)
    "hastalikli" -> Color(0xFFC62828)
    else -> Color(0xFF78909C)
}

fun statusAdvice(label: String?): String = when (label) {
    "saglikli" -> "Bitkin iyi görünüyor. Sulama takvimine devam et."
    "susuz" -> "Yapraklar solgun. Bitkiyi şimdi sula ve toprağın nemini kontrol et."
    "hastalikli" -> "Yapraklarda leke/delik var. Hastalıklı yaprakları ayır, aşırı sulamadan kaçın."
    else -> "Durumu öğrenmek için bir yaprak fotoğrafı çek."
}

fun intervalText(minutes: Int): String = when {
    minutes < 60 -> "$minutes dakikada bir"
    minutes % 1440 == 0 -> "${minutes / 1440} günde bir"
    else -> "${minutes / 60} saatte bir"
}

fun wateringText(plant: Plant, now: Long): String {
    val diff = plant.nextWateringAt - now
    val mins = kotlin.math.abs(diff) / 60_000
    val pretty = when {
        mins < 60 -> "$mins dk"
        mins < 1440 -> "${mins / 60} sa ${mins % 60} dk"
        else -> "${mins / 1440} gün ${(mins % 1440) / 60} sa"
    }
    return if (diff < 0) "Sulama $pretty gecikti" else "Sonraki sulama: $pretty sonra"
}

fun formatTime(ms: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("tr")).format(Date(ms))

@Composable
fun StatusBadge(label: String?, modifier: Modifier = Modifier) {
    Text(
        text = statusTitle(label),
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(statusColor(label))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun PlantPhoto(path: String?, modifier: Modifier = Modifier) {
    val bitmap = remember(path) { path?.let { BitmapFactory.decodeFile(it) }?.asImageBitmap() }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = "Bitki fotoğrafı",
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(12.dp))
        )
    } else {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) { Text("🌱", style = MaterialTheme.typography.headlineMedium) }
    }
}
