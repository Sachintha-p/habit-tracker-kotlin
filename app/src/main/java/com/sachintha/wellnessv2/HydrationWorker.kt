package com.sachintha.wellnessv2

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class HydrationWorker(private val appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        showNotification()

        // --- NEW CODE TO RESCHEDULE THE WORKER ---
        // Get the interval from SharedPreferences (defaulting to 15 seconds if not found)
        val sharedPreferences = appContext.getSharedPreferences("WellnessAppPrefs", Context.MODE_PRIVATE)
        val intervalSeconds = sharedPreferences.getLong("test_interval_seconds", 15L)

        // Create a new one-time request for this worker to run again
        val nextWorkRequest = OneTimeWorkRequestBuilder<HydrationWorker>()
            .setInitialDelay(intervalSeconds, TimeUnit.SECONDS)
            .addTag("hydration_reminder_work_test")
            .build()

        // Enqueue the next work request
        WorkManager.getInstance(appContext).enqueue(nextWorkRequest)
        // ------------------------------------------

        return Result.success()
    }

    private fun showNotification() {
        // This function remains the same as before
        val channelId = "hydration_channel"
        val notificationId = 1
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Hydration Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Channel for drink water reminders"
            }
            val notificationManager: NotificationManager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Time to Hydrate!")
            .setContentText("Don't forget to drink a glass of water.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
        with(NotificationManagerCompat.from(applicationContext)) {
            if (ActivityCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            notify(notificationId, builder.build())
        }
    }
}