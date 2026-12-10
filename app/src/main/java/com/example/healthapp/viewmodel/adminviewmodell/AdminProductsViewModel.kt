package com.example.healthapp.viewmodel.adminviewmodell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.data.model.Product
import com.example.healthapp.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminProductsUiState(
    val products: List<Product> = emptyList(),
    val searchResult: Product? = null,
    val searched: Boolean = false,
    val loading: Boolean = true,
    val error: String? = null,
    val message: String? = null
)

class AdminProductsViewModel(
    private val repo: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(AdminProductsUiState())
    val state: StateFlow<AdminProductsUiState> = _state.asStateFlow()

    init {
        // Admin tüm ürünleri görür (satışta olmayanlar dahil), canlı dinlenir
        viewModelScope.launch {
            repo.getAllProducts()
                .catch { _state.update { it.copy(loading = false, error = "Ürünler yüklenemedi") } }
                .collect { list ->
                    _state.update { it.copy(products = list.sortedBy { p -> p.name }, loading = false) }
                }
        }
    }

    private fun ok(msg: String) = _state.update { it.copy(message = msg, error = null) }
    private fun fail(msg: String) = _state.update { it.copy(error = msg, message = null) }

    fun search(id: String) {
        val found = _state.value.products.firstOrNull { it.id == id.trim() }
        _state.update { it.copy(searchResult = found, searched = true, error = null, message = null) }
    }

    fun add(name: String, description: String, price: String, stock: String, imageBase64: String) {
        val p = price.replace(',', '.').toDoubleOrNull()
        val s = stock.toIntOrNull()
        when {
            name.isBlank() -> return fail("Ürün adı boş olamaz")
            p == null || p < 0 -> return fail("Geçerli bir fiyat girin")
            s == null || s < 0 -> return fail("Geçerli bir stok girin")
        }
        viewModelScope.launch {
            repo.addProduct(
                Product(
                    name = name.trim(), description = description.trim(),
                    price = p, stock = s, imageBase64 = imageBase64,
                    forSale = s > 0   // stok yoksa satışa açılmaz
                )
            ).onSuccess { ok("Ürün eklendi") }
                .onFailure { fail("Ürün eklenemedi") }
        }
    }

    // Boş bırakılan alanlar değişmez; fotoğraf seçildiyse değişir
    fun update(id: String, name: String, price: String, stock: String, description: String, imageBase64: String?) {
        val old = _state.value.products.firstOrNull { it.id == id.trim() }
            ?: return fail("Bu id ile ürün bulunamadı")
        val newPrice = if (price.isBlank()) old.price else price.replace(',', '.').toDoubleOrNull()
        val newStock = if (stock.isBlank()) old.stock else stock.toIntOrNull()
        if (newPrice == null || newPrice < 0) return fail("Geçerli bir fiyat girin")
        if (newStock == null || newStock < 0) return fail("Geçerli bir stok girin")

        val updated = old.copy(
            name = name.ifBlank { old.name },
            description = description.ifBlank { old.description },
            price = newPrice,
            stock = newStock,
            imageBase64 = imageBase64 ?: old.imageBase64,
            forSale = if (newStock == 0) false else old.forSale   // stok bitince satıştan kalkar
        )
        viewModelScope.launch {
            repo.updateProduct(updated)
                .onSuccess { ok("Ürün güncellendi") }
                .onFailure { fail("Güncelleme başarısız") }
        }
    }

    fun delete(id: String) {
        if (_state.value.products.none { it.id == id.trim() }) return fail("Bu id ile ürün bulunamadı")
        viewModelScope.launch {
            repo.deleteProduct(id.trim())
                .onSuccess { ok("Ürün silindi"); _state.update { it.copy(searchResult = null) } }
                .onFailure { fail("Silme başarısız") }
        }
    }

    // Satışa sunma / kaldırma: stok yoksa satışa açılamaz
    fun setForSale(product: Product, forSale: Boolean) {
        if (forSale && product.stock <= 0) return fail("Stoğu olmayan ürün satışa açılamaz")
        viewModelScope.launch {
            repo.setForSale(product.id, forSale)
                .onSuccess { ok(if (forSale) "Ürün satışa açıldı" else "Ürün satıştan kaldırıldı") }
                .onFailure { fail("İşlem başarısız") }
        }
    }
}