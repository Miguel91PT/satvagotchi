package com.example.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

data class ReminderPreferences(
    val enabled: Boolean = false,
    val morningHour: Int = 5,
    val morningMinute: Int = 30,
    val eveningHour: Int = 18,
    val eveningMinute: Int = 30,
    val companionName: String = "Jyoti"
)

/**
 * Play-policy compliant, reboot-safe Sadhana reminder scheduler using AlarmManager.setInexactRepeating
 * (zero SCHEDULE_EXACT_ALARM special permission required) backed by local SharedPreferences for BOOT_COMPLETED.
 */
object SadhanaReminderScheduler {
    const val CHANNEL_ID = "satvagotchi_sadhana_reminders"
    const val EXTRA_REMINDER_SLOT = "extra_reminder_slot"
    const val EXTRA_COMPANION_NAME = "extra_companion_name"
    const val SLOT_MORNING = "morning"
    const val SLOT_EVENING = "evening"

    private const val PREFS_NAME = "satvagotchi_reminder_prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_MORNING_HOUR = "morning_hour"
    private const val KEY_MORNING_MINUTE = "morning_minute"
    private const val KEY_EVENING_HOUR = "evening_hour"
    private const val KEY_EVENING_MINUTE = "evening_minute"
    private const val KEY_COMPANION_NAME = "companion_name"

    private const val REQ_CODE_MORNING = 1601
    private const val REQ_CODE_EVENING = 1602

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Daily Sadhana Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Gentle Morning and Evening Sadhana reminders for your Satvagotchi companion."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun saveAndApply(context: Context, prefs: ReminderPreferences) {
        val appContext = context.applicationContext
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, prefs.enabled)
            .putInt(KEY_MORNING_HOUR, prefs.morningHour.coerceIn(0, 23))
            .putInt(KEY_MORNING_MINUTE, prefs.morningMinute.coerceIn(0, 59))
            .putInt(KEY_EVENING_HOUR, prefs.eveningHour.coerceIn(0, 23))
            .putInt(KEY_EVENING_MINUTE, prefs.eveningMinute.coerceIn(0, 59))
            .putString(KEY_COMPANION_NAME, prefs.companionName.take(30).ifBlank { "Jyoti" })
            .apply()

        if (prefs.enabled) {
            scheduleBoth(appContext, prefs)
        } else {
            cancelAll(appContext)
        }
    }

    fun rescheduleIfEnabled(context: Context) {
        val appContext = context.applicationContext
        val prefs = readLocalPreferences(appContext)
        if (prefs.enabled) {
            scheduleBoth(appContext, prefs)
        }
    }

    fun readLocalPreferences(context: Context): ReminderPreferences {
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return ReminderPreferences(
            enabled = sp.getBoolean(KEY_ENABLED, false),
            morningHour = sp.getInt(KEY_MORNING_HOUR, 5),
            morningMinute = sp.getInt(KEY_MORNING_MINUTE, 30),
            eveningHour = sp.getInt(KEY_EVENING_HOUR, 18),
            eveningMinute = sp.getInt(KEY_EVENING_MINUTE, 30),
            companionName = sp.getString(KEY_COMPANION_NAME, "Jyoti") ?: "Jyoti"
        )
    }

    private fun scheduleBoth(context: Context, prefs: ReminderPreferences) {
        ensureNotificationChannel(context)
        scheduleDailySlot(
            context = context,
            slot = SLOT_MORNING,
            requestCode = REQ_CODE_MORNING,
            hour = prefs.morningHour,
            minute = prefs.morningMinute,
            companionName = prefs.companionName
        )
        scheduleDailySlot(
            context = context,
            slot = SLOT_EVENING,
            requestCode = REQ_CODE_EVENING,
            hour = prefs.eveningHour,
            minute = prefs.eveningMinute,
            companionName = prefs.companionName
        )
    }

    private fun scheduleDailySlot(
        context: Context,
        slot: String,
        requestCode: Int,
        hour: Int,
        minute: Int,
        companionName: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, SadhanaReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_SLOT, slot)
            putExtra(EXTRA_COMPANION_NAME, companionName)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAt = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        listOf(REQ_CODE_MORNING to SLOT_MORNING, REQ_CODE_EVENING to SLOT_EVENING).forEach { (req, slot) ->
            val intent = Intent(context, SadhanaReminderReceiver::class.java).apply {
                putExtra(EXTRA_REMINDER_SLOT, slot)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                req,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        }
    }
}
