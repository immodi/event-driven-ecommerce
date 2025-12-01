package com.user

import com.user.dto.AuthResponse
import com.user.dto.LoginRequest
import com.user.dto.RegisterRequest
import com.user.dto.UserResponse

interface UserServiceInterface {
    fun registerUser(request: RegisterRequest): AuthResponse

    fun authenticateUser(request: LoginRequest): AuthResponse

    fun getUserById(id: Long): UserResponse

    fun getUserByEmail(email: String): UserResponse

    fun deleteUser(id: Long)

    fun validateToken(token: String): UserResponse?

    fun logout(token: String)

    fun getAllUsers(): List<UserResponse>
}
