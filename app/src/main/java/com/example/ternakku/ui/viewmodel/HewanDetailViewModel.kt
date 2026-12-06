package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.UnauthorizedException
import com.example.ternakku.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HewanDetailViewModel(
    private val repository: HewanRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _detailState = MutableStateFlow<UiState<Hewan>>(UiState.Idle)
    val detailState: StateFlow<UiState<Hewan>> = _detailState.asStateFlow()

    private val _deleteState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val deleteState: StateFlow<UiState<String>> = _deleteState.asStateFlow()

    fun load(id: Int) {
        _detailState.value = UiState.Loading
        viewModelScope.launch {
            repository.getById(id)
                .onSuccess { _detailState.value = UiState.Success(it) }
                .onFailure { error ->
                    if (error is UnauthorizedException) authRepository.logout()
                    _detailState.value = UiState.Error(error.message ?: "Gagal memuat detail")
                }
        }
    }

    fun delete(id: Int) {
        _deleteState.value = UiState.Loading
        viewModelScope.launch {
            repository.delete(id)
                .onSuccess { _deleteState.value = UiState.Success(it) }
                .onFailure { error ->
                    if (error is UnauthorizedException) authRepository.logout()
                    _deleteState.value = UiState.Error(error.message ?: "Gagal menghapus data")
                }
        }
    }

    fun resetDeleteState() {
        _deleteState.value = UiState.Idle
    }
}
