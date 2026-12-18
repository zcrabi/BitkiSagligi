package com.rabia.bitkisagligi.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {

    // Flow: tablo değiştikçe arayüz otomatik güncellenir
    @Query("SELECT * FROM plants ORDER BY name COLLATE NOCASE")
    fun observePlants(): Flow<List<Plant>>

    @Query("SELECT * FROM plants WHERE id = :id")
    fun observePlant(id: Long): Flow<Plant?>

    // Arka plan işi (WorkManager) için tek seferlik okuma
    @Query("SELECT * FROM plants")
    suspend fun getAllPlants(): List<Plant>

    @Insert
    suspend fun insertPlant(plant: Plant): Long

    @Update
    suspend fun updatePlant(plant: Plant)

    @Delete
    suspend fun deletePlant(plant: Plant)

    @Insert
    suspend fun insertCheck(check: HealthCheck): Long

    @Query("SELECT * FROM health_checks WHERE plantId = :plantId ORDER BY checkedAt DESC")
    fun observeChecks(plantId: Long): Flow<List<HealthCheck>>
}
