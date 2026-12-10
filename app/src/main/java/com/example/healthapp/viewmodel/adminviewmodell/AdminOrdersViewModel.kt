package com.example.healthapp.viewmodel.adminviewmodell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.data.model.Order
import com.example.healthapp.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminOrdersUiState(
    val orders: List<Order> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val message: String? = null
)

class AdminOrdersViewModel(
    private val repo: OrderRepository = OrderRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(AdminOrdersUiState())
    val state: StateFlow<AdminOrdersUiState> = _state.asStateFlow()

    init {
        // Tüm siparişler canlı dinlenir, en yeni en üstte
        viewModelScope.launch {
            repo.getAllOrders()
                .catch { _state.update { it.copy(loading = false, error = "Siparişler yüklenemedi") } }
                .collect { list ->
                    _state.update {
                        it.copy(orders = list.sortedByDescending { o -> o.createdAt }, loading = false)
                    }
                }
        }
    }

    private fun ok(msg: String) = _state.update { it.copy(message = msg, error = null) }
    private fun fail(msg: String) = _state.update { it.copy(error = msg, message = null) }

    fun updateStatus(id: String, status: String) {
        if (id.isBlank()) return fail("Id boş olamaz")
        if (_state.value.orders.none { it.id == id.trim() }) return fail("Bu id ile sipariş bulunamadı")
        viewModelScope.launch {
            repo.updateStatus(id.trim(), status)
                .onSuccess { ok("Sipariş durumu güncellendi") }
                .onFailure { fail("Güncelleme başarısız") }
        }
    }

    fun delete(id: String) {
        if (id.isBlank()) return fail("Id boş olamaz")
        if (_state.value.orders.none { it.id == id.trim() }) return fail("Bu id ile sipariş bulunamadı")
        viewModelScope.launch {
            repo.deleteOrder(id.trim())
                .onSuccess { ok("Sipariş silindi") }
                .onFailure { fail("Silme başarısız") }
        }
    }
}