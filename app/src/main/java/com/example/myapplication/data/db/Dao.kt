package com.example.myapplication.data.db

import androidx.room.*

@Dao
interface PortfolioDao {
    @Query("SELECT * FROM portfolio ORDER BY name ASC")
    suspend fun getAll(): List<PortfolioEntity>

    @Query("SELECT * FROM portfolio WHERE coinId = :coinId LIMIT 1")
    suspend fun get(coinId: String): PortfolioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PortfolioEntity)

    @Query("DELETE FROM portfolio WHERE coinId = :coinId")
    suspend fun delete(coinId: String)
}

@Dao
interface AlertsDao {
    @Query("SELECT * FROM alerts WHERE enabled = 1")
    suspend fun getEnabled(): List<PriceAlertEntity>

    @Insert
    suspend fun insert(a: PriceAlertEntity)

    @Query("UPDATE alerts SET enabled = 0 WHERE id = :id")
    suspend fun disable(id: Long)
}
