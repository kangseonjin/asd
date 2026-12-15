package com.seonjin.nagumo

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import java.util.Calendar
import kotlin.random.Random

class ProactiveAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val message = NagumoMessageGenerator.generateProactiveMessage(context)

        // Save so WebView displays it inside chat when opened
        val prefs = context.getSharedPreferences("nagumo_prefs", Context.MODE_PRIVATE)
        val existing = prefs.getString("pending_messages", "") ?: ""
        val updated = if (existing.isEmpty()) message else "$existing|||$message"
        prefs.edit().putString("pending_messages", updated).apply()

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context, 2001, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, "nagumo_chat_channel")
            .setSmallIcon(android.R.drawable.sym_action_chat)
            .setContentTitle("나구모 요이치")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(Random.nextInt(1000, 9999), notification)

        // Schedule next natural lover message (45 ~ 130 mins)
        MainActivity.scheduleNextAlarm(context, Random.nextLong(45, 130) * 60 * 1000L)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            MainActivity.scheduleNextAlarm(context, Random.nextLong(20, 50) * 60 * 1000L)
        }
    }
}
