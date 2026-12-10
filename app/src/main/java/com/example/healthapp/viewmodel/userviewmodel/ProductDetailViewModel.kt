package com.example.healthapp.viewmodel.userviewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.data.model.Product
import com.example.healthapp.data.repository.CartManager
import com.example.healthapp.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductDetailUiState(
    val product: Product? = null,
    val loading: Boolean = true,
    val error: String? = null
)

class ProductDetailViewModel @JvmOverloads constructor(
    savedStateHandle: SavedStateHandle,   // rotadaki {id} değerini taşır
    private val productRepo: ProductRepository = ProductRepository()
) : ViewModel() {

    private val productId: String = savedStateHandle["id"] ?: ""

    private val _state = MutableStateFlow(ProductDetailUiState())
    val state: StateFlow<ProductDetailUiState> = _state.asStateFlow()

    init { loadProduct() }

    private fun loadProduct() {
        if (productId.isBlank()) {
            _state.update { it.copy(loading = false, error = "Ürün bulunamadı") }
            return
        }
        viewModelScope.launch {
            try {
                val product = productRepo.getProduct(productId)
                if (product == null) {
                    _state.update { it.copy(loading = false, error = "Ürün bulunamadı") }
                } else {
                    _state.update { it.copy(product = product, loading = false) }
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = "Ürün yüklenemedi") }
            }
        }
    }

    // Eklenebildiyse true, stok yetersizse false
    fun addToCart(): Boolean {
        val product = _state.value.product ?: return false
        return CartManager.add(product)
    }
}
