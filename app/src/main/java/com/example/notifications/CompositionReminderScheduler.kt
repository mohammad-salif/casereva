package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

class CompositionReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val isEvening = intent.getBooleanExtra(EXTRA_IS_EVENING, false)
        CompositionReminderScheduler.showReminderNotification(context, isEvening)
        // Reschedule next day's reminder cleanly
        val hour = intent.getIntExtra(EXTRA_HOUR, if (isEvening) 20 else 9)
        val minute = intent.getIntExtra(EXTRA_MINUTE, 0)
        CompositionReminderScheduler.scheduleDailyAlarm(
            context = context,
            requestCode = if (isEvening) REQ_EVENING else REQ_MORNING,
            hour = hour,
            minute = minute,
            isEvening = isEvening
        )
    }

    companion object {
        const val EXTRA_IS_EVENING = "extra_is_evening"
        const val EXTRA_HOUR = "extra_hour"
        const val EXTRA_MINUTE = "extra_minute"
        const val REQ_MORNING = 1001
        const val REQ_EVENING = 1002
    }
}

object CompositionReminderScheduler {
    private const val CHANNEL_ID = "atelier_composition_reminders"
    private const val NOTIF_ID_MORNING = 4101
    private const val NOTIF_ID_EVENING = 4102

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun applySchedule(
        context: Context,
        enabled: Boolean,
        hour: Int,
        minute: Int,
        eveningReminderEnabled: Boolean
    ) {
        ensureChannel(context)
        if (!enabled) {
            cancelAlarm(context, CompositionReminderReceiver.REQ_MORNING, isEvening = false)
            cancelAlarm(context, CompositionReminderReceiver.REQ_EVENING, isEvening = true)
            return
        }
        scheduleDailyAlarm(
            context = context,
            requestCode = CompositionReminderReceiver.REQ_MORNING,
            hour = hour,
            minute = minute,
            isEvening = false
        )
        if (eveningReminderEnabled) {
            scheduleDailyAlarm(
                context = context,
                requestCode = CompositionReminderReceiver.REQ_EVENING,
                hour = 20,
                minute = 15,
                isEvening = true
            )
        } else {
            cancelAlarm(context, CompositionReminderReceiver.REQ_EVENING, isEvening = true)
        }
    }

    fun scheduleDailyAlarm(
        context: Context,
        requestCode: Int,
        hour: Int,
        minute: Int,
        isEvening: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, CompositionReminderReceiver::class.java).apply {
            putExtra(CompositionReminderReceiver.EXTRA_IS_EVENING, isEvening)
            putExtra(CompositionReminderReceiver.EXTRA_HOUR, hour)
            putExtra(CompositionReminderReceiver.EXTRA_MINUTE, minute)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            pendingIntent
        )
    }

    private fun cancelAlarm(context: Context, requestCode: Int, isEvening: Boolean) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, CompositionReminderReceiver::class.java).apply {
            putExtra(CompositionReminderReceiver.EXTRA_IS_EVENING, isEvening)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    fun showReminderNotification(context: Context, isEvening: Boolean) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            2001,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = if (isEvening) {
            "A resting bud awaits in your studio"
        } else {
            "15 minutes of architectural calm"
        }
        val body = if (isEvening) {
            "Spend 15 quiet minutes sketching or observing light to open today's flower—no rush, whenever you're ready."
        } else {
            "Today's Composition study is ready on your drafting table. Fifteen calm minutes keeps your craft growing."
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(
                if (isEvening) NOTIF_ID_EVENING else NOTIF_ID_MORNING,
                notification
            )
        }
    }
}
