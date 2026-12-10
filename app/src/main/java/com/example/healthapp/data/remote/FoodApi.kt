package com.example.healthapp.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

data class FoodSearchResponse(val products: List<FoodProduct> = emptyList())

data class FoodProduct(
    @SerializedName("product_name") val name: String? = null,
    @SerializedName("image_small_url") val imageUrl: String? = null,
    val nutriments: Nutriments? = null
)

data class Nutriments(
    @SerializedName("energy-kcal_100g") val kcalPer100g: Double? = null
)

interface FoodApi {
    @GET("cgi/search.pl")
    suspend fun search(
        @Query("search_terms") query: String,
        @Query("search_simple") simple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("page_size") pageSize: Int = 10,
        @Query("fields") fields: String = "product_name,nutriments,image_small_url"
    ): FoodSearchResponse
}