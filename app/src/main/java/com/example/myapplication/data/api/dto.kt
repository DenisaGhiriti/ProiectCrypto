package com.example.myapplication.data.api

import com.squareup.moshi.Json

data class CoinMarketDto(
    val id: String,
    val name: String,
    val symbol: String,
    @Json(name = "image") val imageUrl: String,
    @Json(name = "current_price") val currentPrice: Double?
)

data class CoinDetailsDto(
    val id: String,
    val name: String,
    val symbol: String,
    val image: ImageDto?,
    @Json(name = "market_data") val marketData: MarketDataDto?
) {
    data class ImageDto(val large: String?)
    data class MarketDataDto(
        @Json(name = "current_price") val currentPrice: Map<String, Double>?
    )
}
