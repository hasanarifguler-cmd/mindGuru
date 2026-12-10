package com.example.healthapp.ui.screens.userScreens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.healthapp.data.model.Product
import com.example.healthapp.ui.components.ProductImage
import com.example.healthapp.ui.navigation.Routes
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.viewmodel.userviewmodel.StoreUiState
import com.example.healthapp.viewmodel.userviewmodel.StoreViewModel

@Composable
fun StoreScreen(
    navController: NavController,
    viewModel: StoreViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    StoreContent(
        state = state,
        onCartClick = { navController.navigate(Routes.CART) },
        onProductClick = { product -> navController.navigate("product/${product.id}") },
        onAddToCart = { product ->
            val ok = viewModel.addToCart(product)
            Toast.makeText(
                context,
                if (ok) "Sepete eklendi" else "Stok yetersiz",
                Toast.LENGTH_SHORT
            ).show()
        }
    )
}

@Composable
fun StoreContent(
    state: StoreUiState,
    onCartClick: () -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        // Üst başlık: "Mağaza" + sepet simgesi (taslaktaki gibi)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Mağaza",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onCartClick) {
                BadgedBox(badge = {
                    if (state.cartCount > 0) Badge { Text("${state.cartCount}") }
                }) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Sepet")
                }
            }
        }

        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(state.error, color = MaterialTheme.colorScheme.error)
            }
            state.products.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Şu an satışta ürün yok")
            }
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.products, key = { it.id }) { product ->
                    ProductCard(product, onProductClick, onAddToCart)
                }
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    onClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    Card(Modifier.fillMaxWidth().clickable { onClick(product) }) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ProductImage(
                base64 = product.imageBase64,
                modifier = Modifier.fillMaxWidth().height(110.dp)
            )
            Text(
                product.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "%.2f ₺".format(product.price),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = { onAddToCart(product) },
                enabled = product.stock > 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (product.stock > 0) "Sepete ekle" else "Tükendi")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StorePreview() {
    HealthAppTheme {
        StoreContent(
            state = StoreUiState(
                products = listOf(
                    Product(id = "1", name = "C Vitamini 1000 mg", price = 129.9, stock = 20),
                    Product(id = "2", name = "Yoga Matı", price = 349.0, stock = 5),
                    Product(id = "3", name = "Badem (500 g)", price = 189.5, stock = 0),
                    Product(id = "4", name = "Su Matarası", price = 89.0, stock = 12)
                ),
                cartCount = 2,
                loading = false
            ),
            onCartClick = {}, onProductClick = {}, onAddToCart = {}
        )
    }
}