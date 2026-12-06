package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.data.repository.UnauthorizedException
import com.example.ternakku.util.AppFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanFormState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = StatusHewan.TERSEDIA,
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,
    val isLoadingData: Boolean = false,
    val loadError: String? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

/** Satu ViewModel untuk Tambah (id = null) dan Edit (id = angka). */
class HewanFormViewModel(
    private val repository: HewanRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _form = MutableStateFlow(HewanFormState())
    val form: StateFlow<HewanFormState> = _form.asStateFlow()

    private var editId: Int? = null
    private var initialized = false

    fun init(id: Int?) {
        if (initialized) return
        initialized = true
        editId = id
        if (id != null) loadForEdit(id)
    }

    fun loadForEdit(id: Int) {
        _form.update { it.copy(isLoadingData = true, loadError = null) }
        viewModelScope.launch {
            repository.getById(id)
                .onSuccess { hewan ->
                    _form.update {
                        it.copy(
                            nama = hewan.nama.orEmpty(),
                            jenis = hewan.jenis.orEmpty(),
                            tanggalLahir = hewan.tanggalLahir?.take(10).orEmpty(),
                            harga = hewan.harga?.toString().orEmpty(),
                            status = hewan.status ?: StatusHewan.TERSEDIA,
                            isLoadingData = false
                        )
                    }
                }
                .onFailure { error ->
                    if (error is UnauthorizedException) authRepository.logout()
                    _form.update {
                        it.copy(isLoadingData = false, loadError = error.message ?: "Gagal memuat data")
                    }
                }
        }
    }

    fun onNamaChange(value: String) = _form.update { it.copy(nama = value, namaError = null, errorMessage = null) }

    fun onJenisChange(value: String) = _form.update { it.copy(jenis = value, jenisError = null, errorMessage = null) }

    fun onTanggalChange(value: String) =
        _form.update { it.copy(tanggalLahir = value, tanggalError = null, errorMessage = null) }

    fun onHargaChange(value: String) {
        // Hanya angka yang boleh diketik
        val digits = value.filter { it.isDigit() }
        _form.update { it.copy(harga = digits, hargaError = null, errorMessage = null) }
    }

    fun onStatusChange(value: String) = _form.update { it.copy(status = value) }

    fun submit() {
        val f = _form.value
        val nama = f.nama.trim()
        val jenis = f.jenis.trim()
        val tanggal = f.tanggalLahir.trim()
        val harga = f.harga.toLongOrNull()

        val namaError = when {
            nama.isEmpty() -> "Nama hewan wajib diisi"
            nama.length > 255 -> "Nama terlalu panjang"
            else -> null
        }
        val jenisError = if (jenis.isEmpty()) "Jenis hewan wajib diisi" else null
        val hargaError = when {
            f.harga.isBlank() -> "Harga wajib diisi"
            harga == null -> "Harga harus berupa angka"
            harga <= 0 -> "Harga harus lebih dari 0"
            harga > Int.MAX_VALUE -> "Harga terlalu besar"
            else -> null
        }
        val tanggalError = when {
            tanggal.isEmpty() -> null // tanggal lahir boleh kosong
            !AppFormatter.isValidApiDate(tanggal) -> "Format tanggal harus YYYY-MM-DD"
            AppFormatter.isFutureDate(tanggal) -> "Tanggal lahir tidak boleh di masa depan"
            else -> null
        }

        if (namaError != null || jenisError != null || hargaError != null || tanggalError != null || harga == null) {
            _form.update {
                it.copy(
                    namaError = namaError,
                    jenisError = jenisError,
                    hargaError = hargaError,
                    tanggalError = tanggalError,
                    errorMessage = null
                )
            }
            return
        }

        val request = HewanRequest(
            nama = nama,
            jenis = jenis,
            tanggalLahir = tanggal.ifEmpty { null },
            harga = harga,
            status = f.status
        )

        _form.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val id = editId
            val result = if (id == null) repository.create(request) else repository.update(id, request)
            result
                .onSuccess { _form.update { it.copy(isSubmitting = false, isSaved = true) } }
                .onFailure { error ->
                    if (error is UnauthorizedException) authRepository.logout()
                    _form.update {
                        it.copy(isSubmitting = false, errorMessage = error.message ?: "Gagal menyimpan data")
                    }
                }
        }
    }
}
