package com.skylen.wellness.portal.controller

import com.skylen.wellness.portal.dto.ApiResponse
import com.skylen.wellness.portal.dto.LoginRequest
import com.skylen.wellness.portal.dto.LoginResponse
import com.skylen.wellness.portal.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authService: AuthService
) {
    
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<ApiResponse<LoginResponse>> {
        val response = authService.login(request)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Login successful",
                data = response
            )
        )
    }
}
