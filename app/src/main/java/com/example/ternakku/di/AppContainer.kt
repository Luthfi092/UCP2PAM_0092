package com.example.ternakku.di

import android.content.Context
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

/** Dependency injection manual: membuat objek sekali dan dipakai bersama. */
class AppContainer(context: Context) {
    private val tokenManager = TokenManager(context.applicationContext)
    private val apiService: ApiService = RetrofitClient.create(tokenManager)

    val authRepository = AuthRepository(apiService, tokenManager)
    val hewanRepository = HewanRepository(apiService)
}
