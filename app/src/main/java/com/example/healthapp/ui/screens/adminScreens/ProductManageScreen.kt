package com.example.healthapp.ui.screens.adminScreens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthapp.data.model.Product
import com.example.healthapp.ui.components.ProductImage
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.util.uriToBase64
import com.example.healthapp.viewmodel.adminviewmodell.AdminProductsUiState
import com.example.healthapp.viewmodel.adminviewmodell.AdminProductsViewModel

@Composable
fun ProductManageScreen(viewModel: AdminProductsViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    ProductManageContent(
        state = state,
        onSearch = viewModel::search,
        onAdd = viewModel::add,
        onUpdate = viewModel::update,
        onDelete = viewModel::delete,
        onToggleSale = viewModel::setForSale
    )
}

@Composable
fun ProductManageContent(
    state: AdminProductsUiState,
    onSearch: (String) -> Unit,
    onAdd: (String, String, String, String, String) -> Unit,
    onUpdate: (String, String, String, String, String, String?) -> Unit,
    onDelete: (String) -> Unit,
    onToggleSale: (Product, Boolean) -> Unit
) {
    val context = LocalContext.current

    var searchId by remember { mutableStateOf("") }
    var updateId by remember { mutableStateOf("") }
    var upName by remember { mutableStateOf("") }
    var upPrice by remember { mutableStateOf("") }
    var upStock by remember { mutableStateOf("") }
    var upDesc by remember { mutableStateOf("") }
    var upImage by remember { mutableStateOf<String?>(null) }
    var deleteId by remember { mutableStateOf("") }
    var addName by remember { mutableStateOf("") }
    var addDesc by remember { mutableStateOf("") }
    var addPrice by remember { mutableStateOf("") }
    var addStock by remember { mutableStateOf("") }
    var addImage by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }

    // Galeriden fotoğraf seçiciler (güncelleme ve ekleme için ayrı)
    val pickForUpdate = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { upImage = uriToBase64(context, it) }
    }
    val pickForAdd = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { addImage = uriToBase64(context, it).orEmpty() }
    }
    val imageOnly = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    val number = KeyboardOptions(keyboardType = KeyboardType.Number)
    val decimal = KeyboardOptions(keyboardType = KeyboardType.Decimal)

    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Text("Ürün Listesi", style = MaterialTheme.typography.headlineMedium) }
        state.message?.let { item { Text(it, color = MaterialTheme.colorScheme.primary) } }
        state.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }

        // 1) Liste
        if (state.loading) item { CircularProgressIndicator() }
        itemsIndexed(state.products, key = { i, p -> p.id.ifBlank { "idx_$i" } }) { i, p ->
            Card(
                Modifier.fillMaxWidth().clickable {
                    searchId = p.id; updateId = p.id; deleteId = p.id
                    upName = p.name; upPrice = p.price.toString()
                    upStock = p.stock.toString(); upDesc = p.description; upImage = null
                }
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProductImage(p.imageBase64, Modifier.size(56.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${i + 1}- ${p.name}", style = MaterialTheme.typography.titleSmall)
                        Text("${p.id.take(8)}…", style = MaterialTheme.typography.bodySmall)
                        Text("%.2f ₺ · stok ${p.stock}".format(p.price), style = MaterialTheme.typography.bodySmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (p.forSale) "Satışta" else "Satışta değil", style = MaterialTheme.typography.labelSmall)
                        Switch(checked = p.forSale, onCheckedChange = { onToggleSale(p, it) })
                    }
                }
            }
        }

        // 2) Ara
        item {
            Section("Ürün Ara") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(searchId, { searchId = it }, label = { Text("Id") },
                        singleLine = true, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onSearch(searchId) }) {
                        Icon(Icons.Default.Search, contentDescription = "Ara")
                    }
                }
                if (state.searched) {
                    val p = state.searchResult
                    Text(
                        if (p == null) "Ürün bulunamadı"
                        else "${p.name} · %.2f ₺ · stok ${p.stock} · ${if (p.forSale) "Satışta" else "Satışta değil"}".format(p.price)
                    )
                }
            }
        }

        // 3) Güncelle
        item {
            Section("Ürün Güncelle") {
                OutlinedTextField(updateId, { updateId = it }, label = { Text("Id") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(upName, { upName = it }, label = { Text("Yeni isim") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(upPrice, { upPrice = it }, label = { Text("Yeni fiyat") },
                    singleLine = true, keyboardOptions = decimal, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(upStock, { upStock = it.filter(Char::isDigit) }, label = { Text("Yeni stok") },
                    singleLine = true, keyboardOptions = number, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(upDesc, { upDesc = it }, label = { Text("Yeni açıklama") },
                    modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = { pickForUpdate.launch(imageOnly) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (upImage != null) "Yeni fotoğraf seçildi ✓" else "Fotoğraf değiştir")
                }
                Button(
                    onClick = { onUpdate(updateId, upName, upPrice, upStock, upDesc, upImage); upImage = null },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Güncelle") }
            }
        }

        // 4) Sil
        item {
            Section("Ürün Sil") {
                OutlinedTextField(deleteId, { deleteId = it }, label = { Text("Id") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Sil") }
            }
        }

        // 5) Ekle
        item {
            Section("Ürün Ekle") {
                OutlinedTextField(addName, { addName = it }, label = { Text("İsim") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(addDesc, { addDesc = it }, label = { Text("Açıklama") },
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(addPrice, { addPrice = it }, label = { Text("Fiyat") },
                    singleLine = true, keyboardOptions = decimal, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(addStock, { addStock = it.filter(Char::isDigit) }, label = { Text("Stok") },
                    singleLine = true, keyboardOptions = number, modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = { pickForAdd.launch(imageOnly) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (addImage.isNotBlank()) "Fotoğraf seçildi ✓" else "Fotoğraf seç")
                }
                Button(
                    onClick = {
                        onAdd(addName, addDesc, addPrice, addStock, addImage)
                        addName = ""; addDesc = ""; addPrice = ""; addStock = ""; addImage = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Ekle") }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Ürünü sil") },
            text = { Text("Bu ürün kalıcı olarak silinecek. Devam edilsin mi?") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete(deleteId) }) { Text("Evet, sil") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductManagePreview() {
    HealthAppTheme {
        ProductManageContent(
            state = AdminProductsUiState(
                products = listOf(
                    Product(id = "abc12345xyz", name = "C Vitamini", price = 129.9, stock = 20),
                    Product(id = "def67890xyz", name = "Yoga Matı", price = 349.0, stock = 0, forSale = false)
                ),
                loading = false
            ),
            onSearch = {}, onAdd = { _, _, _, _, _ -> },
            onUpdate = { _, _, _, _, _, _ -> }, onDelete = {}, onToggleSale = { _, _ -> }
        )
    }
}