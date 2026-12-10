package com.example.healthapp.data.repository
import com.example.healthapp.data.remote.CurrentWeather
import com.example.healthapp.data.remote.RetrofitClient
import com.example.healthapp.data.remote.WeatherApi


class WeatherRepository (
    private val api: WeatherApi = RetrofitClient.weatherApi
) {

    suspend fun getCurrentWeather(lat: Double, lon: Double): Result<CurrentWeather> = try {
        val response = api.getCurrent(lat, lon)
        val current = response.current
        if (current != null) Result.success(current)
        else Result.failure(Exception("Hava durumu verisi boş"))
    } catch (e: Exception) {
        Result.failure(e)
    }
}

