package com.zeninprod.lab_5_mobile.data.local

import androidx.room.ColumnInfo

data class FavoriteRouteResult(
    val id: Int,
    @ColumnInfo(name = "departure_code") val departureCode: String,
    @ColumnInfo(name = "destination_code") val destinationCode: String,
)
