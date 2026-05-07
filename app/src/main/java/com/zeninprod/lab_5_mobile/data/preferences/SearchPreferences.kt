package com.zeninprod.lab_5_mobile.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore by preferencesDataStore(name = "flight_search_preferences")

class SearchPreferences(context: Context) {
    private val dataStore = context.applicationContext.dataStore

    val savedDepartureCode: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw exception
        }
        .map { preferences -> preferences[SEARCH_QUERY].orEmpty() }

    suspend fun saveDepartureCode(iataCode: String) {
        dataStore.edit { preferences ->
            if (iataCode.isBlank()) {
                preferences.remove(SEARCH_QUERY)
            } else {
                preferences[SEARCH_QUERY] = iataCode.uppercase()
            }
        }
    }

    private companion object {
        val SEARCH_QUERY = stringPreferencesKey("last_departure_code")
    }
}
