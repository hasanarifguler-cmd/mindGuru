package com.example.healthapp.viewmodel.userviewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.data.model.Meal
import com.example.healthapp.data.repository.AuthRepository
import com.example.healthapp.data.repository.FoodItem
import com.example.healthapp.data.repository.FoodRepository
import com.example.healthapp.data.repository.MealRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class NutritionUiState(
    val meals: List<Meal> = emptyList(),
    val totalCalories: Int = 0,
    val loading: Boolean = true,
    val error: String? = null,
    // API arama durumu
    val searchResults: List<FoodItem> = emptyList(),
    val searching: Boolean = false,
    val searchError: String? = null
)

class NutritionViewModel(
    private val authRepo: AuthRepository = AuthRepository(),
    private val mealRepo: MealRepository = MealRepository(),
    private val foodRepo: FoodRepository = FoodRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(NutritionUiState())
    val state: StateFlow<NutritionUiState> = _state.asStateFlow()

    private val uid: String? = authRepo.currentUserId()
    private val today: String = LocalDate.now().toString()

    init { observeMeals() }

    private fun observeMeals() {
        val userId = uid
        if (userId == null) {
            _state.update { it.copy(loading = false, error = "Oturum bulunamadı") }
            return
        }
        viewModelScope.launch {
            mealRepo.getMeals(userId, today)
                .catch { _state.update { it.copy(loading = false, error = "Öğünler yüklenemedi") } }
                .collect { list ->
                    _state.update {
                        it.copy(
                            meals = list,
                            totalCalories = list.sumOf { m -> m.calories },
                            loading = false,
                            error = null
                        )
                    }
                }
        }
    }

    // Open Food Facts'te yiyecek ara
    fun search(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(searching = true, searchError = null) }
            foodRepo.search(query)
                .onSuccess { list ->
                    _state.update {
                        it.copy(
                            searching = false,
                            searchResults = list,
                            searchError = if (list.isEmpty()) "Sonuç bulunamadı" else null
                        )
                    }
                }
                .onFailure {
                    _state.update { it.copy(searching = false, searchError = "Arama başarısız, bağlantınızı kontrol edin") }
                }
        }
    }

    fun clearSearch() = _state.update { it.copy(searchResults = emptyList(), searchError = null) }

    // API sonucundan ekle: kalori 100 g değerinden gramaja göre hesaplanır
    fun addFromFood(type: String, food: FoodItem, grams: Int) {
        val kcal = food.kcalPer100g * grams / 100
        addMeal(type, food.name, kcal, food.imageUrl)
    }

    // API'siz, elle ekleme
    fun addManual(type: String, name: String, calories: Int) {
        if (name.isBlank() || calories < 0) {
            _state.update { it.copy(error = "Ad ve kalori geçerli olmalı") }
            return
        }
        addMeal(type, name.trim(), calories, "")
    }

    private fun addMeal(type: String, name: String, calories: Int, imageUrl: String) {
        val userId = uid ?: return
        viewModelScope.launch {
            mealRepo.addMeal(
                Meal(
                    userId = userId, type = type, name = name,
                    calories = calories, date = today, imageUrl = imageUrl
                )
            ).onFailure { _state.update { it.copy(error = "Öğün eklenemedi") } }
        }
    }

    fun deleteMeal(id: String) {
        viewModelScope.launch {
            mealRepo.deleteMeal(id)
                .onFailure { _state.update { it.copy(error = "Öğün silinemedi") } }
        }
    }
}