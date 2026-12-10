package com.example.healthapp.ui.screens.userScreens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthapp.data.model.Routine
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.viewmodel.userviewmodel.RoutineViewModel
import com.example.healthapp.viewmodel.userviewmodel.RoutinesUiState
private val categories = listOf(
    "water" to ("💧" to "Su"),
    "sport" to ("👟" to "Spor / Adım"),
    "sleep" to ("😴" to "Uyku"),
    "general" to ("✅" to "Genel")
)

private fun categoryIcon(code: String) =
    categories.firstOrNull { it.first == code }?.second?.first ?: "✅"

@Composable
fun RoutinesScreen(viewModel: RoutineViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    RoutinesContent(
        state = state,
        onSetCompleted = { routine, done -> viewModel.setCompleted(routine, done) },
        onAdd = { title, category -> viewModel.addRoutine(title, category) },
        onDelete = { id -> viewModel.deleteRoutine(id) }
    )
}

@Composable
fun RoutinesContent(
    state: RoutinesUiState,
    onSetCompleted: (Routine, Boolean) -> Unit,
    onAdd: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        if (state.loading) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp), // FAB'ın altında kalmasın
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Seri kartı
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Text(
                            text = "🔥 Seri: ${state.streak} gün",
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(20.dp)
                        )
                    }
                }

                state.error?.let {
                    item { Text(it, color = MaterialTheme.colorScheme.error) }
                }

                if (state.routines.isEmpty()) {
                    item {
                        Text(
                            "Henüz rutin yok. Sağ alttaki + ile ilk rutininizi ekleyin.",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(24.dp)
                        )
                    }
                }

                itemsIndexed(state.routines, key = { index, r -> r.id.ifBlank { "idx_$index" } }) {_, routine ->
                    RoutineCard(
                        routine = routine,
                        doneToday = state.today in routine.completedDates,
                        onSetCompleted = { done -> onSetCompleted(routine, done) },
                        onDelete = { onDelete(routine.id) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Rutin ekle") }
    }

    if (showAddDialog) {
        AddRoutineDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, category ->
                onAdd(title, category)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun RoutineCard(
    routine: Routine,
    doneToday: Boolean,
    onSetCompleted: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(categoryIcon(routine.category), style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(12.dp))
                Text(
                    routine.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Sil")
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = doneToday, onCheckedChange = { onSetCompleted(true) })
                Text("Tamamladım")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = !doneToday, onCheckedChange = { onSetCompleted(false) })
                Text("Tamamlamadım")
            }
        }
    }
}

@Composable
private fun AddRoutineDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("general") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Rutin") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Örn: Bugün 2L su iç") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { (code, info) ->
                        FilterChip(
                            selected = category == code,
                            onClick = { category = code },
                            label = { Text("${info.first} ${info.second}") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(title, category) }) { Text("Ekle") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Vazgeç") }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun RoutinesPreview() {
    HealthAppTheme {
        RoutinesContent(
            state = RoutinesUiState(
                routines = listOf(
                    Routine(id = "1", title = "Bugün 2L su iç", category = "water",
                        completedDates = listOf("2026-12-08")),
                    Routine(id = "2", title = "Bugün 2000 adım at", category = "sport")
                ),
                streak = 8,
                today = "2026-12-08",
                loading = false
            ),
            onSetCompleted = { _, _ -> }, onAdd = { _, _ -> }, onDelete = {}
        )
    }
}