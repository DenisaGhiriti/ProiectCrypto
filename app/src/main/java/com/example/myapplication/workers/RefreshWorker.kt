package com.example.myapplication.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.myapplication.R
import com.example.myapplication.data.CryptoRepository
import com.example.myapplication.data.api.Network
import com.example.myapplication.data.db.DbProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val db = DbProvider.get(applicationContext)
            val repo = CryptoRepository(db.portfolioDao(), db.alertsDao())

            val portfolio = db.portfolioDao().getAll()
            val alerts = repo.getEnabledAlerts()

            if (portfolio.isEmpty() && alerts.isEmpty()) return@withContext Result.success()

            val market = Network.api.getMarkets(perPage = 100)
            val priceById = market.associate { it.id to (it.currentPrice ?: 0.0) }

            // update portfolio lastPrice
            for (p in portfolio) {
                val price = priceById[p.coinId] ?: continue
                db.portfolioDao().upsert(
                    p.copy(lastPrice = price, updatedAt = System.currentTimeMillis())
                )
            }

            // alerts
            for (a in alerts) {
                val price = priceById[a.coinId] ?: continue
                val hit = if (a.above) price >= a.targetPrice else price <= a.targetPrice
                if (hit) {
                    notify(
                        title = "Alertă preț: ${a.coinName}",
                        text = "Preț curent: $${"%.2f".format(price)} (target: $${a.targetPrice})"
                    )
                    db.alertsDao().disable(a.id)
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun notify(title: String, text: String) {
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "crypto_alerts"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(channelId, "Crypto Alerts", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }

        val n = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .build()

        nm.notify((System.currentTimeMillis() % 100000).toInt(), n)
    }
}
