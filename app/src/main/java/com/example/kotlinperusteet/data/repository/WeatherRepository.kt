package com.example.kotlinperusteet.data.repository

import com.example.kotlinperusteet.BuildConfig
import com.example.kotlinperusteet.data.WeatherApi
import com.example.kotlinperusteet.data.local.WeatherDao
import com.example.kotlinperusteet.data.model.WeatherEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.minutes

class WeatherRepository(
    private val dao: WeatherDao,
    private val api: WeatherApi
) {

    private val CACHE_TIME = 30.minutes.inWholeMilliseconds

    fun getWeather(city: String): Flow<WeatherEntity?> {
        return dao.getWeather(city)
    }

    suspend fun refreshWeatherIfNeeded(city: String) {

        val cached = dao.getWeather(city).first()

        val now = System.currentTimeMillis()

        val shouldFetch =
            cached == null ||
                    (now - cached.timestamp) > CACHE_TIME

        if (!shouldFetch) return

        val response = api.getCurrentWeather(BuildConfig.WEATHER_API, city)

        if (!response.main.temp.isNaN()) {

            val entity = WeatherEntity(
                city = city,
                temperature = response.main.temp,
                description = response.weather[0].description,
                timestamp = now
            )

            dao.insertWeather(entity)
        }
    }
}
