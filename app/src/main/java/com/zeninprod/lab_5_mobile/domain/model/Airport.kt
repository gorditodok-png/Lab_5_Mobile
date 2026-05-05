package com.zeninprod.lab_5_mobile.domain.model

data class Airport(
    val id: Int,
    val iataCode: String,
    val name: String,
    val passengers: Int,
)
