package com.example.healthapp.viewmodel.userviewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.data.model.Routine
import com.example.healthapp.data.repository.AuthRepository
import com.example.healthapp.data.repository.RoutineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
data class RoutinesUiState(
    val routines: List<Routine> = emptyList(),
    val streak: Int = 0,
    val today: String = LocalDate.now().toString(),   // "2026-12-08"
    val loading: Boolean = true,
    val error: String? = null
)

class RoutineViewModel(
    private val authRepo: AuthRepository = AuthRepository(),
    private val routineRepo: RoutineRepository = RoutineRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(RoutinesUiState())
    val state: StateFlow<RoutinesUiState> = _state.asStateFlow()

    private val uid: String? = authRepo.currentUserId()

    init { observeRoutines() }
    private fun observeRoutines() {
        val userId = uid
        if (userId == null) {
            _state.update { it.copy(loading = false, error = "Oturum bulunamadı") }
            return
        }
        viewModelScope.launch {
            routineRepo.getRoutines(userId)
                .catch { e -> _state.update { it.copy(loading = false, error = "Rutinler yüklenemedi") } }
                .collect { list ->
                    val today = LocalDate.now()
                    _state.update {
                        it.copy(
                            routines = list.sortedBy { r -> r.title },
                            streak = calculateStreak(list, today),
                            today = today.toString(),
                            loading = false,
                            error = null
                        )
                    }
                }
        }
    }
    fun setCompleted(routine: Routine, completed: Boolean) {
        val today = LocalDate.now().toString()
        viewModelScope.launch {
            routineRepo.toggleCompleted(routine.id, today, completed)
                .onFailure { e -> _state.update { it.copy(error = "İşaretleme başarısız") } }
        }
    }

    fun addRoutine(title: String, category: String) {
        val userId = uid ?: return
        if (title.isBlank()) {
            _state.update { it.copy(error = "Rutin adı boş olamaz") }
            return
        }
        viewModelScope.launch {
            routineRepo.addRoutine(
                Routine(userId = userId, title = title.trim(), category = category)
            ).onFailure { _state.update { s -> s.copy(error = "Rutin eklenemedi") } }
        }
    }

    fun deleteRoutine(id: String) {
        viewModelScope.launch {
            routineRepo.deleteRoutine(id)
                .onFailure { _state.update { s -> s.copy(error = "Rutin silinemedi") } }
        }
    }
    private fun calculateStreak(routines: List<Routine>, today: LocalDate): Int {
        val doneDays = routines.flatMap { it.completedDates }.toSet()
        var day = if (today.toString() in doneDays) today else today.minusDays(1)
        var count = 0
        while (day.toString() in doneDays) {
            count++
            day = day.minusDays(1)
        }
        return count
    }
}