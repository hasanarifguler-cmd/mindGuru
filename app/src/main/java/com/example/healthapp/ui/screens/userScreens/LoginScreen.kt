package com.example.healthapp.ui.screens.userScreens


import androidx.compose.foundation.Image
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.healthapp.ui.navigation.Routes
import com.example.healthapp.ui.theme.HealthAppTheme
import com.example.healthapp.viewmodel.userviewmodel.AuthUiState
import com.example.healthapp.viewmodel.userviewmodel.AuthViewModel
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.healthapp.R

@Composable
 fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel=viewModel()

){
     val state by viewModel.state.collectAsState()
    LaunchedEffect(state.user) {
        state.user?.let { user ->
            val target = if (user.role =="admin") Routes.ADMIN_PRODUCTS else Routes.TODAY
            navController.navigate(target){
                popUpTo(Routes.LOGIN){inclusive=true}
            }
        }
    }
    LoginContent(
        state = state,
        onLogin = { email, password -> viewModel.login(email, password) },
        onRegisterClick = { navController.navigate(Routes.REGISTER) },
        onResetClick = { navController.navigate(Routes.RESET_PASSWORD) }
    )

    }

@Composable
    fun LoginContent(
        state: AuthUiState,
        onLogin: (String, String) -> Unit,
        onRegisterClick: () -> Unit,
        onResetClick: () -> Unit

        ) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }





    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally

    ) {

        Image(
painter = painterResource(id = R.drawable.mindguru_512x512),
            contentDescription="Uygulama Logosu",
            modifier = Modifier.size(250.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Oturum Aç", style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-posta adresi") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Parola") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        state.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { onLogin(email,password) },
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (state.loading) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Text("Oturum Aç")
            }
        }
        Spacer(Modifier.height(8.dp))

        TextButton(onClick = onResetClick) {
            Text("Şifrenizi mi unuttunuz?")
        }
        TextButton(onClick = onRegisterClick) {
            Text("Kayıt ol")
        }


    }
}
    @Preview(showBackground = true)
    @Composable
    fun LoginPreview() {
        HealthAppTheme {
            LoginContent(
                state = AuthUiState(),
                onLogin = { _, _ -> },
                onRegisterClick = {},
                onResetClick = {}
            )
        }
    }