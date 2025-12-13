package com.user

import com.app.Application
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.test.context.ContextConfiguration
import kotlin.test.assertEquals

@DataJpaTest
@AutoConfigureTestEntityManager
@ContextConfiguration(classes = [Application::class])
class UserRepositoryTest {
    @Autowired
    private lateinit var userRepository: UserRepository

    @Test
    fun `should save user with required fields`() {
        val user = User(name = "Alice", email = "alice@test.com", passwordHash = "password123")
        val saved = userRepository.save(user)

        assertNotNull(saved.id)
        assertEquals("Alice", saved.name)
        assertEquals("alice@test.com", saved.email)
        assertEquals("password123", saved.passwordHash)
    }

    @Test
    fun `should find user by email`() {
        userRepository.save(User(name = "Bob", email = "bob@test.com", passwordHash = "hash1"))
        userRepository.save(User(name = "Charlie", email = "charlie@test.com", passwordHash = "hash2"))

        val found = userRepository.findByEmail("bob@test.com")
        assertNotNull(found)
        assertEquals("Bob", found?.name)
    }

    @Test
    fun `should return null when email does not exist`() {
        val found = userRepository.findByEmail("nonexistent@test.com")
        assertNull(found)
    }

    @Test
    fun `should count all users`() {
        userRepository.save(User(name = "User1", email = "user1@test.com", passwordHash = "p1"))
        userRepository.save(User(name = "User2", email = "user2@test.com", passwordHash = "p2"))

        val count = userRepository.count()
        assertEquals(2, count)
    }

    @Test
    fun `should delete a user`() {
        val user = userRepository.save(User(name = "DeleteMe", email = "deleteme@test.com", passwordHash = "hash"))
        userRepository.deleteById(user.id)

        val found = userRepository.findById(user.id).orElse(null)
        assertNull(found)
    }
}
