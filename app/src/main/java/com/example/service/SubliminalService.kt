package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.AffirmationDatabase
import com.example.data.SettingsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Random

class SubliminalService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private lateinit var windowManager: WindowManager
    private lateinit var settingsManager: SettingsManager
    private lateinit var database: AffirmationDatabase
    
    private var schedulerJob: Job? = null
    private var activeOverlayView: TextView? = null

    companion object {
        private const val NOTIFICATION_ID = 4129
        private const val CHANNEL_ID = "subliminal_service_channel"
        
        fun start(context: Context) {
            val intent = Intent(context, SubliminalService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, SubliminalService::class.java)
            context.stopService(intent)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        settingsManager = SettingsManager(this)
        database = AffirmationDatabase.getDatabase(this)
        
        createNotificationChannel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                createNotification(),
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, createNotification())
        }
        
        startScheduling()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Keep service alive
        return START_STICKY
    }

    override fun onDestroy() {
        stopScheduling()
        serviceScope.cancel()
        removeActiveOverlay()
        super.onDestroy()
    }

    private fun startScheduling() {
        schedulerJob?.cancel()
        schedulerJob = serviceScope.launch {
            val random = Random()
            while (isActive()) {
                // Fetch enabled affirmations
                val enabledAffirmations = withContext(Dispatchers.IO) {
                    database.affirmationDao().getEnabledAffirmations().firstOrNull() ?: emptyList()
                }

                val sentence = if (enabledAffirmations.isNotEmpty()) {
                    enabledAffirmations[random.nextInt(enabledAffirmations.size)].text
                } else {
                    // Fallbacks if list is momentarily empty
                    "من آرام، مقتدر و موفق هستم."
                }

                // Try to display overlay if permission is granted
                if (Settings.canDrawOverlays(this@SubliminalService)) {
                    showOverlayMessage(sentence)
                }

                // Wait for flash duration
                val duration = settingsManager.flashDurationMs
                delay(duration)
                
                // Safely remove overlay
                removeActiveOverlay()

                // Calculate random interval delay
                val minSec = settingsManager.minIntervalSeconds.coerceAtLeast(1)
                val maxSec = settingsManager.maxIntervalSeconds.coerceAtLeast(minSec + 1)
                val randomDiff = maxSec - minSec
                val delaySeconds = random.nextInt(randomDiff + 1) + minSec
                
                delay(delaySeconds * 1000L)
            }
        }
    }

    private fun stopScheduling() {
        schedulerJob?.cancel()
        schedulerJob = null
    }

    private fun showOverlayMessage(text: String) {
        removeActiveOverlay()
        
        val tv = TextView(this).apply {
            this.text = text
            this.textSize = settingsManager.textSizeSp.toFloat()
            
            // Text color with configurable subliminal transparency
            val opacity = settingsManager.opacityPercent // 10 to 90
            val alpha = (opacity * 2.55).toInt().coerceIn(0, 255)
            // Soft glowing text styling with shadow for high contrast on light or dark background apps
            this.setTextColor(android.graphics.Color.argb(alpha, 255, 255, 255))
            this.gravity = Gravity.CENTER
            this.setPadding(40, 20, 40, 20)
            
            // Elegant background or just strong text glow shadow
            this.setShadowLayer(8f, 0f, 0f, android.graphics.Color.BLACK)
            this.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }

        val positionMode = settingsManager.positionMode
        val gravity = when (positionMode) {
            "TOP" -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
            "BOTTOM" -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            "CENTER" -> Gravity.CENTER
            else -> {
                // RANDOM
                val options = listOf(
                    Gravity.CENTER,
                    Gravity.TOP or Gravity.CENTER_HORIZONTAL,
                    Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,
                    Gravity.CENTER_VERTICAL or Gravity.START,
                    Gravity.CENTER_VERTICAL or Gravity.END
                )
                options[Random().nextInt(options.size)]
            }
        }

        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            this.gravity = gravity
            // Set vertical margin/offset to avoid overlapping system status bars
            this.y = when (positionMode) {
                "TOP" -> 180
                "BOTTOM" -> 180
                else -> 0
            }
        }

        try {
            windowManager.addView(tv, layoutParams)
            activeOverlayView = tv
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun removeActiveOverlay() {
        val tv = activeOverlayView
        if (tv != null) {
            try {
                windowManager.removeView(tv)
            } catch (e: Exception) {
                // View might already be detached
            } finally {
                activeOverlayView = null
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "پورتال ضمیر ناخودآگاه"
            val desc = "نمایش موثر جملات تلقینی در پس‌زمینه"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = desc
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("تلقینات ناخودآگاه فعال است")
            .setContentText("جملات انتخابی شما در حال انتقال به ضمیر باطنی هستند.")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock) // Standard lock icon represents safe mental lock
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun CoroutineScope.isActive(): Boolean {
        return this.coroutineContext[Job]?.isActive ?: false
    }
}
