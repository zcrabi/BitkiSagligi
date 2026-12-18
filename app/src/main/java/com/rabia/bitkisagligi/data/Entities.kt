package com.rabia.bitkisagligi.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Kullanıcının takip ettiği bitki. */
@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val species: String,
    val wateringIntervalMinutes: Int,          // kaç dakikada bir sulanmalı
    val lastWateredAt: Long,                    // son sulama zamanı (ms)
    val lastStatus: String? = null,             // saglikli / susuz / hastalikli
    val lastConfidence: Float? = null,          // modelin güveni (0-1)
    val photoPath: String? = null,              // son analiz fotoğrafı
    val createdAt: Long = System.currentTimeMillis()
) {
    val nextWateringAt: Long
        get() = lastWateredAt + wateringIntervalMinutes * 60_000L

    fun isWateringOverdue(now: Long = System.currentTimeMillis()): Boolean = now > nextWateringAt
}

/** Her fotoğraf analizi bir kayıt olarak saklanır (geçmiş). */
@Entity(
    tableName = "health_checks",
    foreignKeys = [
        ForeignKey(
            entity = Plant::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("plantId")]
)
data class HealthCheck(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val plantId: Long,
    val status: String,
    val confidence: Float,
    val photoPath: String,
    val checkedAt: Long = System.currentTimeMillis()
)
