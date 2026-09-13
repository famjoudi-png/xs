package com.example.remixstudio.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.remixstudio.R

object TaskNotificationHelper {
    private const val CHANNEL_ID = "x_studio_task_reminders"
    private const val CHANNEL_NAME = "X Studio Task Reminders"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = "X Studio time-based task reminders and alarm notifications"
                enableVibration(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun triggerLocalNotification(
        context: Context,
        taskTitle: String,
        projectTitle: String,
        reminderNote: String
    ) {
        createNotificationChannel(context)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("⏰ Reminder: $taskTitle")
            .setContentText("Project: $projectTitle • $reminderNote")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Project: $projectTitle\nTask: $taskTitle\nReminder Note: $reminderNote\n\nTriggered from X Studio Voice Recognition & Task Scheduler.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)

        val notificationId = (System.currentTimeMillis() % 100000).toInt()
        try {
            notificationManager.notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}
