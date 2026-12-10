package com.example.healthapp.ui.screens.userScreens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.healthapp.data.model.Product
import com.example.healthapp.ui.components.BackTopBar
import com.example.healthapp.ui.components.ProductImage
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.viewmodel.userviewmodel.ProductDetailUiState
import com.example.healthapp.viewmodel.userviewmodel.ProductDetailViewModel

@Composable
fun ProductDetailScreen(
    navController: NavController,
    viewModel: ProductDetailViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    ProductDetailContent(
        state = state,
        onBack = { navController.popBackStack() },
        onAddToCart = {
            val ok = viewModel.addToCart()
            Toast.makeText(
                context,
                if (ok) "Sepete eklendi" else "Stok yetersiz",
                Toast.LENGTH_SHORT
            ).show()
        }
    )
}

@Composable
fun ProductDetailContent(
    state: ProductDetailUiState,
    onBack: () -> Unit,
    onAddToCart: () -> Unit
) {
    Scaffold(
        topBar = { BackTopBar("Ürün Detayı", onBack) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            val product = state.product
            when {
                state.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.error != null -> Text(
                    state.error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
                product != null -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProductImage(
                        base64 = product.imageBase64,
                        modifier = Modifier.fillMaxWidth().height(260.dp)
                    )
                    Text(product.name, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "%.2f ₺".format(product.price),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        if (product.stock > 0) "Stokta: ${product.stock} adet" else "Stokta yok",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (product.stock > 0) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.error
                    )
                    Text(
                        product.description.ifBlank { "Açıklama yok" },
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onAddToCart,
                        enabled = product.stock > 0,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text(if (product.stock > 0) "Sepete Ekle" else "Tükendi")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductDetailPreview() {
    HealthAppTheme {
        ProductDetailContent(
            state = ProductDetailUiState(
                product = Product(
                    id = "1", name = "C Vitamini 1000 mg",
                    description = "Bağışıklığı destekleyen 60 tablet.",
                    price = 129.9, stock = 20
                ),
                loading = false
            ),
            onBack = {}, onAddToCart = {}
        )
    }
}