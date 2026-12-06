package org.jshobbysoft.cellsignalinfo.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jshobbysoft.cellsignalinfo.MainActivity
import org.jshobbysoft.cellsignalinfo.data.CellScanner

class CellScanForegroundService : Service() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)
    private lateinit var cellScanner: CellScanner

    companion object {
        const val CHANNEL_ID = "cell_scan_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
    }

    override fun onCreate() {
        super.onCreate()
        cellScanner = CellScanner(applicationContext)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                try {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                } catch (_: Exception) {}
                return START_NOT_STICKY
            }
            else -> {
                try {
                    val notification = createNotification("Cell Signal Info scanning in background...")
                    startForeground(NOTIFICATION_ID, notification)
                    startScanningBackground()
                } catch (_: Exception) {
                    // Prevent any SecurityException or ForegroundServiceStartNotAllowedException on Android 14+
                }
            }
        }
        return START_STICKY
    }

    private fun startScanningBackground() {
        serviceScope.launch {
            while (isActive) {
                try {
                    val towers = cellScanner.scanCells()
                    CellScanRepository.updateTowers(towers)
                } catch (_: Exception) {}
                delay(2000L)
            }
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Cell Signal Background Scan",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Keeps cell signal tower scanning active in the background"
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    private fun createNotification(message: String): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Cell Signal Info")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        try {
            serviceJob.cancel()
        } catch (_: Exception) {}
    }
}
