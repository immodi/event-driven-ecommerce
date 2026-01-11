package com.user

import com.app.util.UserSessionUtil
import com.user.dto.LoginRequest
import com.user.dto.RegisterRequest
import com.user.util.JwtTokenUtil
import jakarta.servlet.http.HttpSession
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.ui.set
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/users")
class UserController
    @Autowired
    constructor(
        private val userService: UserServiceInterface,
        private val jwtTokenUtil: JwtTokenUtil,
    ) {
        private var userSessionUtil = UserSessionUtil(jwtTokenUtil)

        @GetMapping("/register")
        fun registerPage(
            session: HttpSession,
            model: Model,
        ): String {
            if (userSessionUtil.isUserAuthed(session)) {
                return "redirect:/user/profile"
            }

            model["registerRequest"] =
                RegisterRequest(
                    name = "",
                    email = "",
                    password = "",
                    confirmPassword = "",
                )
            model["pageTitle"] = "Register - Our Store"
            return "user/register"
        }

        @GetMapping("/login")
        fun loginPage(
            @RequestParam(required = false) error: String?,
            @RequestParam(required = false) logout: String?,
            session: HttpSession,
            model: Model,
        ): String {
            if (userSessionUtil.isUserAuthed(session)) {
                return "redirect:/users/profile"
            }

            model["loginRequest"] = LoginRequest(email = "", password = "")
            model["pageTitle"] = "Login - Our Store"

            if (error != null) {
                model["error"] = "Invalid email or password. Please try again."
            }

            if (logout != null) {
                model["message"] = "You have been logged out successfully."
            }

            return "user/login"
        }

        @GetMapping("/profile")
        fun profilePage(
            session: HttpSession,
            model: Model,
            redirectAttributes: RedirectAttributes,
        ): String {
            val sessionToken = userSessionUtil.getSessionToken(session)
            if (sessionToken.isNullOrBlank()) {
                redirectAttributes.addFlashAttribute("error", "Please log in first")
                return "redirect:/users/login"
            }

            return try {
                val userId = jwtTokenUtil.getUserIdFromToken(sessionToken)
                val user = userService.getUserById(userId)

                model.addAttribute("user", user)
                "user/profile"
            } catch (e: Exception) {
                print("unable to redirect to profile after login: ")
                println(e)

                userSessionUtil.clearSession(session)

                redirectAttributes.addFlashAttribute(
                    "error",
                    "Your session has expired. Please log in again.",
                )

                "redirect:/users/login"
            }
        }

        @PostMapping("/register")
        fun handleRegistration(
            @ModelAttribute("registerRequest") registerRequest: RegisterRequest,
            redirectAttributes: RedirectAttributes,
        ): String {
            try {
                userService.registerUser(registerRequest)
                redirectAttributes.addFlashAttribute("success", "Account created successfully!")
                return "redirect:/users/login"
            } catch (e: Exception) {
                redirectAttributes.addFlashAttribute("error", e.message ?: "Registration failed")
                redirectAttributes.addFlashAttribute("registerRequest", registerRequest)
                return "redirect:/users/register"
            }
        }

        @PostMapping("/login")
        fun handleLogin(
            @ModelAttribute("loginRequest") loginRequest: LoginRequest,
            session: HttpSession,
            redirectAttributes: RedirectAttributes,
        ): String {
            try {
                val authResponse = userService.authenticateUser(loginRequest)
//                session.setAttribute("jwt", authResponse.token)
                userSessionUtil.setSessionToken(session, authResponse.token)
                return "redirect:/users/profile"
            } catch (e: Exception) {
                redirectAttributes.addFlashAttribute("error", e.message ?: "Log in failed")
                redirectAttributes.addFlashAttribute("loginRequest", loginRequest)
                return "redirect:/users/login"
            }
        }

        @PostMapping("/logout")
        fun handleUserLogout(
            session: HttpSession,
            redirectAttributes: RedirectAttributes,
        ): String {
            userSessionUtil.clearSession(session)
            session.invalidate()

            redirectAttributes.addFlashAttribute("message", "You have been logged out successfully.")

            return "redirect:/users/login"
        }
    }
