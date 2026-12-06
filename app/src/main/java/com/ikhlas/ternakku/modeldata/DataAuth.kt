package com.ikhlas.ternakku.modeldata

import kotlinx.serialization.Serializable

// Body POST /auth/login
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

// Body POST /auth/register
@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// Data pengguna di dalam respons login
@Serializable
data class UserInfo(
    val id: String,
    val username: String
)

// Respons login -> { message, token, user: { id, username } }
@Serializable
data class LoginResponse(
    val message: String = "",
    val token: String? = null,
    val user: UserInfo? = null
)

// Respons register -> { message, data: { ... } }
@Serializable
data class RegisterResponse(
    val message: String = ""
)
