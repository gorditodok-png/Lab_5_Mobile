package com.zeninprod.lab_5_mobile.ui.flightsearch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeninprod.lab_5_mobile.data.preferences.SearchPreferences
import com.zeninprod.lab_5_mobile.domain.model.Airport
import com.zeninprod.lab_5_mobile.domain.repository.FlightSearchRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class FlightSearchViewModel(
    private val repository: FlightSearchRepository,
    private val searchPreferences: SearchPreferences,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedDepartureCode = MutableStateFlow<String?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val suggestions = query
        .debounce(250)
        .distinctUntilChanged()
        .flatMapLatest { currentQuery ->
            val selectedCode = selectedDepartureCode.value
            if (currentQuery.isBlank() || selectedCode == currentQuery.uppercase()) {
                emptyFlow()
            } else {
                repository.searchAirports(currentQuery)
            }
        }
        .catch {
            errorMessage.value = "Не удалось прочитать аэропорты из базы данных"
            emit(emptyList())
        }
        .onStart { emit(emptyList()) }

    private val flights = selectedDepartureCode
        .flatMapLatest { departureCode ->
            if (departureCode == null) emptyFlow() else repository.flightsFrom(departureCode)
        }
        .catch {
            errorMessage.value = "Не удалось загрузить список рейсов"
            emit(emptyList())
        }
        .onStart { emit(emptyList()) }

    private val favorites = repository.favoriteFlights()
        .catch {
            errorMessage.value = "Не удалось загрузить избранные рейсы"
            emit(emptyList())
        }
        .onStart { emit(emptyList()) }

    private val contentState = combine(
        query,
        selectedDepartureCode,
        suggestions,
        flights,
        favorites,
    ) { searchQuery, selectedCode, airportSuggestions, flightItems, favoriteItems ->
        FlightSearchUiState(
            searchQuery = searchQuery,
            selectedDepartureCode = selectedCode,
            suggestions = airportSuggestions,
            flights = flightItems,
            favorites = favoriteItems,
            isLoading = false,
        )
    }

    val uiState = combine(contentState, errorMessage) { state, error ->
        state.copy(errorMessage = error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FlightSearchUiState(),
    )

    init {
        viewModelScope.launch {
            searchPreferences.savedDepartureCode.collect { savedCode ->
                if (savedCode.isNotBlank() && query.value.isBlank()) {
                    query.value = savedCode
                    selectedDepartureCode.value = savedCode
                }
            }
        }
    }

    fun onQueryChange(value: String) {
        query.value = value
        errorMessage.value = null
        if (value.isBlank()) {
            selectedDepartureCode.value = null
            viewModelScope.launch { searchPreferences.saveDepartureCode("") }
        } else if (selectedDepartureCode.value != value.uppercase()) {
            selectedDepartureCode.value = null
        }
    }

    fun selectAirport(airport: Airport) {
        val code = airport.iataCode.uppercase()
        query.value = code
        selectedDepartureCode.value = code
        errorMessage.value = null
        viewModelScope.launch { searchPreferences.saveDepartureCode(code) }
    }

    fun submitSearch() {
        val requestedCode = query.value.trim().uppercase()
        if (requestedCode.isBlank()) {
            selectedDepartureCode.value = null
            viewModelScope.launch { searchPreferences.saveDepartureCode("") }
            return
        }

        viewModelScope.launch {
            val airport = repository.findAirportByCode(requestedCode)
            if (airport == null) {
                errorMessage.value = "Аэропорт с кодом $requestedCode не найден"
            } else {
                selectAirport(airport)
            }
        }
    }

    fun toggleFavorite(departureCode: String, destinationCode: String, isFavorite: Boolean) {
        viewModelScope.launch {
            if (isFavorite) {
                repository.removeFavorite(departureCode, destinationCode)
            } else {
                repository.addFavorite(departureCode, destinationCode)
            }
        }
    }

    fun removeFavorite(departureCode: String, destinationCode: String) {
        viewModelScope.launch {
            repository.removeFavorite(departureCode, destinationCode)
        }
    }

    fun dismissError() {
        errorMessage.value = null
    }

}
