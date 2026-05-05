package com.zeninprod.lab_5_mobile.ui.flightsearch

import com.zeninprod.lab_5_mobile.domain.model.Airport
import com.zeninprod.lab_5_mobile.domain.model.FavoriteFlight
import com.zeninprod.lab_5_mobile.domain.model.Flight

data class FlightSearchUiState(
    val searchQuery: String = "",
    val selectedDepartureCode: String? = null,
    val suggestions: List<Airport> = emptyList(),
    val flights: List<Flight> = emptyList(),
    val favorites: List<FavoriteFlight> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
