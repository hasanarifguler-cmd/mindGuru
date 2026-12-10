package com.example.healthapp.viewmodel.userviewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.data.model.User
import com.example.healthapp.data.repository.AuthRepository
import com.example.healthapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: User?=null,
    val loading : Boolean=true,
    val error: String?=null ,
    val message: String?=null,
    val loggedOut: Boolean=false
)

class ProfileViewModel(
    private val authRepo : AuthRepository= AuthRepository(),
    private val userRepo : UserRepository = UserRepository()
): ViewModel(){
    private val _state = MutableStateFlow(ProfileUiState())
     val state : StateFlow<ProfileUiState> = _state.asStateFlow()
    init { loadUser() }

    private fun loadUser() {
        viewModelScope.launch {
            val uid = authRepo.currentUserId()
            if (uid == null) {
                _state.update { it.copy(loading = false, error = "Oturum bulunamadı") }
                return@launch
            }
            try {
                val user = userRepo.getUser(uid)
                _state.update { it.copy(user = user, loading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = "Profil yüklenemedi") }
            }
        }
    }

    fun updateName(firstName: String, lastName: String) {
        if (firstName.isBlank() || lastName.isBlank()) {
            _state.update { it.copy(error = "Ad ve soyad boş olamaz", message = null) }
            return
        }
        val uid = authRepo.currentUserId() ?: return
        viewModelScope.launch {
            userRepo.updateName(uid, firstName.trim(), lastName.trim())
                .onSuccess {
                    _state.update { s ->
                        s.copy(
                            user = s.user?.copy(firstName = firstName.trim(), lastName = lastName.trim()),
                            message = "Bilgiler güncellendi", error = null
                        )
                    }
                }
                .onFailure { _state.update { s -> s.copy(error = "Güncelleme başarısız", message = null) } }
        }
    }
    fun deactivateAccount() {
        val uid = authRepo.currentUserId() ?: return
        viewModelScope.launch {
            userRepo.setActive(uid, false)
                .onSuccess {
                    authRepo.logout()
                    _state.update { it.copy(loggedOut = true) }
                }
                .onFailure { _state.update { s -> s.copy(error = "Hesap pasifleştirilemedi") } }
        }
    }

    fun logout() {
        authRepo.logout()
        _state.update { it.copy(loggedOut = true) }
    }
}
