package com.user.dto

data class AuthResponse(
    val user: UserResponse,
    val token: String,
    val tokenType: String = "Bearer",
)
