package com.example.ternakku.data.repository

import com.example.ternakku.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.coroutines.cancellation.CancellationException

/** Dilempar saat token tidak ada / tidak valid / kedaluwarsa (HTTP 401 atau 403). */
class UnauthorizedException(message: String) : Exception(message)

private val gson = Gson()

/**
 * Membungkus pemanggilan API supaya semua error jadi pesan yang jelas:
 * - error dari backend (400/401/403/404/500) -> ambil pesan dari body response
 * - server mati / tidak terhubung -> pesan koneksi
 */
suspend fun <T> safeApiCall(call: suspend () -> T): Result<T> {
    return try {
        Result.success(call())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val message = parseErrorMessage(e)
        if (e.code() == 401 || e.code() == 403) {
            Result.failure(UnauthorizedException(message))
        } else {
            Result.failure(Exception(message))
        }
    } catch (e: SocketTimeoutException) {
        Result.failure(Exception("Server tidak merespons. Coba lagi beberapa saat."))
    } catch (e: IOException) {
        Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend sudah berjalan."))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan yang tidak diketahui"))
    }
}

private fun parseErrorMessage(e: HttpException): String {
    val body = try {
        e.response()?.errorBody()?.string()
    } catch (e: Exception) {
        null
    }
    val parsed = try {
        gson.fromJson(body, ErrorResponse::class.java)
    } catch (e: Exception) {
        null
    }
    return parsed?.errors?.firstOrNull()?.msg
        ?: parsed?.message
        ?: when (e.code()) {
            400 -> "Data yang dikirim tidak valid"
            401 -> "Sesi tidak valid, silakan login kembali"
            403 -> "Sesi berakhir, silakan login kembali"
            404 -> "Data tidak ditemukan"
            500 -> "Terjadi kesalahan pada server"
            else -> "Terjadi kesalahan (kode ${e.code()})"
        }
}
