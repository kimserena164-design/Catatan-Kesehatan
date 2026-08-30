package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.MainActivity

class HealthReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        HealthReminderScheduler.showNotification(
            context = context,
            title = "Waktunya Cek Kesehatan Rutin!",
            message = "Catat tekanan darah, gula darah, atau parameter kesehatan Anda hari ini untuk memantau tren kesehatan tubuh."
        )
        return Result.success()
    }
}
