package com.example.healthapp.ui.screens.adminScreens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthapp.data.model.Order
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.viewmodel.adminviewmodell.AdminOrdersUiState
import com.example.healthapp.viewmodel.adminviewmodell.AdminOrdersViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Firestore kodu -> ekranda görünen ad
private val statuses = listOf(
    "pending" to "Beklemede",
    "approved" to "Onaylandı",
    "shipped" to "Kargoya verildi",
    "cancelled" to "İptal edildi"
)

private fun statusLabel(code: String) = statuses.firstOrNull { it.first == code }?.second ?: code

private fun formatDate(millis: Long): String =
    if (millis <= 0) "-"
    else SimpleDateFormat("d MMM yyyy HH:mm", Locale.forLanguageTag("tr")).format(Date(millis))

@Composable
fun OrderManageScreen(viewModel: AdminOrdersViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    OrderManageContent(
        state = state,
        onUpdateStatus = viewModel::updateStatus,
        onDelete = viewModel::delete
    )
}

@Composable
fun OrderManageContent(
    state: AdminOrdersUiState,
    onUpdateStatus: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var updateId by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("approved") }
    var deleteId by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Text("Sipariş Listesi", style = MaterialTheme.typography.headlineMedium) }
        state.message?.let { item { Text(it, color = MaterialTheme.colorScheme.primary) } }
        state.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }

        // 1) Liste
        if (state.loading) item { CircularProgressIndicator() }
        if (!state.loading && state.orders.isEmpty()) item { Text("Henüz sipariş yok") }
        itemsIndexed(state.orders, key = { i, o -> o.id.ifBlank { "idx_$i" } }) { i, o ->
            Card(
                Modifier.fillMaxWidth().clickable {
                    updateId = o.id; deleteId = o.id; selectedStatus = o.status
                }
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${i + 1}- ${o.userName.ifBlank { "Kullanıcı" }}", style = MaterialTheme.typography.titleSmall)
                    Text("Sipariş id: ${o.id.take(8)}…", style = MaterialTheme.typography.bodySmall)
                    Text("Uid: ${o.userId.take(8)}…", style = MaterialTheme.typography.bodySmall)
                    Text(
                        o.items.joinToString { "${it.name} x${it.quantity}" },
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("%.2f ₺".format(o.totalPrice), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Durum: ${statusLabel(o.status)}  ·  ${formatDate(o.createdAt)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 2) Durum güncelle
        item {
            Section("Sipariş Durumu Güncelle") {
                OutlinedTextField(
                    value = updateId, onValueChange = { updateId = it },
                    label = { Text("Id") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    statuses.forEach { (code, label) ->
                        FilterChip(
                            selected = selectedStatus == code,
                            onClick = { selectedStatus = code },
                            label = { Text(label) }
                        )
                    }
                }
                Button(
                    onClick = { onUpdateStatus(updateId, selectedStatus) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Güncelle") }
            }
        }

        // 3) Sil
        item {
            Section("Sipariş Sil") {
                OutlinedTextField(
                    value = deleteId, onValueChange = { deleteId = it },
                    label = { Text("Id") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Sil") }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Siparişi sil") },
            text = { Text("Bu sipariş kalıcı olarak silinecek. Devam edilsin mi?") },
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
fun OrderManagePreview() {
    HealthAppTheme {
        OrderManageContent(
            state = AdminOrdersUiState(
                orders = listOf(
                    Order(
                        id = "abc12345xyz", userId = "u1234567xyz", userName = "Hasan Güler",
                        totalPrice = 608.8, status = "pending", createdAt = 1765000000000
                    )
                ),
                loading = false
            ),
            onUpdateStatus = { _, _ -> }, onDelete = {}
        )
    }
}