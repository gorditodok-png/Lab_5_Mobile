package com.zeninprod.lab_5_mobile.ui.flightsearch

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zeninprod.lab_5_mobile.domain.model.Airport
import com.zeninprod.lab_5_mobile.domain.model.FavoriteFlight
import com.zeninprod.lab_5_mobile.domain.model.Flight

@Composable
fun FlightSearchScreen(
    viewModel: FlightSearchViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.dismissError()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        FlightSearchContent(
            uiState = uiState,
            onQueryChange = viewModel::onQueryChange,
            onSubmitSearch = viewModel::submitSearch,
            onAirportClick = viewModel::selectAirport,
            onToggleFavorite = viewModel::toggleFavorite,
            onRemoveFavorite = viewModel::removeFavorite,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
private fun FlightSearchContent(
    uiState: FlightSearchUiState,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onAirportClick: (Airport) -> Unit,
    onToggleFavorite: (String, String, Boolean) -> Unit,
    onRemoveFavorite: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                text = "Поиск рейсов",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(16.dp))
            SearchField(
                query = uiState.searchQuery,
                onQueryChange = onQueryChange,
                onSubmitSearch = onSubmitSearch,
            )
            Spacer(Modifier.height(12.dp))

            when {
                uiState.isLoading -> LoadingState()
                uiState.searchQuery.isNotBlank() && uiState.selectedDepartureCode == null ->
                    AirportSuggestions(
                        suggestions = uiState.suggestions,
                        hasQuery = uiState.searchQuery.isNotBlank(),
                        onAirportClick = onAirportClick,
                    )
                uiState.selectedDepartureCode != null ->
                    FlightResults(
                        departureCode = uiState.selectedDepartureCode,
                        flights = uiState.flights,
                        onToggleFavorite = onToggleFavorite,
                    )
                else ->
                    FavoriteResults(
                        favorites = uiState.favorites,
                        onRemoveFavorite = onRemoveFavorite,
                    )
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text("Код IATA или название аэропорта") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Очистить")
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
    )
}

@Composable
private fun AirportSuggestions(
    suggestions: List<Airport>,
    hasQuery: Boolean,
    onAirportClick: (Airport) -> Unit,
) {
    if (suggestions.isEmpty() && hasQuery) {
        EmptyState("Нет подходящих аэропортов")
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        items(suggestions, key = { it.id }) { airport ->
            ListItem(
                headlineContent = {
                    Text(
                        text = "${airport.iataCode} - ${airport.name}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                supportingContent = {
                    Text("Пассажиров в год: ${airport.passengers}")
                },
                leadingContent = {
                    Icon(Icons.Default.FlightTakeoff, contentDescription = null)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAirportClick(airport) },
            )
        }
    }
}

@Composable
private fun FlightResults(
    departureCode: String,
    flights: List<Flight>,
    onToggleFavorite: (String, String, Boolean) -> Unit,
) {
    Text(
        text = "Рейсы из $departureCode",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(8.dp))

    if (flights.isEmpty()) {
        EmptyState("Для выбранного аэропорта нет рейсов")
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        items(flights, key = { "${it.departureCode}-${it.destinationCode}" }) { flight ->
            FlightCard(
                flight = flight,
                onFavoriteClick = {
                    onToggleFavorite(
                        flight.departureCode,
                        flight.destinationCode,
                        flight.isFavorite,
                    )
                },
            )
        }
    }
}

@Composable
private fun FlightCard(
    flight: Flight,
    onFavoriteClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Рейс ${flight.departureCode}-${flight.destinationCode}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${flight.destinationCode} - ${flight.destinationName}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Отправление: ${flight.departureCode} - ${flight.departureName}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onFavoriteClick, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = if (flight.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (flight.isFavorite) "Удалить из избранного" else "Добавить в избранное",
                    tint = if (flight.isFavorite) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun FavoriteResults(
    favorites: List<FavoriteFlight>,
    onRemoveFavorite: (String, String) -> Unit,
) {
    Text(
        text = "Избранные рейсы",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(8.dp))

    if (favorites.isEmpty()) {
        EmptyState("Пока нет избранных рейсов")
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        items(favorites, key = { it.id }) { favorite ->
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${favorite.departureCode} -> ${favorite.destinationCode}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Сохраненное направление",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    IconButton(
                        onClick = {
                            onRemoveFavorite(
                                favorite.departureCode,
                                favorite.destinationCode,
                            )
                        },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = "Удалить из избранного",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
