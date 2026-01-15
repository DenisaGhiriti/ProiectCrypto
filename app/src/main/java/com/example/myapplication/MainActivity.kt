package com.example.myapplication

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityMainBinding
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        // deschide primul fragment
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, CryptoListFragment())
            .commit()

        b.bottomNav.setOnItemSelectedListener { item ->
            val f = when (item.itemId) {
                R.id.menu_market -> CryptoListFragment()
                R.id.menu_portfolio -> PortfolioFragment()
                else -> CryptoListFragment()
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, f)
                .commit()
            true
        }
        val req = PeriodicWorkRequestBuilder<com.example.myapplication.workers.RefreshWorker>(
            15, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "refresh_worker",
            ExistingPeriodicWorkPolicy.UPDATE,
            req
        )
    }
}
