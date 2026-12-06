package com.example.ternakku.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    /** null = masih dicek, true = ada token, false = belum login */
    val isLoggedIn: StateFlow<Boolean?> = repository.tokenFlow
        .map { !it.isNullOrBlank() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val username: StateFlow<String?> = repository.usernameFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _loginState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val loginState: StateFlow<UiState<Unit>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val registerState: StateFlow<UiState<String>> = _registerState.asStateFlow()

    fun login(email: String, password: String) {
        val cleanEmail = email.trim().lowercase()
        val error = when {
            cleanEmail.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> "Format email tidak valid"
            password.isEmpty() -> "Password wajib diisi"
            else -> null
        }
        if (error != null) {
            _loginState.value = UiState.Error(error)
            return
        }

        _loginState.value = UiState.Loading
        viewModelScope.launch {
            repository.login(cleanEmail, password)
                .onSuccess { _loginState.value = UiState.Success(Unit) }
                .onFailure { _loginState.value = UiState.Error(it.message ?: "Login gagal") }
        }
    }

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim().lowercase()
        // Aturan validasi disamakan dengan auth.validation.js di backend
        val error = when {
            cleanUsername.isEmpty() -> "Username wajib diisi"
            cleanUsername.length < 3 -> "Username minimal 3 karakter"
            cleanUsername.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            cleanEmail.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> "Format email tidak valid"
            password.length < 8 -> "Password minimal 8 karakter"
            password != confirmPassword -> "Konfirmasi password tidak sama"
            else -> null
        }
        if (error != null) {
            _registerState.value = UiState.Error(error)
            return
        }

        _registerState.value = UiState.Loading
        viewModelScope.launch {
            repository.register(cleanUsername, cleanEmail, password)
                .onSuccess {
                    _registerState.value = UiState.Success(it.message ?: "Registrasi berhasil")
                }
                .onFailure { _registerState.value = UiState.Error(it.message ?: "Registrasi gagal") }
        }
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    fun clearLoginError() {
        if (_loginState.value is UiState.Error) _loginState.value = UiState.Idle
    }

    fun clearRegisterError() {
        if (_registerState.value is UiState.Error) _registerState.value = UiState.Idle
    }

    fun resetLoginState() {
        _loginState.value = UiState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = UiState.Idle
    }
}
