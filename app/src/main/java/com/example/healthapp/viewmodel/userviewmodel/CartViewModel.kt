package com.example.healthapp.viewmodel.userviewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.data.model.CartItem
import com.example.healthapp.data.model.Order
import com.example.healthapp.data.model.OrderItem
import com.example.healthapp.data.repository.AuthRepository
import com.example.healthapp.data.repository.CartManager
import com.example.healthapp.data.repository.OrderRepository
import com.example.healthapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val totalCount: Int = 0,
    val totalPrice: Double = 0.0,
    val ordering: Boolean = false,
    val error: String? = null,
    val orderPlaced: Boolean = false
)

class CartViewModel(
    private val authRepo: AuthRepository = AuthRepository(),
    private val userRepo: UserRepository = UserRepository(),
    private val orderRepo: OrderRepository = OrderRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(CartUiState())
    val state: StateFlow<CartUiState> = _state.asStateFlow()

    init {
        // Sepet değiştikçe liste, adet ve toplam kendiliğinden güncellenir
        viewModelScope.launch {
            CartManager.items.collect { items ->
                _state.update {
                    it.copy(
                        items = items,
                        totalCount = items.sumOf { i -> i.quantity },
                        totalPrice = items.sumOf { i -> i.total }
                    )
                }
            }
        }
    }

    fun increase(item: CartItem) {
        if (!CartManager.add(item.product)) {
            _state.update { it.copy(error = "Stok yetersiz") }
        } else {
            _state.update { it.copy(error = null) }
        }
    }

    fun decrease(productId: String) = CartManager.decrease(productId)

    fun remove(productId: String) = CartManager.remove(productId)

    fun placeOrder() {
        val items = _state.value.items
        val uid = authRepo.currentUserId()
        if (items.isEmpty() || uid == null) return

        viewModelScope.launch {
            _state.update { it.copy(ordering = true, error = null) }
            val user = try { userRepo.getUser(uid) } catch (e: Exception) { null }

            val order = Order(
                userId = uid,
                userName = "${user?.firstName.orEmpty()} ${user?.lastName.orEmpty()}".trim(),
                items = items.map {
                    OrderItem(
                        id = it.product.id,
                        name = it.product.name,
                        price = it.product.price,
                        quantity = it.quantity
                    )
                },
                totalPrice = _state.value.totalPrice,
                status = "pending",
                createdAt = System.currentTimeMillis()
            )

            orderRepo.placeOrder(order)
                .onSuccess {
                    CartManager.clear()
                    _state.update { it.copy(ordering = false, orderPlaced = true) }
                }
                .onFailure { e ->
                    _state.update { it.copy(ordering = false, error = e.message ?: "Sipariş verilemedi") }
                }
        }
    }

    fun consumeOrderPlaced() = _state.update { it.copy(orderPlaced = false) }
}