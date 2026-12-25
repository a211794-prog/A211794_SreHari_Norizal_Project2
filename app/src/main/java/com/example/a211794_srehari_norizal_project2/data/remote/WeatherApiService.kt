package com.example.a211794_srehari_norizal_project2.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    // Live public REST API (Open-Meteo — no API key required)
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double = 2.9213,
        @Query("longitude") longitude: Double = 101.7805,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,rain,weather_code",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse
}
