package com.zeninprod.lab_5_mobile.data.local

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightSearchDao {
    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code LIKE '%' || :query || '%'
           OR name LIKE '%' || :query || '%'
        ORDER BY passengers DESC
        LIMIT 25
        """
    )
    fun searchAirports(query: String): Flow<List<AirportEntity>>

    @Query("SELECT * FROM airport WHERE iata_code = :iataCode LIMIT 1")
    suspend fun getAirportByCode(iataCode: String): AirportEntity?

    @Query(
        """
        SELECT
            departure.iata_code AS departure_code,
            departure.name AS departure_name,
            destination.iata_code AS destination_code,
            destination.name AS destination_name,
            favorite.id IS NOT NULL AS is_favorite
        FROM airport AS departure
        JOIN airport AS destination ON destination.iata_code != departure.iata_code
        LEFT JOIN favorite ON favorite.departure_code = departure.iata_code
            AND favorite.destination_code = destination.iata_code
        WHERE departure.iata_code = :departureCode
        ORDER BY destination.passengers DESC
        """
    )
    fun getFlightsFrom(departureCode: String): Flow<List<FlightSearchResult>>

    @Query(
        """
        SELECT id, departure_code, destination_code
        FROM favorite
        ORDER BY departure_code ASC, destination_code ASC
        """
    )
    fun getFavoriteFlights(): Flow<List<FavoriteRouteResult>>

    @Query(
        """
        INSERT INTO favorite (departure_code, destination_code)
        SELECT :departureCode, :destinationCode
        WHERE NOT EXISTS (
            SELECT 1 FROM favorite
            WHERE departure_code = :departureCode
              AND destination_code = :destinationCode
        )
        """
    )
    suspend fun addFavorite(departureCode: String, destinationCode: String)

    @Query(
        """
        DELETE FROM favorite
        WHERE departure_code = :departureCode
          AND destination_code = :destinationCode
        """
    )
    suspend fun removeFavorite(departureCode: String, destinationCode: String)
}
