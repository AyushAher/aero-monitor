package in_co.aerovia.aeroinframonitor

import android.Manifest
import android.R
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import in_co.aerovia.aeroinframonitor.entity.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class NetworkMonitorWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {
    private val db = AppDatabase.getDatabase(context)
    private val dao = db.monitorDao()

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val entries = dao.getAllEntries().firstOrNull() ?: return@withContext Result.success()

        entries.forEach { entry ->
            val ipOnline = pingIp(entry.ip)
            val urlOnline = checkUrl(entry.url)

            entry.status = if (ipOnline && urlOnline) "Online" else "Offline"
            dao.update(entry)

            if (!ipOnline || !urlOnline) {
                showNotification("${entry.ip} / ${entry.url} is Offline", "Please check the network settings")
            }
        }
        Result.success()
    }


    private fun pingIp(ip: String): Boolean {
        return try {
            val process = Runtime.getRuntime().exec("/system/bin/ping -c 1 $ip")
            val exitCode = process.waitFor()
            exitCode == 0
        } catch (e: Exception) {
            false
        }
    }

    private fun checkUrl(urlStr: String): Boolean {
        return try {
            val url = URL(urlStr)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.requestMethod = "GET"
            conn.connect()
            conn.responseCode == 200
        } catch (e: Exception) {
            false
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun showNotification(title: String, message: String) {
        val channelId = "monitor_alert"
        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.stat_notify_error)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        NotificationManagerCompat.from(applicationContext).notify(message.hashCode(), builder.build())
    }
}
