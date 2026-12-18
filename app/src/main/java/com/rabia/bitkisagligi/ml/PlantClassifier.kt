package com.rabia.bitkisagligi.ml

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import java.io.Closeable
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class Prediction(
    val label: String,                 // saglikli / susuz / hastalikli
    val confidence: Float,             // en yüksek olasılık
    val probabilities: Map<String, Float>
)

/**
 * Kaggle'da eğitilen MobileNetV2 (transfer learning) modelini telefonda çalıştırır.
 * Model girdisi: [1, 224, 224, 3] float32, piksel değerleri 0-255.
 * Ölçekleme ([-1, 1]) modelin içinde yapıldığı için burada ayrıca normalize edilmez.
 */
class PlantClassifier(context: Context) : Closeable {

    private val inputSize = 224

    private val labels: List<String> = context.assets.open(LABELS_FILE)
        .bufferedReader().readLines().map { it.trim() }.filter { it.isNotEmpty() }

    private val interpreter: Interpreter = Interpreter(loadModel(context))

    private fun loadModel(context: Context): ByteBuffer {
        val bytes = context.assets.open(MODEL_FILE).use { it.readBytes() }
        return ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder()).apply {
            put(bytes)
            rewind()
        }
    }

    fun classify(source: Bitmap): Prediction {
        val bitmap = prepare(source)

        // Pikselleri modelin beklediği float dizisine çevir
        val input = ByteBuffer.allocateDirect(4 * inputSize * inputSize * 3)
            .order(ByteOrder.nativeOrder())
        val pixels = IntArray(inputSize * inputSize)
        bitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)
        for (p in pixels) {
            input.putFloat(((p shr 16) and 0xFF).toFloat())  // R
            input.putFloat(((p shr 8) and 0xFF).toFloat())   // G
            input.putFloat((p and 0xFF).toFloat())           // B
        }
        input.rewind()

        val output = Array(1) { FloatArray(labels.size) }
        interpreter.run(input, output)

        val scores = output[0]
        val best = scores.indices.maxBy { scores[it] }
        return Prediction(
            label = labels[best],
            confidence = scores[best],
            probabilities = labels.indices.associate { labels[it] to scores[it] }
        )
    }

    /** Ortadan kare kırp + 224x224'e küçült (eğitimdeki görüntülerle aynı boyut). */
    private fun prepare(source: Bitmap): Bitmap {
        val soft = if (source.config == Bitmap.Config.HARDWARE)
            source.copy(Bitmap.Config.ARGB_8888, false) else source
        val side = minOf(soft.width, soft.height)
        val x = (soft.width - side) / 2
        val y = (soft.height - side) / 2
        val square = Bitmap.createBitmap(soft, x, y, side, side)
        return Bitmap.createScaledBitmap(square, inputSize, inputSize, true)
    }

    override fun close() = interpreter.close()

    companion object {
        const val MODEL_FILE = "bitki_model.tflite"
        const val LABELS_FILE = "labels.txt"
    }
}
