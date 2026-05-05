package com.zeninprod.lab_5_mobile.domain.model

data class Flight(
    val departureCode: String,
    val departureName: String,
    val destinationCode: String,
    val destinationName: String,
    val isFavorite: Boolean,
)
