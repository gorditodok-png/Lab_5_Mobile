package com.zeninprod.lab_5_mobile.domain.repository

import com.zeninprod.lab_5_mobile.domain.model.Airport
import com.zeninprod.lab_5_mobile.domain.model.FavoriteFlight
import com.zeninprod.lab_5_mobile.domain.model.Flight
import kotlinx.coroutines.flow.Flow

interface FlightSearchRepository {
    fun searchAirports(query: String): Flow<List<Airport>>
    suspend fun findAirportByCode(iataCode: String): Airport?
    fun flightsFrom(departureCode: String): Flow<List<Flight>>
    fun favoriteFlights(): Flow<List<FavoriteFlight>>
    suspend fun addFavorite(departureCode: String, destinationCode: String)
    suspend fun removeFavorite(departureCode: String, destinationCode: String)
}
