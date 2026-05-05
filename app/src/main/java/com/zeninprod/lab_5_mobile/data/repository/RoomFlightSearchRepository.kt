package com.zeninprod.lab_5_mobile.data.repository

import com.zeninprod.lab_5_mobile.data.local.AirportEntity
import com.zeninprod.lab_5_mobile.data.local.FavoriteRouteResult
import com.zeninprod.lab_5_mobile.data.local.FlightSearchDao
import com.zeninprod.lab_5_mobile.data.local.FlightSearchResult
import com.zeninprod.lab_5_mobile.domain.model.Airport
import com.zeninprod.lab_5_mobile.domain.model.FavoriteFlight
import com.zeninprod.lab_5_mobile.domain.model.Flight
import com.zeninprod.lab_5_mobile.domain.repository.FlightSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomFlightSearchRepository(
    private val dao: FlightSearchDao,
) : FlightSearchRepository {
    override fun searchAirports(query: String): Flow<List<Airport>> =
        dao.searchAirports(query.trim()).map { airports -> airports.map(AirportEntity::toDomain) }

    override suspend fun findAirportByCode(iataCode: String): Airport? =
        dao.getAirportByCode(iataCode.trim().uppercase())?.toDomain()

    override fun flightsFrom(departureCode: String): Flow<List<Flight>> =
        dao.getFlightsFrom(departureCode.trim().uppercase()).map { flights ->
            flights.map(FlightSearchResult::toDomain)
        }

    override fun favoriteFlights(): Flow<List<FavoriteFlight>> =
        dao.getFavoriteFlights().map { favorites -> favorites.map(FavoriteRouteResult::toDomain) }

    override suspend fun addFavorite(departureCode: String, destinationCode: String) {
        dao.addFavorite(
            departureCode = departureCode.trim().uppercase(),
            destinationCode = destinationCode.trim().uppercase(),
        )
    }

    override suspend fun removeFavorite(departureCode: String, destinationCode: String) {
        dao.removeFavorite(
            departureCode = departureCode.trim().uppercase(),
            destinationCode = destinationCode.trim().uppercase(),
        )
    }
}

private fun AirportEntity.toDomain(): Airport = Airport(
    id = id,
    iataCode = iataCode,
    name = name,
    passengers = passengers,
)

private fun FlightSearchResult.toDomain(): Flight = Flight(
    departureCode = departureCode,
    departureName = departureName,
    destinationCode = destinationCode,
    destinationName = destinationName,
    isFavorite = isFavorite,
)

private fun FavoriteRouteResult.toDomain(): FavoriteFlight = FavoriteFlight(
    id = id,
    departureCode = departureCode,
    destinationCode = destinationCode,
)
