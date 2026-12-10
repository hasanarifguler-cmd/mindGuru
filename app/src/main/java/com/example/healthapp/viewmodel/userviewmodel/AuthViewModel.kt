package com.example.healthapp.viewmodel.userviewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.data.model.User
import com.example.healthapp.data.repository.AuthRepository
import com.example.healthapp.data.repository.SessionManager
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
val loading: Boolean=false,
    val error: String?=null,
    val message: String?=null,
    val user: User?=null
)
class AuthViewModel(
    private val repo: AuthRepository= AuthRepository()
): ViewModel(){
    private fun translate(e: Throwable): String = when (e) {
        is FirebaseAuthInvalidCredentialsException -> "E-posta veya şifre hatalı"
        is FirebaseAuthInvalidUserException -> "Bu e-posta ile kayıtlı kullanıcı yok"
        is FirebaseAuthUserCollisionException -> "Bu e-posta zaten kayıtlı"
        is FirebaseAuthWeakPasswordException -> "Şifre çok zayıf"
        is FirebaseNetworkException -> "İnternet bağlantınızı kontrol edin"
        else -> e.message ?: "Bir hata oluştu"
    }
    private fun setError(msg: String) {
        _state.update { it.copy(error = msg) }
    }
    private val _state= MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String,password: String){
        if (email.isBlank() || password.isBlank()){
            _state.update { it.copy(error="E-posta ve şifre boş olamaz! ")   }
return
        }
        //Coroutine başlatma
        viewModelScope.launch {
            _state.update { it.copy(loading = true,error = null) }
            repo.login(email.trim(),password)
                .onSuccess { user ->  SessionManager.set(user)
                    _state.update { it.copy(loading = false, user = user) } }
                .onFailure { e -> _state.update { it.copy(loading = false, error = translate(e)) } }
        }
    }
    fun register(firstName: String,lastName: String,email: String,password: String){
        when{
            firstName.isBlank() || lastName.isBlank() -> return setError("Ad ve soyad boş olamaz!")
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                return setError("Geçerli bir e-posta girin!")
            password.length<6 -> return setError("Şifre en az 6 karakter olmalı!")

        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true,error = null) }
            repo.register(firstName,lastName,email,password)
                .onSuccess {user -> SessionManager.set(user)
                    _state.update { it.copy(loading = false, user = user) }}
                .onFailure {e ->_state.update { it.copy(loading = false,translate(e)) } }
        }

    }

    fun resetPassword(email: String){
        if (email.isBlank())return setError("E-posta boş olamaz!")
        viewModelScope.launch {
            _state.update { it.copy(loading = true,error = null,message = null) }
            repo.sendPasswordReset(email.trim())
                .onSuccess { _state.update { it.copy(loading = false,error = null, message = "Şifre sıfırlama bağlantısı e-posta adresinize gönderildi") } }
                .onFailure {e-> _state.update { it.copy(loading = false, error = translate(e)) } }
        }

    }
}



