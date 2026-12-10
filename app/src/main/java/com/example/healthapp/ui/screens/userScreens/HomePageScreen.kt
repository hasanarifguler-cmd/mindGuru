package com.example.healthapp.ui.screens.userScreens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthapp.data.model.Suggestions
import com.example.healthapp.data.remote.CurrentWeather
import com.example.healthapp.ui.navigation.BottomBarContent
import com.example.healthapp.ui.navigation.Routes
import com.example.healthapp.ui.navigation.bottomItems
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.viewmodel.userviewmodel.HomeUiState
import com.example.healthapp.viewmodel.userviewmodel.HomeViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomePageScreen(viewModel: HomeViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    HomeContent(state)
}
@Composable
fun HomeContent(state: HomeUiState) {
    val today = LocalDate.now()
        .format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr")))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(Modifier.fillMaxWidth()) {
            Text(
                text = if (state.userName.isBlank()) "Hoş Geldin" else "Hoş Geldin, ${state.userName}",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(20.dp)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(Modifier.weight(1f).height(150.dp)) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    // Kendi görselinizi res/drawable'a koyup Image(painterResource(R.drawable.ad), ...) ile değiştirin
                    Text("🥗", style = MaterialTheme.typography.displayMedium)
                }
            }
            Card(Modifier.weight(1f).height(150.dp)) {
                WeatherCard(state.weather, state.weatherError)
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Günün Önerisi", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text(state.suggestion?.title ?: "Öneri yükleniyor...",
                    style = MaterialTheme.typography.titleSmall)
                state.suggestion?.content?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Text(
            text = today,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
    }
    }
@Composable
private fun WeatherCard(weather: CurrentWeather?, error: Boolean) {
    Column(
        Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when {
            error -> Text("Hava durumu alınamadı", textAlign = TextAlign.Center)
            weather == null -> Text("Yükleniyor...")
            else -> {
                Text(weatherEmoji(weather.weatherCode), style = MaterialTheme.typography.displaySmall)
                Text("${weather.temperature.toInt()}°C", style = MaterialTheme.typography.headlineMedium)
                Text(weatherText(weather.weatherCode), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
private fun weatherText(code: Int) = when (code) {
    0 -> "Açık"
    1, 2, 3 -> "Parçalı bulutlu"
    45, 48 -> "Sisli"
    in 51..67 -> "Yağmurlu"
    in 71..77 -> "Karlı"
    in 80..82 -> "Sağanak"
    in 95..99 -> "Fırtınalı"
    else -> "Bilinmiyor"
}
private fun weatherEmoji(code: Int) = when (code) {
    0 -> "☀️"
    1, 2, 3 -> "⛅"
    45, 48 -> "🌫️"
    in 51..67, in 80..82 -> "🌧️"
    in 71..77 -> "❄️"
    in 95..99 -> "⛈️"
    else -> "🌡️"
}
@Preview(showBackground = true)
@Composable
fun HomePreview() {
    HealthAppTheme {
        Scaffold(
            bottomBar = { BottomBarContent(items = bottomItems  , currentRoute = Routes.TODAY, onItemClick = {}) }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                HomeContent(
                    HomeUiState(
                        userName = "Ayşe",
                        suggestion = Suggestions(
                            title = "Su içmeyi unutma",
                            content = "Günde 2 litre su enerjini artırır."
                        ),
                        weather = CurrentWeather(temperature = 14.0, weatherCode = 2)
                    )
                )
            }
        }
    }
}




