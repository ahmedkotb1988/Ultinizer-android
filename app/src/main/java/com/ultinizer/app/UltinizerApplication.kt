package com.ultinizer.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class UltinizerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    "tasks",
                    "Task Updates",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Notifications about task assignments, completions, and reminders"
                },
                NotificationChannel(
                    "comments",
                    "Comments",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Notifications about new comments and replies on your tasks"
                },
                NotificationChannel(
                    "household",
                    "Household",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = "Notifications about household members and changes"
                },
            )
            val notificationManager = getSystemService(NotificationManager::class.java)
            channels.forEach { notificationManager.createNotificationChannel(it) }
        }
    }
}
