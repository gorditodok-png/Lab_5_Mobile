package com.zeninprod.lab_5_mobile.ui.flightsearch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.zeninprod.lab_5_mobile.data.preferences.SearchPreferences
import com.zeninprod.lab_5_mobile.domain.repository.FlightSearchRepository

class FlightSearchViewModelFactory(
    private val repository: FlightSearchRepository,
    private val searchPreferences: SearchPreferences,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FlightSearchViewModel::class.java)) {
            return FlightSearchViewModel(repository, searchPreferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
