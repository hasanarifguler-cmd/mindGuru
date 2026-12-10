package com.example.healthapp.viewmodel.adminviewmodell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthapp.data.model.User
import com.example.healthapp.data.repository.AuthRepository
import com.example.healthapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUsersUiState(
    val users: List<User> = emptyList(),
    val searchResult: User? = null,
    val searched: Boolean = false,
    val loading: Boolean = true,
    val error: String? = null,
    val message: String? = null
)

class AdminUsersViewModel(
    private val authRepo: AuthRepository = AuthRepository(),
    private val userRepo: UserRepository = UserRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(AdminUsersUiState())
    val state: StateFlow<AdminUsersUiState> = _state.asStateFlow()

    init {
        // Canlı liste: ekleme, silme, dondurma anında listeye yansır
        viewModelScope.launch {
            userRepo.getAllUsers()
                .catch { _state.update { it.copy(loading = false, error = "Kullanıcılar yüklenemedi") } }
                .collect { list ->
                    _state.update { it.copy(users = list.sortedBy { u -> u.firstName }, loading = false) }
                }
        }
    }

    private fun ok(msg: String) = _state.update { it.copy(message = msg, error = null) }
    private fun fail(msg: String) = _state.update { it.copy(error = msg, message = null) }

    fun search(id: String) {
        val found = _state.value.users.firstOrNull { it.userid == id.trim() }
        _state.update { it.copy(searchResult = found, searched = true, error = null, message = null) }
    }

    fun update(id: String, firstName: String, lastName: String) {
        if (id.isBlank() || firstName.isBlank() || lastName.isBlank()) return fail("Id, isim ve soyisim boş olamaz")
        if (_state.value.users.none { it.userid == id.trim() }) return fail("Bu id ile kullanıcı bulunamadı")
        viewModelScope.launch {
            userRepo.updateName(id.trim(), firstName.trim(), lastName.trim())
                .onSuccess { ok("Kullanıcı güncellendi") }
                .onFailure { fail("Güncelleme başarısız") }
        }
    }

    fun delete(id: String) {
        if (id.isBlank()) return fail("Id boş olamaz")
        if (id.trim() == authRepo.currentUserId()) return fail("Kendi hesabınızı silemezsiniz")
        if (_state.value.users.none { it.userid == id.trim() }) return fail("Bu id ile kullanıcı bulunamadı")
        viewModelScope.launch {
            userRepo.deleteUser(id.trim())
                .onSuccess { ok("Kullanıcı silindi"); _state.update { it.copy(searchResult = null) } }
                .onFailure { fail("Silme başarısız") }
        }
    }

    fun setActive(user: User, active: Boolean) {
        if (user.userid == authRepo.currentUserId()) return fail("Kendi hesabınızı donduramazsınız")
        viewModelScope.launch {
            userRepo.setActive(user.userid, active)
                .onSuccess { ok(if (active) "Hesap aktifleştirildi" else "Hesap donduruldu") }
                .onFailure { fail("İşlem başarısız") }
        }
    }

    fun add(firstName: String, lastName: String, email: String, password: String) {
        when {
            firstName.isBlank() || lastName.isBlank() -> return fail("İsim ve soyisim boş olamaz")
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> return fail("Geçerli bir e-posta girin")
            password.length < 6 -> return fail("Parola en az 6 karakter olmalı")
        }
        viewModelScope.launch {
            userRepo.createUserAsAdmin(firstName.trim(), lastName.trim(), email.trim(), password)
                .onSuccess { ok("Kullanıcı eklendi") }
                .onFailure { e -> fail(e.message ?: "Kullanıcı eklenemedi") }
        }
    }
}