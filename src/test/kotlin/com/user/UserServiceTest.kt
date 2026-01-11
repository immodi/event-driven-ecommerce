package com.user

import com.app.Application
import com.user.dto.LoginRequest
import com.user.dto.RegisterRequest
import com.user.util.JwtTokenUtil
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.test.context.ContextConfiguration
import kotlin.test.assertEquals

@DataJpaTest
@AutoConfigureTestEntityManager
@Import(UserServiceTest.TestConfig::class)
@ContextConfiguration(
    classes = [
        Application::class,
        UserServiceImpl::class,
    ],
)
class UserServiceTest {
    @Autowired
    private lateinit var userService: UserServiceInterface

    @Autowired
    private lateinit var userRepository: UserRepository

    class TestConfig {
        @Bean
        fun passwordEncoder(): BCryptPasswordEncoder = BCryptPasswordEncoder()

        @Bean
        fun jwtTokenUtil(): JwtTokenUtil {
            val key = Keys.secretKeyFor(SignatureAlgorithm.HS256)
            return JwtTokenUtil(secret = key.encoded.toString(Charsets.ISO_8859_1))
        }
    }

    @Test
    fun `should register new user`() {
        val request =
            RegisterRequest(
                name = "Ahmed",
                email = "ahmed@test.com",
                password = "password123",
                confirmPassword = "password123",
            )

        val response = userService.registerUser(request)

        assertNotNull(response.token)
        assertEquals("Ahmed", response.user.name)
        assertEquals("ahmed@test.com", response.user.email)

        val savedUser = userRepository.findByEmail("ahmed@test.com")
        assertNotNull(savedUser)
    }

    @Test
    fun `should not register user if passwords do not match`() {
        val request =
            RegisterRequest(
                name = "User",
                email = "user@test.com",
                password = "pass1",
                confirmPassword = "pass2",
            )

        val exception =
            assertThrows(IllegalArgumentException::class.java) {
                userService.registerUser(request)
            }

        assertTrue(exception.message!!.contains("Passwords do not match"))
    }

    @Test
    fun `should not register duplicate email`() {
        val request =
            RegisterRequest(
                name = "User",
                email = "duplicate@test.com",
                password = "password",
                confirmPassword = "password",
            )

        userService.registerUser(request)

        val exception =
            assertThrows(IllegalArgumentException::class.java) {
                userService.registerUser(request)
            }

        assertTrue(exception.message!!.contains("Email already registered"))
    }

    @Test
    fun `should authenticate user with valid credentials`() {
        userService.registerUser(
            RegisterRequest(
                name = "Login User",
                email = "login@test.com",
                password = "password",
                confirmPassword = "password",
            ),
        )

        val response =
            userService.authenticateUser(
                LoginRequest(
                    email = "login@test.com",
                    password = "password",
                ),
            )

        assertNotNull(response.token)
        assertEquals("Login User", response.user.name)
    }

    @Test
    fun `should reject authentication with wrong password`() {
        userService.registerUser(
            RegisterRequest(
                name = "Wrong Pass",
                email = "wrong@test.com",
                password = "correct",
                confirmPassword = "correct",
            ),
        )

        val exception =
            assertThrows(IllegalArgumentException::class.java) {
                userService.authenticateUser(
                    LoginRequest(
                        email = "wrong@test.com",
                        password = "incorrect",
                    ),
                )
            }

        assertTrue(exception.message!!.contains("Invalid email or password"))
    }

    @Test
    fun `should get user by id`() {
        val response =
            userService.registerUser(
                RegisterRequest(
                    name = "Find Me",
                    email = "find@test.com",
                    password = "password",
                    confirmPassword = "password",
                ),
            )

        val user = userService.getUserById(response.user.id)

        assertEquals("Find Me", user.name)
        assertEquals("find@test.com", user.email)
    }

    @Test
    fun `should throw when user not found by id`() {
        val exception =
            assertThrows(EntityNotFoundException::class.java) {
                userService.getUserById(999L)
            }

        assertTrue(exception.message!!.contains("User not found"))
    }

    @Test
    fun `should get user by email`() {
        userService.registerUser(
            RegisterRequest(
                name = "Email User",
                email = "email@test.com",
                password = "password",
                confirmPassword = "password",
            ),
        )

        val user = userService.getUserByEmail("email@test.com")

        assertEquals("Email User", user.name)
    }

    @Test
    fun `should delete user`() {
        val response =
            userService.registerUser(
                RegisterRequest(
                    name = "Delete Me",
                    email = "delete@test.com",
                    password = "password",
                    confirmPassword = "password",
                ),
            )

        userService.deleteUser(response.user.id)

        val found = userRepository.findById(response.user.id)
        assertTrue(found.isEmpty)
    }

    @Test
    fun `should return all users`() {
        userService.registerUser(
            RegisterRequest(
                name = "User1",
                email = "u1@test.com",
                password = "password",
                confirmPassword = "password",
            ),
        )

        userService.registerUser(
            RegisterRequest(
                name = "User2",
                email = "u2@test.com",
                password = "password",
                confirmPassword = "password",
            ),
        )

        val users = userService.getAllUsers()

        assertEquals(2, users.size)
    }

    @Test
    fun `logout should invalidate token`() {
        val response =
            userService.registerUser(
                RegisterRequest(
                    name = "Logout User",
                    email = "logout@test.com",
                    password = "password",
                    confirmPassword = "password",
                ),
            )

        userService.logout(response.token)

        val validated = userService.validateToken(response.token)

        assertNull(validated)
    }
}
