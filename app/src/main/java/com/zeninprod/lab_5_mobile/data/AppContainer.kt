package com.zeninprod.lab_5_mobile.data

import android.content.Context
import com.zeninprod.lab_5_mobile.data.local.FlightSearchDatabase
import com.zeninprod.lab_5_mobile.data.preferences.SearchPreferences
import com.zeninprod.lab_5_mobile.data.repository.RoomFlightSearchRepository
import com.zeninprod.lab_5_mobile.domain.repository.FlightSearchRepository

class AppContainer(context: Context) {
    private val database = FlightSearchDatabase.getInstance(context)

    val flightSearchRepository: FlightSearchRepository =
        RoomFlightSearchRepository(database.flightSearchDao())

    val searchPreferences = SearchPreferences(context)
}
