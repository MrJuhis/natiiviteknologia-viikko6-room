package com.example.kotlinperusteet.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlinperusteet.data.RetrofitInstance
import com.example.kotlinperusteet.data.local.AppDatabase
import com.example.kotlinperusteet.data.repository.WeatherRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class WeatherUiState(
    val city: String = "",
    val temperature: String = "",
    val feelsLike: String = "",
    val description: String = "",
    val timestamp: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherViewModel(application: Application)
    : AndroidViewModel(application) {

    var uiState by mutableStateOf(WeatherUiState())
        private set

    private val dao =
        AppDatabase.getDatabase(application).weatherDao()

    private val repository =
        WeatherRepository(dao, RetrofitInstance.weatherApi)

    fun updateCity(newCity: String) {
        uiState = uiState.copy(city = newCity)
    }

    fun fetchWeather() {

        if (uiState.city.isBlank()) {
            uiState = uiState.copy(error = "Invalid city name")
            return
        }

        viewModelScope.launch {

            uiState = uiState.copy(isLoading = true)

            repository.refreshWeatherIfNeeded(uiState.city)

            repository.getWeather(uiState.city)
                .collectLatest { weather ->

                    if (weather != null) {
                        uiState = uiState.copy(
                            temperature = "${weather.temperature} °C",
                            description = weather.description,
                            timestamp = weather.timestamp.toString(),
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }
}
