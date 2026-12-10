package com.example.healthapp.ui.screens.userScreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.healthapp.ui.components.BackTopBar
import com.example.healthapp.viewmodel.userviewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: AuthViewModel=viewModel()
){
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {BackTopBar("Kayıt ol") {navController.popBackStack() }}
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = firstName,
                onValueChange = {firstName=it},
                label = {Text("İsim")},
                singleLine = true,
                modifier = Modifier.fillMaxWidth()

            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = lastName,
                onValueChange = {lastName=it},
                label = {Text("Soyisim")},
                singleLine = true,
                modifier = Modifier.fillMaxWidth()

            )
            OutlinedTextField(
                value = email,
                onValueChange = {email=it},
                label = {Text("E-posta Adresi")},
                singleLine = true,
                modifier = Modifier.fillMaxWidth()

            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {password=it},
                label = {Text("Parola")},
                singleLine = true,
                modifier = Modifier.fillMaxWidth()

            )
            state.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it,color= MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(24.dp))

            Button(
                onClick ={viewModel.register(firstName,lastName,email,password)},
                enabled =!state.loading,
                modifier = Modifier.fillMaxSize().height(50.dp)
            ) {
                if (state.loading){
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                }else {
                    Text("Kayıt ol")
                }
            }
        }

    }
}