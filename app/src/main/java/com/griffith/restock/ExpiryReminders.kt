package com.griffith.restock

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.griffith.restock.data.RestockDatabase
import com.griffith.restock.data.calendarDate
import kotlinx.coroutines.*

object ExpiryReminders {
    private const val JOB = 310
    private const val CHANNEL = "expiry"
    private const val INTERVAL = 6 * 60 * 60 * 1000L
    private fun prefs(context: Context) = context.getSharedPreferences("expiry", Context.MODE_PRIVATE)

    fun enabled(context: Context) = prefs(context).getBoolean("enabled", false)

    fun allowed(context: Context): Boolean {
        val manager = context.getSystemService(NotificationManager::class.java)
        return manager.areNotificationsEnabled() && (Build.VERSION.SDK_INT < 26 ||
            manager.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE)
    }

    fun configure(context: Context, enable: Boolean) {
        val scheduler = context.getSystemService(JobScheduler::class.java)
        val manager = context.getSystemService(NotificationManager::class.java)
        if (enable) {
            if (Build.VERSION.SDK_INT >= 26) {
                manager.createNotificationChannel(NotificationChannel(CHANNEL, "Expiry reminders", NotificationManager.IMPORTANCE_DEFAULT))
            }
            val job = JobInfo.Builder(JOB, ComponentName(context, ExpiryJob::class.java))
                .setPeriodic(INTERVAL).setPersisted(true).build()
            prefs(context).edit().putBoolean("enabled", scheduler.schedule(job) == JobScheduler.RESULT_SUCCESS).apply()
        } else {
            prefs(context).edit().putBoolean("enabled", false).remove("lastDay").apply()
            scheduler.cancel(JOB)
            manager.cancel(JOB)
        }
    }

    suspend fun check(context: Context) {
        val today = calendarDate()
        if (!enabled(context) || !allowed(context) || prefs(context).getString("lastDay", "") == today) return
        val names = RestockDatabase.get(context).dao().expiringNames(today, calendarDate(2))
        if (names.isEmpty() || !enabled(context)) return
        val open = PendingIntent.getActivity(context, JOB, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val summary = names.joinToString(", ")
        val notice = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_product).setContentTitle("Use soon")
            .setContentText(summary).setStyle(NotificationCompat.BigTextStyle().bigText(summary))
            .setContentIntent(open).setAutoCancel(true).build()
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) return
        context.getSystemService(NotificationManager::class.java).notify(JOB, notice)
        prefs(context).edit().putString("lastDay", today).apply()
    }
}

class ExpiryJob : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var running: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        running = scope.launch {
            try {
                ExpiryReminders.check(this@ExpiryJob)
                jobFinished(params, false)
            } catch (error: android.database.sqlite.SQLiteException) {
                jobFinished(params, true)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        running?.cancel()
        return true
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
