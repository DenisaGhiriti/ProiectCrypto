package com.example.myapplication.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PortfolioEntity::class, PriceAlertEntity::class],
    version = 1
)
abstract class AppDb : RoomDatabase() {
    abstract fun portfolioDao(): PortfolioDao
    abstract fun alertsDao(): AlertsDao
}
