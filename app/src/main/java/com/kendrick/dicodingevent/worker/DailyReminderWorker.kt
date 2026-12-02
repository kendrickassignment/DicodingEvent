package com.kendrick.dicodingevent.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kendrick.dicodingevent.R
import com.kendrick.dicodingevent.data.response.ListEventsItem
import com.kendrick.dicodingevent.di.Injection
import com.kendrick.dicodingevent.ui.detail.DetailActivity
import com.kendrick.dicodingevent.util.formatEventTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

class DailyReminderWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Only notify while the reminder switch in Setting is on.
        val enabled = Injection.provideSettingPreferences(applicationContext).dailyReminder.first()
        if (!enabled) return Result.success()

        return try {
            val event = Injection.provideRepository(applicationContext).getNearestUpcomingEvent()
            if (event != null) showNotification(event)
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun showNotification(event: ListEventsItem) {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        if (!hasPermission) return

        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                applicationContext.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = applicationContext.getString(R.string.notification_channel_desc)
            }
        )

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            event.id,
            DetailActivity.newIntent(applicationContext, event.id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(event.name)
            .setContentText(
                applicationContext.getString(
                    R.string.notification_text,
                    formatEventTime(event.beginTime)
                )
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    private companion object {
        const val CHANNEL_ID = "daily_reminder_channel"
        const val NOTIFICATION_ID = 1
    }
}
