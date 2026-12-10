package com.example.healthapp.ui.screens.userScreens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.healthapp.data.model.CartItem
import com.example.healthapp.data.model.Product
import com.example.healthapp.ui.components.BackTopBar
import com.example.healthapp.ui.components.ProductImage
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.viewmodel.userviewmodel.CartUiState
import com.example.healthapp.viewmodel.userviewmodel.CartViewModel

@Composable
fun CartOrderScreen(
    navController: NavController,
    viewModel: CartViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    // Sipariş başarılıysa bilgi ver ve mağazaya dön
    LaunchedEffect(state.orderPlaced) {
        if (state.orderPlaced) {
            Toast.makeText(context, "Siparişiniz alındı", Toast.LENGTH_LONG).show()
            viewModel.consumeOrderPlaced()
            navController.popBackStack()
        }
    }

    CartContent(
        state = state,
        onBack = { navController.popBackStack() },
        onIncrease = viewModel::increase,
        onDecrease = viewModel::decrease,
        onRemove = viewModel::remove,
        onPlaceOrder = viewModel::placeOrder
    )
}

@Composable
fun CartContent(
    state: CartUiState,
    onBack: () -> Unit,
    onIncrease: (CartItem) -> Unit,
    onDecrease: (String) -> Unit,
    onRemove: (String) -> Unit,
    onPlaceOrder: () -> Unit
) {
    var showConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { BackTopBar("Sepetim", onBack) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Text(
                "Sepetinizde toplam ${state.totalCount} adet ürün bulunmaktadır",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            HorizontalDivider()

            if (state.items.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Sepetiniz boş")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.items, key = { it.product.id }) { item ->
                        CartItemCard(item, onIncrease, onDecrease, onRemove)
                    }
                }
            }

            // Sipariş özeti (taslaktaki alt bölüm)
            Card(Modifier.fillMaxWidth().padding(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sipariş Özeti", style = MaterialTheme.typography.titleMedium)
                    Row {
                        Text("Toplam Ürün Bedeli", Modifier.weight(1f))
                        Text("%.2f ₺".format(state.totalPrice), style = MaterialTheme.typography.titleMedium)
                    }
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Button(
                        onClick = { showConfirm = true },
                        enabled = state.items.isNotEmpty() && !state.ordering,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        if (state.ordering) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                        else Text("Sipariş Ver")
                    }
                }
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Siparişi onayla") },
            text = { Text("Toplam %.2f ₺ tutarındaki sipariş verilsin mi?".format(state.totalPrice)) },
            confirmButton = {
                TextButton(onClick = { showConfirm = false; onPlaceOrder() }) { Text("Evet, ver") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Vazgeç") }
            }
        )
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onIncrease: (CartItem) -> Unit,
    onDecrease: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ProductImage(
                base64 = item.product.imageBase64,
                modifier = Modifier.size(80.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.product.name, style = MaterialTheme.typography.titleSmall)
                Text("Fiyat: %.2f ₺".format(item.product.price), style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { onDecrease(item.product.id) },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(32.dp)
                    ) { Text("−") }
                    Text("${item.quantity}", modifier = Modifier.padding(horizontal = 12.dp))
                    OutlinedButton(
                        onClick = { onIncrease(item) },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(32.dp)
                    ) { Text("+") }
                }
                TextButton(
                    onClick = { onRemove(item.product.id) },
                    contentPadding = PaddingValues(0.dp)
                ) { Text("Sepetten Çıkar", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CartPreview() {
    HealthAppTheme {
        CartContent(
            state = CartUiState(
                items = listOf(
                    CartItem(Product(id = "1", name = "C Vitamini", price = 129.9, stock = 20), 2),
                    CartItem(Product(id = "2", name = "Yoga Matı", price = 349.0, stock = 5), 1)
                ),
                totalCount = 3,
                totalPrice = 608.8
            ),
            onBack = {}, onIncrease = {}, onDecrease = {}, onRemove = {}, onPlaceOrder = {}
        )
    }
}