package com.example.healthapp.data.repository

import com.example.healthapp.data.remote.FoodApi
import com.example.healthapp.data.remote.RetrofitClient

// Ekranda kullanılan sade yiyecek bilgisi
data class FoodItem(val name: String, val kcalPer100g: Int, val imageUrl: String)

class FoodRepository(
    private val api: FoodApi = RetrofitClient.foodApi
) {
    suspend fun search(query: String): Result<List<FoodItem>> = try {
        val items = api.search(query.trim()).products.mapNotNull { p ->
            val name = p.name?.takeIf { it.isNotBlank() }
            val kcal = p.nutriments?.kcalPer100g
            if (name == null || kcal == null) null
            else FoodItem(name, kcal.toInt(), p.imageUrl.orEmpty())
        }
        Result.success(items)
    } catch (e: Exception) {
        Result.failure(e)
    }
}