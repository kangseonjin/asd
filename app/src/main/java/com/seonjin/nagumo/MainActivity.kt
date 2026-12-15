package com.seonjin.nagumo

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.webkit.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.work.*
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val results = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        fileUploadCallback?.onReceiveValue(results)
        fileUploadCallback = null
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createNotificationChannel()
        requestNotificationPermissionIfNeeded()
        scheduleBackgroundProactiveChecks()

        webView = WebView(this)
        setContentView(webView)

        setupWebView()
        webView.loadUrl("file:///android_asset/index.html")
    }

    private fun setupWebView() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.allowFileAccess = true
        settings.allowContentAccess = true
        settings.mediaPlaybackRequiresUserGesture = false

        webView.addJavascriptInterface(NativeBridge(this), "AndroidBridge")

        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                fileUploadCallback?.onReceiveValue(null)
                fileUploadCallback = filePathCallback
                val intent = fileChooserParams?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                }
                fileChooserLauncher.launch(intent)
                return true
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "nagumo_chat_channel",
                "나구모 요이치 메시지 알림",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "나구모 요이치에게서 오는 선톡 및 기념일 알림"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 180, 90, 180)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun scheduleBackgroundProactiveChecks() {
        // 1. Periodic WorkManager backup (every 30 mins)
        val workRequest = PeriodicWorkRequestBuilder<ProactiveMessageWorker>(30, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "nagumo_periodic_check",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )

        // 2. Exact randomized lover-rhythm alarm (35 ~ 95 mins)
        scheduleNextAlarm(this, Random.nextLong(35, 95) * 60 * 1000L)
    }

    companion object {
        fun scheduleNextAlarm(context: Context, delayMillis: Long) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, ProactiveAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                1009,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val triggerAt = System.currentTimeMillis() + delayMillis
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                }
            } catch (_: Exception) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            }
        }
    }

    inner class NativeBridge(private val context: Context) {
        @JavascriptInterface
        fun scheduleTestNotification(delaySeconds: Int) {
            scheduleNextAlarm(context, delaySeconds * 1000L)
        }

        @JavascriptInterface
        fun savePendingProactiveMessage(message: String) {
            val prefs = context.getSharedPreferences("nagumo_prefs", Context.MODE_PRIVATE)
            val existing = prefs.getString("pending_messages", "") ?: ""
            val updated = if (existing.isEmpty()) message else "$existing|||$message"
            prefs.edit().putString("pending_messages", updated).apply()
        }

        @JavascriptInterface
        fun consumePendingMessages(): String {
            val prefs = context.getSharedPreferences("nagumo_prefs", Context.MODE_PRIVATE)
            val msgs = prefs.getString("pending_messages", "") ?: ""
            prefs.edit().remove("pending_messages").apply()
            return msgs
        }
    }

    override fun onResume() {
        super.onResume()
        if (::webView.isInitialized) {
            webView.evaluateJavascript("if(window.onNativeResume){window.onNativeResume();}", null)
        }
    }
}
