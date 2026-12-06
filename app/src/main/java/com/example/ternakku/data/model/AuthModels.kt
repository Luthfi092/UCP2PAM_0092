package com.example.ternakku.data.model

// Body request ke endpoint /auth
data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// Response dari endpoint /auth
data class User(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: User? = null
)

data class RegisterResponse(
    val message: String? = null,
    val data: User? = null
)

// Format error dari backend:
// { "message": "..." } atau { "success": false, "errors": [ { "msg": "..." } ] }
data class ValidationError(
    val msg: String? = null,
    val path: String? = null
)

data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationError>? = null
)
