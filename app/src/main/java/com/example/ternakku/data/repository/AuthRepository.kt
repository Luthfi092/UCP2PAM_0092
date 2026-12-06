package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    val tokenFlow: Flow<String?> = tokenManager.tokenFlow
    val usernameFlow: Flow<String?> = tokenManager.usernameFlow

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        val response = result.getOrNull() ?: return result

        val token = response.token
        if (token.isNullOrBlank()) {
            return Result.failure(Exception("Token tidak diterima dari server"))
        }
        tokenManager.saveSession(token, response.user?.username)
        return result
    }

    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> =
        safeApiCall { api.register(RegisterRequest(username, email, password)) }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
