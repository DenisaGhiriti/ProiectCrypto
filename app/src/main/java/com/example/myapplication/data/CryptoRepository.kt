package com.example.myapplication.data

import com.example.myapplication.CoinUi
import com.example.myapplication.data.api.Network
import com.example.myapplication.data.db.*

class CryptoRepository(
    private val portfolioDao: PortfolioDao,
    private val alertsDao: AlertsDao
) {
    suspend fun getMarket(): List<CoinUi> {
        val res = Network.api.getMarkets()
        return res.map {
            CoinUi(
                id = it.id,
                name = it.name,
                symbol = it.symbol,
                imageUrl = it.imageUrl,
                price = it.currentPrice ?: 0.0
            )
        }
    }

    suspend fun getCoinDetails(id: String): CoinUi {
        val d = Network.api.getCoin(id)
        val price = d.marketData?.currentPrice?.get("usd") ?: 0.0
        return CoinUi(
            id = d.id,
            name = d.name,
            symbol = d.symbol,
            imageUrl = d.image?.large ?: "",
            price = price
        )
    }

    suspend fun addToPortfolio(coin: CoinUi, amount: Double, buyPrice: Double) {
        val now = System.currentTimeMillis()
        portfolioDao.upsert(
            PortfolioEntity(
                coinId = coin.id,
                name = coin.name,
                symbol = coin.symbol,
                imageUrl = coin.imageUrl,
                amount = amount,
                buyPrice = buyPrice,
                lastPrice = coin.price,
                updatedAt = now
            )
        )
    }

    suspend fun getPortfolio(): List<PortfolioEntity> = portfolioDao.getAll()

    suspend fun createAlert(coin: CoinUi, target: Double, above: Boolean) {
        alertsDao.insert(
            PriceAlertEntity(
                coinId = coin.id,
                coinName = coin.name,
                targetPrice = target,
                above = above
            )
        )
    }

    suspend fun getEnabledAlerts(): List<PriceAlertEntity> = alertsDao.getEnabled()
}
