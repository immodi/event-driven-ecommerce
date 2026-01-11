package com.user.dto

data class UserResponse(
    val id: Long,
    val name: String,
    val email: String,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)
