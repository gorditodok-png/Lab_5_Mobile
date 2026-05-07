package com.zeninprod.lab_5_mobile.data.local

import androidx.room.ColumnInfo

data class FlightSearchResult(
    @ColumnInfo(name = "departure_code") val departureCode: String,
    @ColumnInfo(name = "departure_name") val departureName: String,
    @ColumnInfo(name = "destination_code") val destinationCode: String,
    @ColumnInfo(name = "destination_name") val destinationName: String,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean,
)
