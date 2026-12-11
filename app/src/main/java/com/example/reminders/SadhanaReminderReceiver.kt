package com.example.reminders

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class SadhanaReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        SadhanaReminderScheduler.ensureNotificationChannel(context)

        val slot = intent.getStringExtra(SadhanaReminderScheduler.EXTRA_REMINDER_SLOT)
            ?: SadhanaReminderScheduler.SLOT_MORNING
        val companionName = intent.getStringExtra(SadhanaReminderScheduler.EXTRA_COMPANION_NAME)
            ?.ifBlank { "Jyoti" } ?: "Jyoti"

        val isMorning = slot == SadhanaReminderScheduler.SLOT_MORNING
        val title = if (isMorning) {
            "Morning Sadhana & Samkalpa"
        } else {
            "Evening Sadhana & Kiirtana"
        }
        val body = if (isMorning) {
            "$companionName awaits your Brahma Muhurta Vyapaka Shaoca, Kiirtana, and Morning Meditation."
        } else {
            "Pause before dinner for Vyapaka Shaoca, Kiirtana, and Evening Sadhana with $companionName."
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            if (isMorning) 201 else 202,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, SadhanaReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify(if (isMorning) 1601 else 1602, notification)
    }
}
