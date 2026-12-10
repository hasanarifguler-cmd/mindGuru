package com.example.healthapp.ui.screens.adminScreens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthapp.data.model.User
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.viewmodel.adminviewmodell.AdminUsersUiState
import com.example.healthapp.viewmodel.adminviewmodell.AdminUsersViewModel

@Composable
fun UserManageScreen(viewModel: AdminUsersViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    UserManageContent(
        state = state,
        onSearch = viewModel::search,
        onUpdate = viewModel::update,
        onDelete = viewModel::delete,
        onAdd = viewModel::add,
        onToggleActive = viewModel::setActive
    )
}

@Composable
fun UserManageContent(
    state: AdminUsersUiState,
    onSearch: (String) -> Unit,
    onUpdate: (String, String, String) -> Unit,
    onDelete: (String) -> Unit,
    onAdd: (String, String, String, String) -> Unit,
    onToggleActive: (User, Boolean) -> Unit
) {
    // Satıra dokununca bu üç alan dolar
    var searchId by remember { mutableStateOf("") }
    var updateId by remember { mutableStateOf("") }
    var newFirst by remember { mutableStateOf("") }
    var newLast by remember { mutableStateOf("") }
    var deleteId by remember { mutableStateOf("") }
    var addFirst by remember { mutableStateOf("") }
    var addLast by remember { mutableStateOf("") }
    var addEmail by remember { mutableStateOf("") }
    var addPass by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Text("Kullanıcı Listesi", style = MaterialTheme.typography.headlineMedium) }

        state.message?.let { item { Text(it, color = MaterialTheme.colorScheme.primary) } }
        state.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }

        // 1) Liste
        if (state.loading) item { CircularProgressIndicator() }
        itemsIndexed(state.users, key = { i, u -> u.userid.ifBlank { "idx_$i" } }) { i, user ->
            Card(
                Modifier.fillMaxWidth().clickable {
                    searchId = user.userid; updateId = user.userid; deleteId = user.userid
                    newFirst = user.firstName; newLast = user.lastName
                }
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${i + 1}- ${user.firstName} ${user.lastName}", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${user.userid.take(8)}…  ·  ${user.role}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(user.email, style = MaterialTheme.typography.bodySmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (user.active) "Aktif" else "Pasif", style = MaterialTheme.typography.labelMedium)
                        Switch(checked = user.active, onCheckedChange = { onToggleActive(user, it) })
                    }
                }
            }
        }

        // 2) Ara
        item {
            Section("Kullanıcı Ara") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = searchId, onValueChange = { searchId = it },
                        label = { Text("Id") }, singleLine = true, modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onSearch(searchId) }) {
                        Icon(Icons.Default.Search, contentDescription = "Ara")
                    }
                }
                if (state.searched) {
                    val u = state.searchResult
                    Text(
                        if (u == null) "Kullanıcı bulunamadı"
                        else "${u.firstName} ${u.lastName} · ${u.email} · ${if (u.active) "Aktif" else "Pasif"}"
                    )
                }
            }
        }

        // 3) Güncelle
        item {
            Section("Kullanıcı Güncelle") {
                OutlinedTextField(updateId, { updateId = it }, label = { Text("Id") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(newFirst, { newFirst = it }, label = { Text("Yeni isim") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(newLast, { newLast = it }, label = { Text("Yeni soyisim") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { onUpdate(updateId, newFirst, newLast) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Güncelle")
                }
            }
        }

        // 4) Sil
        item {
            Section("Kullanıcı Sil") {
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
            Section("Kullanıcı Ekle") {
                OutlinedTextField(addFirst, { addFirst = it }, label = { Text("İsim") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(addLast, { addLast = it }, label = { Text("Soyisim") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(addEmail, { addEmail = it }, label = { Text("E-posta") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(addPass, { addPass = it }, label = { Text("Parola (en az 6 karakter)") },
                    singleLine = true, visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        onAdd(addFirst, addLast, addEmail, addPass)
                        addFirst = ""; addLast = ""; addEmail = ""; addPass = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Ekle") }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Kullanıcıyı sil") },
            text = { Text("Bu kullanıcının profili silinecek. Devam edilsin mi?") },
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
fun UserManagePreview() {
    HealthAppTheme {
        UserManageContent(
            state = AdminUsersUiState(
                users = listOf(
                    User(userid = "abc12345xyz", firstName = "Hasan", lastName = "Güler", email = "h@mail.com"),
                    User(userid = "def67890xyz", firstName = "Ayşe", lastName = "Kaya", email = "a@mail.com", active = false)
                ),
                loading = false
            ),
            onSearch = {}, onUpdate = { _, _, _ -> }, onDelete = {},
            onAdd = { _, _, _, _ -> }, onToggleActive = { _, _ -> }
        )
    }
}