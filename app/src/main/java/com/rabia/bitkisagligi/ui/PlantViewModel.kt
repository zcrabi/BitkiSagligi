package com.rabia.bitkisagligi.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rabia.bitkisagligi.data.HealthCheck
import com.rabia.bitkisagligi.data.Plant
import com.rabia.bitkisagligi.data.PlantRepository
import com.rabia.bitkisagligi.ml.PlantClassifier
import com.rabia.bitkisagligi.ml.Prediction
import com.rabia.bitkisagligi.work.WateringWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/** Hangi ekranın açık olduğu */
sealed interface Screen {
    data object Dashboard : Screen
    data object AddPlant : Screen
    data class Detail(val plantId: Long) : Screen
}

/** Fotoğraf analizinin durumu */
data class AnalysisState(
    val isRunning: Boolean = false,
    val result: Prediction? = null,
    val error: String? = null
)

class PlantViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlantRepository.from(application)
    private var classifier: PlantClassifier? = null

    val plants: StateFlow<List<Plant>> = repository.plants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _screen = MutableStateFlow<Screen>(Screen.Dashboard)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _analysis = MutableStateFlow(AnalysisState())
    val analysis: StateFlow<AnalysisState> = _analysis.asStateFlow()

    fun plant(id: Long): Flow<Plant?> = repository.plant(id)
    fun checks(id: Long): Flow<List<HealthCheck>> = repository.checks(id)

    fun open(screen: Screen) {
        _analysis.value = AnalysisState()
        _screen.value = screen
    }

    fun addPlant(name: String, species: String, intervalMinutes: Int) {
        viewModelScope.launch {
            repository.addPlant(name.trim(), species.trim(), intervalMinutes)
            _screen.value = Screen.Dashboard
        }
    }

    fun water(plant: Plant) {
        viewModelScope.launch { repository.water(plant) }
    }

    fun delete(plant: Plant) {
        viewModelScope.launch {
            repository.delete(plant)
            _screen.value = Screen.Dashboard
        }
    }

    fun checkRemindersNow() = WateringWorker.runNow(getApplication())

    /** Model ağır iş yaptığı için Default thread'de, dosya kaydı IO thread'de çalışır. */
    fun analyze(plant: Plant, bitmap: Bitmap) {
        viewModelScope.launch {
            _analysis.value = AnalysisState(isRunning = true)
            try {
                val prediction = withContext(Dispatchers.Default) {
                    val model = classifier ?: PlantClassifier(getApplication()).also { classifier = it }
                    model.classify(bitmap)
                }
                val path = withContext(Dispatchers.IO) { savePhoto(bitmap) }
                repository.saveCheck(plant, prediction, path)
                _analysis.value = AnalysisState(result = prediction)
            } catch (e: Exception) {
                _analysis.value = AnalysisState(error = "Analiz yapılamadı: ${e.message}")
            }
        }
    }

    private fun savePhoto(bitmap: Bitmap): String {
        val dir = File(getApplication<Application>().filesDir, "photos").apply { mkdirs() }
        val file = File(dir, "bitki_${System.currentTimeMillis()}.jpg")
        val scale = 512f / maxOf(bitmap.width, bitmap.height)
        val small = if (scale < 1f) Bitmap.createScaledBitmap(
            bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true
        ) else bitmap
        FileOutputStream(file).use { small.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return file.absolutePath
    }

    override fun onCleared() {
        classifier?.close()
        super.onCleared()
    }
}
