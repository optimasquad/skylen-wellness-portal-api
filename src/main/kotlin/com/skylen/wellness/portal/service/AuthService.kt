package com.skylen.wellness.portal.service

import com.skylen.wellness.portal.dto.LoginRequest
import com.skylen.wellness.portal.dto.LoginResponse
import com.skylen.wellness.portal.security.JwtService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val jwtService: JwtService,
    
    @Value("\${app.auth.username}")
    private val validUsername: String,
    
    @Value("\${app.auth.password}")
    private val validPassword: String
) {
    
    fun login(request: LoginRequest): LoginResponse {
        if (request.username != validUsername || request.password != validPassword) {
            throw InvalidCredentialsException("Invalid username or password")
        }
        
        val token = jwtService.generateToken(request.username)
        
        return LoginResponse(
            token = token,
            expiresIn = jwtService.getExpirationTime(),
            username = request.username
        )
    }
}

class InvalidCredentialsException(message: String) : RuntimeException(message)
