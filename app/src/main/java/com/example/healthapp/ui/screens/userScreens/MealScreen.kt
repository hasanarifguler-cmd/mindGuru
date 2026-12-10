package com.example.healthapp.ui.screens.userScreens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.healthapp.data.model.Meal
import com.example.healthapp.data.repository.FoodItem
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.viewmodel.userviewmodel.NutritionUiState
import com.example.healthapp.viewmodel.userviewmodel.NutritionViewModel

// Firestore kodu -> ekranda görünen ad
private val mealTypes = listOf(
    "breakfast" to "Kahvaltı",
    "lunch" to "Öğle",
    "dinner" to "Akşam",
    "snack" to "Ara Öğün"
)

@Composable
fun MealScreen(viewModel: NutritionViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    MealContent(
        state = state,
        onSearch = viewModel::search,
        onClearSearch = viewModel::clearSearch,
        onAddFood = viewModel::addFromFood,
        onAddManual = viewModel::addManual,
        onDelete = viewModel::deleteMeal
    )
}

@Composable
fun MealContent(
    state: NutritionUiState,
    onSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onAddFood: (String, FoodItem, Int) -> Unit,
    onAddManual: (String, String, Int) -> Unit,
    onDelete: (String) -> Unit
) {
    // Ekleme penceresi hangi öğün için açık (null = kapalı)
    var dialogType by remember { mutableStateOf<String?>(null) }

    if (state.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Öğün Planı", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Bugünkü toplam: ${state.totalCalories} kcal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            state.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }

            items(mealTypes, key = { it.first }) { (code, label) ->
                val meals = state.meals.filter { it.type == code }
                MealSection(
                    title = label,
                    meals = meals,
                    onAdd = { dialogType = code },
                    onDelete = onDelete
                )
            }
        }
    }

    dialogType?.let { type ->
        AddMealDialog(
            title = mealTypes.first { it.first == type }.second,
            state = state,
            onSearch = onSearch,
            onAddFood = { food, grams -> onAddFood(type, food, grams); dialogType = null; onClearSearch() },
            onAddManual = { name, cal -> onAddManual(type, name, cal); dialogType = null; onClearSearch() },
            onDismiss = { dialogType = null; onClearSearch() }
        )
    }
}

@Composable
private fun MealSection(
    title: String,
    meals: List<Meal>,
    onAdd: () -> Unit,
    onDelete: (String) -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "$title ekle") }
            }
            if (meals.isEmpty()) {
                Text("Henüz yiyecek eklenmedi", style = MaterialTheme.typography.bodySmall)
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(meals, key = { it.id }) { meal -> MealItem(meal, onDelete) }
                }
            }
            HorizontalDivider()
            Text(
                "Toplam: ${meals.sumOf { it.calories }} kcal",
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

@Composable
private fun MealItem(meal: Meal, onDelete: (String) -> Unit) {
    Column(Modifier.width(96.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            if (meal.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = meal.imageUrl,
                    contentDescription = meal.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp)
                )
            } else {
                Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                    Text("🍽️", style = MaterialTheme.typography.headlineMedium)
                }
            }
            IconButton(
                onClick = { onDelete(meal.id) },
                modifier = Modifier.size(24.dp).align(Alignment.TopEnd)
            ) { Icon(Icons.Default.Close, contentDescription = "Sil", modifier = Modifier.size(16.dp)) }
        }
        Text(
            meal.name,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
        )
        Text("${meal.calories} kcal", style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun AddMealDialog(
    title: String,
    state: NutritionUiState,
    onSearch: (String) -> Unit,
    onAddFood: (FoodItem, Int) -> Unit,
    onAddManual: (String, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var grams by remember { mutableStateOf("100") }
    var manualName by remember { mutableStateOf("") }
    var manualCal by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$title: yiyecek ekle") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = query, onValueChange = { query = it },
                            label = { Text("Yiyecek ara (örn: yoğurt)") },
                            singleLine = true, modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { onSearch(query) }, enabled = !state.searching) { Text("Ara") }
                    }
                }
                item {
                    OutlinedTextField(
                        value = grams, onValueChange = { grams = it.filter(Char::isDigit) },
                        label = { Text("Miktar (gram)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (state.searching) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                state.searchError?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }

                items(state.searchResults) { food ->
                    val g = grams.toIntOrNull() ?: 100
                    Row(
                        Modifier.fillMaxWidth().clickable { onAddFood(food, g) }.padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(food.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("100 g: ${food.kcalPer100g} kcal", style = MaterialTheme.typography.bodySmall)
                        }
                        Text("${food.kcalPer100g * g / 100} kcal", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // API bulamazsa elle ekleme
                item {
                    HorizontalDivider()
                    Text("Ya da elle ekle", style = MaterialTheme.typography.labelLarge)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = manualName, onValueChange = { manualName = it },
                            label = { Text("Ad") }, singleLine = true, modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = manualCal, onValueChange = { manualCal = it.filter(Char::isDigit) },
                            label = { Text("kcal") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(90.dp)
                        )
                    }
                }
                item {
                    TextButton(
                        onClick = { onAddManual(manualName, manualCal.toIntOrNull() ?: 0) },
                        enabled = manualName.isNotBlank() && manualCal.isNotBlank()
                    ) { Text("Elle ekle") }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}

@Preview(showBackground = true)
@Composable
fun MealPreview() {
    HealthAppTheme {
        MealContent(
            state = NutritionUiState(
                meals = listOf(
                    Meal(id = "1", type = "breakfast", name = "Yumurta", calories = 155),
                    Meal(id = "2", type = "breakfast", name = "Zeytin", calories = 90),
                    Meal(id = "3", type = "dinner", name = "Mercimek çorbası", calories = 210)
                ),
                totalCalories = 455,
                loading = false
            ),
            onSearch = {}, onClearSearch = {}, onAddFood = { _, _, _ -> },
            onAddManual = { _, _, _ -> }, onDelete = {}
        )
    }
}