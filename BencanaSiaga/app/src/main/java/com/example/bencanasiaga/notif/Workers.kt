package com.example.bencanasiaga.notif

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.work.*
import kotlinx.coroutines.*
import java.util.concurrent.TimeUnit

// Pemeriksaan berkala (minimum 15 menit, batas dari Android WorkManager)
class GempaWorker(ctx: Context, p: WorkerParameters) : CoroutineWorker(ctx, p) {
    override suspend fun doWork(): Result { AlertChecker.check(applicationContext); return Result.success() }
}

fun scheduleWorker(ctx: Context) {
    val req = PeriodicWorkRequestBuilder<GempaWorker>(15, TimeUnit.MINUTES)
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).build()
    WorkManager.getInstance(ctx).enqueueUniquePeriodicWork("cek_bencana", ExistingPeriodicWorkPolicy.UPDATE, req)
}

fun cancelWorker(ctx: Context) = WorkManager.getInstance(ctx).cancelUniqueWork("cek_bencana")

// Mode Siaga: cek tiap 60 detik selama layanan berjalan
class MonitorService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Notif.ensureChannels(this)
        val n = NotificationCompat.Builder(this, Notif.CH_MON)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Siaga Bencana aktif")
            .setContentText("Memantau gempa & peringatan dini tiap 60 detik")
            .setOngoing(true).build()
        ServiceCompat.startForeground(this, 1, n,
            if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC else 0)
        scope.launch { while (isActive) { AlertChecker.check(this@MonitorService); delay(60_000) } }
        return START_STICKY
    }

    override fun onDestroy() { scope.cancel(); super.onDestroy() }
}
