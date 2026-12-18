package com.rabia.bitkisagligi.data

import android.content.Context
import com.rabia.bitkisagligi.ml.Prediction
import kotlinx.coroutines.flow.Flow

/** ViewModel ile veritabanı arasındaki tek giriş noktası. */
class PlantRepository(private val dao: PlantDao) {

    val plants: Flow<List<Plant>> = dao.observePlants()

    fun plant(id: Long): Flow<Plant?> = dao.observePlant(id)

    fun checks(plantId: Long): Flow<List<HealthCheck>> = dao.observeChecks(plantId)

    suspend fun getAll(): List<Plant> = dao.getAllPlants()

    suspend fun addPlant(name: String, species: String, intervalMinutes: Int): Long =
        dao.insertPlant(
            Plant(
                name = name,
                species = species,
                wateringIntervalMinutes = intervalMinutes,
                lastWateredAt = System.currentTimeMillis()
            )
        )

    suspend fun water(plant: Plant) =
        dao.updatePlant(plant.copy(lastWateredAt = System.currentTimeMillis()))

    suspend fun delete(plant: Plant) = dao.deletePlant(plant)

    /** Analiz sonucunu geçmişe ekler ve bitkinin son durumunu günceller. */
    suspend fun saveCheck(plant: Plant, prediction: Prediction, photoPath: String) {
        dao.insertCheck(
            HealthCheck(
                plantId = plant.id,
                status = prediction.label,
                confidence = prediction.confidence,
                photoPath = photoPath
            )
        )
        dao.updatePlant(
            plant.copy(
                lastStatus = prediction.label,
                lastConfidence = prediction.confidence,
                photoPath = photoPath
            )
        )
    }

    companion object {
        fun from(context: Context) = PlantRepository(AppDatabase.getInstance(context).plantDao())
    }
}
