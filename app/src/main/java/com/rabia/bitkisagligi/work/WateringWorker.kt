package com.rabia.bitkisagligi.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.rabia.bitkisagligi.data.PlantRepository
import java.util.concurrent.TimeUnit

/** Arka planda çalışır: sulama süresi aşılan bitkileri bulur ve bildirim gönderir. */
class WateringWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val overdue = PlantRepository.from(applicationContext)
            .getAll()
            .filter { it.isWateringOverdue() }
        if (overdue.isNotEmpty()) {
            Notifications.showWateringReminder(applicationContext, overdue)
        }
        return Result.success()
    }

    companion object {
        private const val PERIODIC_NAME = "sulama_kontrolu"

        /** Android'in izin verdiği en kısa periyot: 15 dakika. */
        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<WateringWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_NAME, ExistingPeriodicWorkPolicy.KEEP, request
            )
        }

        /** Demo için: kontrolü hemen bir kez çalıştırır. */
        fun runNow(context: Context) {
            WorkManager.getInstance(context)
                .enqueue(OneTimeWorkRequestBuilder<WateringWorker>().build())
        }
    }
}
