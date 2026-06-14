package com.example.a212764_aniqah_drnazatul_project2.network
import com.google.gson.annotations.SerializedName

// This maps the specific parts of the OpenWeatherMap JSON response into clean Kotlin objects
data class WeatherResponse(
    @SerializedName("main") val main: MainData,
    @SerializedName("weather") val weatherDescription: List<WeatherDescription>,
    @SerializedName("wind") val wind: WindData,
    @SerializedName("name") val cityName: String
)

data class MainData(
    @SerializedName("temp") val temperature: Double,
    @SerializedName("humidity") val humidity: Int
)

data class WeatherDescription(
    @SerializedName("main") val mainCondition: String,
    @SerializedName("description") val detailedDescription: String
)

data class WindData(
    @SerializedName("speed") val speed: Double
)