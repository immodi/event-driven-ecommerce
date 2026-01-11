package com.user
import com.user.config.SecurityConfig
import com.user.dto.AuthResponse
import com.user.dto.LoginRequest
import com.user.dto.RegisterRequest
import com.user.dto.UserResponse
import com.user.util.JwtTokenUtil
import jakarta.persistence.EntityNotFoundException
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class UserServiceImpl(
    private val userRepository: UserRepository,
) : UserServiceInterface {
    private val tokenBlacklist = mutableSetOf<String>()
    private val passwordEncoder: BCryptPasswordEncoder = SecurityConfig().passwordEncoder()
    private val jwtTokenUtil: JwtTokenUtil = JwtTokenUtil()

    override fun registerUser(request: RegisterRequest): AuthResponse {
        // Check if passwords match
        if (request.password != request.confirmPassword) {
            throw IllegalArgumentException("Passwords do not match")
        }

        if (userRepository.existsByEmail(request.email)) {
            throw IllegalArgumentException("Email already registered")
        }

        // Create new user
        val user =
            User(
                name = request.name,
                email = request.email,
                passwordHash = passwordEncoder.encode(request.password),
            )

        // Save user
        val savedUser = userRepository.save(user)

        // Generate JWT token
        val token = jwtTokenUtil.generateToken(savedUser.email, savedUser.id)

        return AuthResponse(
            user =
                UserResponse(
                    id = savedUser.id,
                    name = savedUser.name,
                    email = savedUser.email,
                ),
            token = token,
        )
    }

    override fun authenticateUser(request: LoginRequest): AuthResponse {
        // Find user by email
        val user =
            userRepository.findByEmail(request.email)
                ?: throw IllegalArgumentException("Invalid email or password")

        // Verify password
        if (!passwordEncoder.matches(request.password, user.passwordHash)) {
            throw IllegalArgumentException("Invalid email or password")
        }

        // Generate JWT token
        val token = jwtTokenUtil.generateToken(user.email, user.id)

        return AuthResponse(
            user =
                UserResponse(
                    id = user.id,
                    name = user.name,
                    email = user.email,
                ),
            token = token,
        )
    }

    override fun getUserById(id: Long): UserResponse {
        val user =
            userRepository
                .findById(id)
                .orElseThrow { EntityNotFoundException("User not found with id: $id") }

        return UserResponse(
            id = user.id,
            name = user.name,
            email = user.email,
        )
    }

    override fun getUserByEmail(email: String): UserResponse {
        val user =
            userRepository.findByEmail(email)
                ?: throw EntityNotFoundException("User not found with email: $email")

        return UserResponse(
            id = user.id,
            name = user.name,
            email = user.email,
        )
    }

    override fun deleteUser(id: Long) {
        if (!userRepository.existsById(id)) {
            throw EntityNotFoundException("User not found with id: $id")
        }
        userRepository.deleteById(id)
    }

    override fun validateToken(token: String): UserResponse? {
        return try {
            if (tokenBlacklist.contains(token)) {
                return null
            }

            val email = jwtTokenUtil.getEmailFromToken(token)
            val userId = jwtTokenUtil.getUserIdFromToken(token)

            getUserById(userId)
        } catch (e: Exception) {
            null
        }
    }

    override fun logout(token: String) {
        tokenBlacklist.add(token)
        // In production, you might want to store blacklisted tokens in Redis
        // with expiration time matching the token's remaining validity
    }

    override fun getAllUsers(): List<UserResponse> =
        userRepository.findAll().map { user ->
            UserResponse(
                id = user.id,
                name = user.name,
                email = user.email,
            )
        }

    private fun UserRepository.existsByEmail(email: String): Boolean = this.findByEmail(email) != null
}
