package com.app.util

import com.user.util.JwtTokenUtil
import jakarta.servlet.http.HttpSession

class UserSessionUtil(
    private val jwtTokenUtil: JwtTokenUtil,
) {
    companion object {
        private const val SESSION_TOKEN_KEY = "jwt"
    }

    fun isUserAuthed(session: HttpSession): Boolean {
        val token =
            session.getAttribute(SESSION_TOKEN_KEY) as? String
                ?: return false

        return jwtTokenUtil.validateToken(token)
    }

    fun getSessionToken(session: HttpSession): String? = session.getAttribute(SESSION_TOKEN_KEY) as? String

    fun setSessionToken(
        session: HttpSession,
        token: String,
    ) {
        session.setAttribute(SESSION_TOKEN_KEY, token)
    }

    fun clearSession(session: HttpSession) {
        session.removeAttribute(SESSION_TOKEN_KEY)
    }
}
