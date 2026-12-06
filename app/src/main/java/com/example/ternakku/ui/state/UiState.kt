package com.example.ternakku.ui.state

/** Status sebuah proses di layar: belum mulai, memuat, berhasil, atau gagal. */
sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
