package com.cart3r.lim

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.Context
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.atomic.AtomicBoolean

class StressService : Service() {

    companion object {
        const val ACTION_START_MONITORING = "com.cart3r.lim.START_MONITORING"
        const val ACTION_RUN_TEST = "com.cart3r.lim.RUN_TEST"
        const val ACTION_STOP = "com.cart3r.lim.STOP"
        const val EXTRA_LEVEL = "com.cart3r.lim.EXTRA_LEVEL"

        private const val CHANNEL_ID = "cart3r_lim_status"
        private const val NOTIFICATION_ID = 1
        private const val MEMORY_LIMIT_BYTES = 60 * 1024 * 1024
    }

    private val testRunning = AtomicBoolean(false)
    private var executor: ExecutorService? = null
    private var workload: Future<*>? = null

    override fun onCreate() {
        super.onCreate()
        executor = Executors.newSingleThreadExecutor()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action ?: ACTION_START_MONITORING) {
            ACTION_STOP -> {
                stopTest()
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_RUN_TEST -> {
                startForeground(NOTIFICATION_ID, buildNotification("Test controllato in preparazione"))
                startBoundedTest(intent?.getStringExtra(EXTRA_LEVEL) ?: "low")
            }
            else -> {
                startForeground(NOTIFICATION_ID, buildNotification("Servizio pronto • test non attivo"))
                updateNotification("Servizio pronto • avvia un test dall'app")
            }
        }
        return START_NOT_STICKY
    }

    private fun startBoundedTest(level: String) {
        if (!testRunning.compareAndSet(false, true)) {
            updateNotification("Test già in esecuzione")
            return
        }

        val activeSliceMs: Long
        val restSliceMs: Long
        val memoryBytes: Long
        val levelLabel: String

        when (level) {
            "medium" -> {
                activeSliceMs = 20L
                restSliceMs = 80L
                memoryBytes = 35L * 1024L * 1024L
                levelLabel = "medio"
            }
            "high" -> {
                activeSliceMs = 35L
                restSliceMs = 65L
                memoryBytes = 60L * 1024L * 1024L
                levelLabel = "alto"
            }
            else -> {
                activeSliceMs = 5L
                restSliceMs = 195L
                memoryBytes = 20L * 1024L * 1024L
                levelLabel = "basso"
            }
        }

        updateNotification("Carico $levelLabel • attivo fino all'arresto manuale")

        workload = executor?.submit {
            val boundedMemory = ByteArray(memoryBytes.toInt().coerceAtMost(MEMORY_LIMIT_BYTES))
            var tick = 0L

            try {
                while (testRunning.get() && !Thread.currentThread().isInterrupted) {
                    val activeUntil = SystemClock.elapsedRealtime() + activeSliceMs
                    var value = tick
                    while (testRunning.get() &&
                        !Thread.currentThread().isInterrupted &&
                        SystemClock.elapsedRealtime() < activeUntil
                    ) {
                        value = (value * 1_664_525L + 1_013_904_223L) and 0x7fffffffL
                    }
                    boundedMemory[(tick++ % boundedMemory.size).toInt()] = value.toByte()
                    Thread.sleep(restSliceMs)
                }
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            } finally {
                testRunning.set(false)
                workload = null
                updateNotification("Test terminato • servizio pronto")
            }
        }
    }

    private fun stopTest() {
        testRunning.set(false)
        workload?.cancel(true)
        workload = null
    }

    private fun buildNotification(message: String): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        return builder
            .setContentTitle("CART3R.LIM")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(message: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.notify(NOTIFICATION_ID, buildNotification(message))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "CART3R.LIM status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Stato del servizio e del test prestazionale controllato"
            }
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }

    override fun onDestroy() {
        stopTest()
        executor?.shutdownNow()
        executor = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
