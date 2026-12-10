package com.example.healthapp.viewmodel.userviewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.data.model.Suggestions
import com.example.healthapp.data.remote.CurrentWeather
import com.example.healthapp.data.remote.RetrofitClient
import com.example.healthapp.data.repository.AuthRepository
import com.example.healthapp.data.repository.SuggestionRepository
import com.example.healthapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeUiState(
    val userName: String = "",
    val suggestion: Suggestions? = null,
    val weather: CurrentWeather? = null,
    val weatherError: Boolean = false
)

class HomeViewModel(
    private val authRepo: AuthRepository = AuthRepository(),
    private val userRepo: UserRepository = UserRepository(),
    private val suggestionRepo: SuggestionRepository = SuggestionRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        loadUser()
        loadSuggestion()
        loadWeather()
    }

    private fun loadUser() = viewModelScope.launch {
        try {
            val uid = authRepo.currentUserId() ?: return@launch
            val user = userRepo.getUser(uid)
            _state.update { it.copy(userName = user?.firstName ?: "") }
        } catch (_: Exception) { }
    }

    private fun loadSuggestion() = viewModelScope.launch {
        try {
            val list = suggestionRepo.getSuggestions().first{it.isNotEmpty()}
            if (list.isNotEmpty()) {
                val pick = list[LocalDate.now().dayOfYear % list.size]
                _state.update { it.copy(suggestion = pick) }
            }
        } catch (e: Exception) {
            android.util.Log.e("HomeVM","Öneri Yüklenemedi",e)

        }
    }
    private fun loadWeather() = viewModelScope.launch {
        try {
            // Şimdilik sabit koordinat (İstanbul). İleride GPS'ten alınabilir.
            val response = RetrofitClient.weatherApi.getCurrent(41.01, 28.97)
            _state.update { it.copy(weather = response.current, weatherError = false) }
        } catch (_: Exception) {
            _state.update { it.copy(weatherError = true) }
        }
    }
}
