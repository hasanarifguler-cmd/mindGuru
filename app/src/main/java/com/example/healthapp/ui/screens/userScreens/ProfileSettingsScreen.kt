package com.example.healthapp.ui.screens.userScreens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.healthapp.data.model.User
import com.example.healthapp.ui.navigation.Routes
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.viewmodel.userviewmodel.ProfileUiState
import com.example.healthapp.viewmodel.userviewmodel.ProfileViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
@Composable
fun ProfileSettingsScreen(
    navController: NavController,
    viewModel: ProfileViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    // Çıkış ya da pasifleştirme sonrası girişe dön, geri yığınını temizle
    LaunchedEffect(state.loggedOut) {
        if (state.loggedOut) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    ProfileContent(
        state = state,
        onSaveName = { f, l -> viewModel.updateName(f, l) },
        onDeactivate = { viewModel.deactivateAccount() },
        onLogout = { viewModel.logout() }
    )
}

@Composable
fun ProfileContent(
    state: ProfileUiState,
    onSaveName: (String, String) -> Unit,
    onDeactivate: () -> Unit,
    onLogout: () -> Unit
) {
    var showDeactivateDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }

    if (state.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val user = state.user
    val dateText = user?.takeIf { it.createdAt > 0 }?.let {
        SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("tr")).format(Date(it.createdAt))
    } ?: "-"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profil simgesi ve ad-soyad
        Icon(
            Icons.Default.AccountCircle,
            contentDescription = null,
            modifier = Modifier.size(110.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            "${user?.firstName.orEmpty()} ${user?.lastName.orEmpty()}",
            style = MaterialTheme.typography.headlineSmall
        )
        HorizontalDivider()

        // Kayıt tarihi ve e-posta
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column {
                    Text("Kayıt tarihi", style = MaterialTheme.typography.labelMedium)
                    Text(dateText, style = MaterialTheme.typography.bodyLarge)
                }
                Column {
                    Text("E-mail adresi", style = MaterialTheme.typography.labelMedium)
                    Text(user?.email.orEmpty(), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

        OutlinedButton(
            onClick = { showDeactivateDialog = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Üyeliği Pasifleştir") }

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text("Oturumu Kapat") }
    }

    if (showDeactivateDialog) {
        AlertDialog(
            onDismissRequest = { showDeactivateDialog = false },
            title = { Text("Üyeliği pasifleştir") },
            text = { Text("Hesabınız devre dışı kalır ve giriş yapamazsınız. Yeniden açmak için yönetici ile iletişime geçmeniz gerekir. Devam edilsin mi?") },
            confirmButton = {
                TextButton(onClick = { showDeactivateDialog = false; onDeactivate() }) { Text("Evet, pasifleştir") }
            },
            dismissButton = {
                TextButton(onClick = { showDeactivateDialog = false }) { Text("Vazgeç") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilePreview() {
    HealthAppTheme {
        ProfileContent(
            state = ProfileUiState(
                user = User(firstName = "Hasan Arif", lastName = "Güler", email = "ornek@gmail.com"),
                loading = false
            ),
            onSaveName = { _, _ -> }, onDeactivate = {}, onLogout = {}
        )
    }
}

