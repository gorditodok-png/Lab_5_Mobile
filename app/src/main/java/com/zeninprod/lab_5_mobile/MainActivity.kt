package com.zeninprod.lab_5_mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zeninprod.lab_5_mobile.ui.flightsearch.FlightSearchScreen
import com.zeninprod.lab_5_mobile.ui.flightsearch.FlightSearchViewModel
import com.zeninprod.lab_5_mobile.ui.flightsearch.FlightSearchViewModelFactory
import com.zeninprod.lab_5_mobile.ui.theme.Lab_5_MobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as FlightSearchApplication).appContainer
        val factory = FlightSearchViewModelFactory(
            repository = appContainer.flightSearchRepository,
            searchPreferences = appContainer.searchPreferences,
        )

        enableEdgeToEdge()
        setContent {
            Lab_5_MobileTheme {
                val viewModel: FlightSearchViewModel = viewModel(factory = factory)
                FlightSearchScreen(viewModel = viewModel)
            }
        }
    }
}
