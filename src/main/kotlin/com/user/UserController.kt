package com.user

import com.user.dto.LoginRequest
import com.user.dto.RegisterRequest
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
    ) {
        @GetMapping("/register")
        fun registerPage(model: Model): String {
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
            model: Model,
        ): String {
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

//    @GetMapping("/profile")
//    fun profilePage(model: Model): String {
//
//        // TODO: Replace mock user with actual UserDetails or DB user
//        val mockUser = mapOf(
//            "id" to 1,
//            "name" to "John Doe",
//            "email" to "john.doe@example.com",
//            "joinDate" to "January 15, 2024",
//            "orders" to 5,
//            "totalSpent" to "$349.85"
//        )
//
//        model["user"] = mockUser
//        model["pageTitle"] = "My Profile - Our Store"
//
//        return "user/profile"
//    }

        @PostMapping("/register")
        fun handleRegistration(
            @ModelAttribute("registerRequest") registerRequest: RegisterRequest,
            redirectAttributes: RedirectAttributes,
        ): String =
            try {
                userService.registerUser(registerRequest)
                redirectAttributes.addFlashAttribute("success", "Account created successfully!")
                "redirect:/users/login"
            } catch (e: Exception) {
                redirectAttributes.addFlashAttribute("error", e.message ?: "Registration failed")
                redirectAttributes.addFlashAttribute("registerRequest", registerRequest)
                "redirect:/users/register"
            }

        @PostMapping("/login")
        fun handleLogin(
            @ModelAttribute("loginRequest") loginRequest: LoginRequest,
            session: HttpSession,
            redirectAttributes: RedirectAttributes,
        ): String =
            try {
                val authResponse = userService.authenticateUser(loginRequest)
                session.setAttribute("jwt", authResponse.token)
                "redirect:/"
            } catch (e: Exception) {
                redirectAttributes.addFlashAttribute("error", e.message ?: "Log in failed")
                redirectAttributes.addFlashAttribute("loginRequest", loginRequest)
                "redirect:/users/login"
            }
    }
