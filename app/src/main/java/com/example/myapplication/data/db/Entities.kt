package com.example.myapplication.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "portfolio")
data class PortfolioEntity(
    @PrimaryKey val coinId: String,
    val name: String,
    val symbol: String,
    val imageUrl: String,
    val amount: Double,          // cât dețină
    val buyPrice: Double,        // preț cumpărare (optional, pt calc profit)
    val lastPrice: Double,       // ultimul preț salvat
    val updatedAt: Long
)

@Entity(tableName = "alerts")
data class PriceAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val coinId: String,
    val coinName: String,
    val targetPrice: Double,
    val above: Boolean,      // true: notify if price >= target, false: <= target
    val enabled: Boolean = true
)
