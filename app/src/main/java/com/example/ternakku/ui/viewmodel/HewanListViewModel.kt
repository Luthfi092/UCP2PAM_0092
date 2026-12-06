package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.UnauthorizedException
import com.example.ternakku.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HewanListViewModel(
    private val repository: HewanRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<UiState<List<Hewan>>>(UiState.Idle)
    val listState: StateFlow<UiState<List<Hewan>>> = _listState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Fitur Search (S pada CRUDS): filter berdasarkan nama, jenis, atau status. */
    val filteredHewan: StateFlow<List<Hewan>> = combine(_listState, _query) { state, query ->
        val all = if (state is UiState.Success) state.data else emptyList()
        val keyword = query.trim().lowercase()
        if (keyword.isEmpty()) {
            all
        } else {
            all.filter { hewan ->
                listOf(hewan.nama, hewan.jenis, hewan.status)
                    .any { it?.lowercase()?.contains(keyword) == true }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun loadHewan() {
        _listState.value = UiState.Loading
        viewModelScope.launch {
            repository.getAll()
                .onSuccess { _listState.value = UiState.Success(it) }
                .onFailure { error ->
                    // Token kedaluwarsa -> hapus sesi, NavGraph otomatis kembali ke Login
                    if (error is UnauthorizedException) authRepository.logout()
                    _listState.value = UiState.Error(error.message ?: "Gagal memuat data")
                }
        }
    }
}
