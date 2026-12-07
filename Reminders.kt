package com.healthtrack.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object Reminders {

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences("reminders", Context.MODE_PRIVATE)

    private fun defaultHour(type: String) = when (type) {
        Type.WATER -> 10
        Type.EXERCISE -> 17
        else -> 21
    }

    private fun defaultMinute(type: String) = if (type == Type.SLEEP) 30 else 0

    fun isEnabled(ctx: Context, type: String) = prefs(ctx).getBoolean("${type}_enabled", false)
    fun hour(ctx: Context, type: String) = prefs(ctx).getInt("${type}_hour", defaultHour(type))
    fun minute(ctx: Context, type: String) = prefs(ctx).getInt("${type}_minute", defaultMinute(type))

    fun setEnabled(ctx: Context, type: String, on: Boolean) {
        prefs(ctx).edit().putBoolean("${type}_enabled", on).apply()
    }

    fun setTime(ctx: Context, type: String, hour: Int, minute: Int) {
        prefs(ctx).edit().putInt("${type}_hour", hour).putInt("${type}_minute", minute).apply()
    }

    private fun pending(ctx: Context, type: String): PendingIntent {
        val intent = Intent(ctx, ReminderReceiver::class.java).putExtra("type", type)
        return PendingIntent.getBroadcast(
            ctx,
            Type.all.indexOf(type),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(ctx: Context, type: String) {
        val alarm = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pending(ctx, type)
        alarm.cancel(pi)
        if (!isEnabled(ctx, type)) return

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour(ctx, type))
            set(Calendar.MINUTE, minute(ctx, type))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        alarm.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    fun scheduleAll(ctx: Context) {
        Type.all.forEach { schedule(ctx, it) }
    }
}
