package com.example.a211794_srehari_norizal_project2.data.remote

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timezone: String = "",
    val current: CurrentWeather = CurrentWeather()
)

data class CurrentWeather(
    val time: String = "",
    @SerializedName("temperature_2m")
    val temperatureCelsius: Double = 0.0,
    @SerializedName("relative_humidity_2m")
    val humidityPercent: Int = 0,
    @SerializedName("wind_speed_10m")
    val windSpeedKmh: Double = 0.0,
    val rain: Double = 0.0,
    @SerializedName("weather_code")
    val weatherCode: Int = 0
)

data class AcousticLocationPreset(
    val label: String,
    val area: String,
    val latitude: Double,
    val longitude: Double
)

object AcousticLocationPresets {
    val ALL = listOf(
        AcousticLocationPreset("UKM Bangi", "Selangor", 2.9213, 101.7805),
        AcousticLocationPreset("Bukit Mertajam", "Penang", 5.3630, 100.4667),
        AcousticLocationPreset("Suria KLCC", "Kuala Lumpur", 3.1579, 101.7116)
    )
}

data class AmbientNoiseGuidance(
    val level: String,
    val conditionLabel: String,
    val estimatedAmbientDb: Int,
    val recommendedMaxVolumeDb: Int,
    val advice: String
)

object AmbientGuidanceMapper {
    fun weatherDescription(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Fog / Mist"
        51, 53, 55 -> "Drizzle"
        61, 63, 65 -> "Rain"
        80, 81, 82 -> "Rain Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Mixed Weather"
    }

    fun evaluate(current: CurrentWeather): AmbientNoiseGuidance {
        val wind = current.windSpeedKmh
        val rain = current.rain
        val condition = weatherDescription(current.weatherCode)

        return when {
            rain >= 2.0 || current.weatherCode in listOf(65, 82, 95, 96, 99) || wind >= 22.0 ->
                AmbientNoiseGuidance(
                    level = "HIGH",
                    conditionLabel = condition,
                    estimatedAmbientDb = 72,
                    recommendedMaxVolumeDb = 78,
                    advice = "Heavy rain or strong wind increases outdoor masking noise. Use passive-isolating IEM tips and avoid turning volume past 78 dB."
                )
            rain > 0.0 || wind >= 12.0 || current.weatherCode in listOf(51, 53, 55, 61, 63, 80, 81) ->
                AmbientNoiseGuidance(
                    level = "MODERATE",
                    conditionLabel = condition,
                    estimatedAmbientDb = 60,
                    recommendedMaxVolumeDb = 80,
                    advice = "Breezy or light-rain conditions can tempt listeners to boost volume. Cap playback at 80 dB and take a 5-minute break every hour."
                )
            else ->
                AmbientNoiseGuidance(
                    level = "LOW",
                    conditionLabel = condition,
                    estimatedAmbientDb = 45,
                    recommendedMaxVolumeDb = 75,
                    advice = "Calm outdoor acoustics detected. Ideal for low-volume hi-res listening with low ear fatigue."
                )
        }
    }
}
