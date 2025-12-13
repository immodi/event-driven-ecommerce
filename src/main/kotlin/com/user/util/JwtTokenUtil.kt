package com.user.util

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.Date
import javax.crypto.SecretKey

@Component
class JwtTokenUtil(
    private val secret: String = System.getenv("JWT_SECRET") ?: throw IllegalArgumentException("JWT_SECRET must not be null"),
) {
//    private var secret: String = System.getenv("JWT_SECRET")

    @Value("\${jwt.expiration:86400000}")
    private val expiration: Long = 86400000

    private val key: SecretKey by lazy {
        Keys.hmacShaKeyFor(secret.toByteArray())
    }

    fun generateToken(
        email: String,
        userId: Long,
    ): String {
        val claims = mutableMapOf<String, Any>()
        claims["userId"] = userId

        return Jwts
            .builder()
            .setClaims(claims)
            .setSubject(email)
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + expiration))
            .signWith(key, SignatureAlgorithm.HS256)
            .compact()
    }

    fun getEmailFromToken(token: String): String =
        Jwts
            .parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .body
            .subject

    fun getUserIdFromToken(token: String): Long {
        val claims =
            Jwts
                .parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .body

        return when (val userIdAny = claims["userId"]) {
            is Number -> userIdAny.toLong()
            else -> throw IllegalArgumentException("Invalid userId in token")
        }
    }

    fun validateToken(token: String): Boolean =
        try {
            Jwts
                .parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
            true
        } catch (e: Exception) {
            false
        }
}
