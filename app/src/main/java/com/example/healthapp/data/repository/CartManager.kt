package com.example.healthapp.data.repository

import androidx.room.util.copy
import com.example.healthapp.data.model.CartItem
import com.example.healthapp.data.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Sepet bellekte tutulur, Firestore'a yazılmaz. Sipariş verilince OrderItem'a çevrilir.
object CartManager {
    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    // Stok sınırını aşmadan ekler. Eklenemezse false döner.
    fun add(product: Product): Boolean {
        val current = _items.value.firstOrNull { it.product.id == product.id }
        val newQty = (current?.quantity ?: 0) + 1
        if (newQty > product.stock) return false

        _items.update { list ->
            if (current == null) list + CartItem(product, 1)
            else list.map { if (it.product.id == product.id) it.copy(quantity = newQty) else it }
        }
        return true
    }

    fun decrease(productId: String) {
        _items.update { list ->
            list.mapNotNull {
                if (it.product.id != productId) it
                else if (it.quantity > 1) it.copy(quantity = it.quantity - 1)
                else null
            }
        }
    }

    fun remove(productId: String) {
        _items.update { list -> list.filter { it.product.id != productId } }
    }

    fun clear() { _items.value = emptyList() }

    fun total(): Double = _items.value.sumOf { it.total }
}