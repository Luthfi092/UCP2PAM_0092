package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService

class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): Result<List<Hewan>> =
        safeApiCall { api.getHewan().data.orEmpty() }

    suspend fun getById(id: Int): Result<Hewan> =
        safeApiCall { api.getHewanById(id).data ?: throw Exception("Hewan tidak ditemukan") }

    suspend fun create(request: HewanRequest): Result<Hewan?> =
        safeApiCall { api.createHewan(request).data }

    suspend fun update(id: Int, request: HewanRequest): Result<Hewan?> =
        safeApiCall { api.updateHewan(id, request).data }

    suspend fun delete(id: Int): Result<String> =
        safeApiCall { api.deleteHewan(id).message ?: "Data hewan berhasil dihapus" }
}
