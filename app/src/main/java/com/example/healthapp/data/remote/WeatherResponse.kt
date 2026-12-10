package com.example.healthapp.data.remote

import com.google.gson.annotations.SerializedName

data class WeatherResponse(val current: CurrentWeather? = null)

data class CurrentWeather(
    @SerializedName("temperature_2m") val temperature: Double = 0.0,
    @SerializedName("weather_code") val weatherCode: Int = 0
)