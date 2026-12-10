package com.example.healthapp.viewmodel.userviewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.data.model.Product
import com.example.healthapp.data.repository.CartManager
import com.example.healthapp.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoreUiState(
    val products: List<Product> = emptyList(),
    val cartCount: Int = 0,
    val loading: Boolean = true,
    val error: String? = null
)

class StoreViewModel(
    private val productRepo: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(StoreUiState())
    val state: StateFlow<StoreUiState> = _state.asStateFlow()

    init {
        observeProducts()
        observeCart()
    }

    private fun observeProducts() {
        viewModelScope.launch {
            productRepo.getProductsForSale()
                .catch { _state.update { it.copy(loading = false, error = "Ürünler yüklenemedi") } }
                .collect { list ->
                    _state.update { it.copy(products = list, loading = false, error = null) }
                }
        }
    }

    // Sepetteki toplam adet, ikon rozeti için
    private fun observeCart() {
        viewModelScope.launch {
            CartManager.items.collect { items ->
                _state.update { it.copy(cartCount = items.sumOf { i -> i.quantity }) }
            }
        }
    }

    // Eklenebildiyse true döner (stok yetersizse false)
    fun addToCart(product: Product): Boolean = CartManager.add(product)
}
