package com.skylen.wellness.portal.controller

import com.skylen.wellness.portal.dto.ApiResponse
import com.skylen.wellness.portal.dto.EmailNotificationRequest
import com.skylen.wellness.portal.dto.NotificationResponse
import com.skylen.wellness.portal.dto.WhatsAppNotificationRequest
import com.skylen.wellness.portal.service.NotificationService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/notifications")
class NotificationController(
    private val notificationService: NotificationService
) {
    
    @PostMapping("/whatsapp")
    fun sendWhatsAppNotification(
        @Valid @RequestBody request: WhatsAppNotificationRequest
    ): ResponseEntity<ApiResponse<NotificationResponse>> {
        val response = notificationService.sendWhatsAppNotification(request)
        return ResponseEntity.ok(
            ApiResponse(
                success = response.success,
                message = response.message,
                data = response
            )
        )
    }
    
    @PostMapping("/email")
    fun sendEmailNotification(
        @Valid @RequestBody request: EmailNotificationRequest
    ): ResponseEntity<ApiResponse<NotificationResponse>> {
        val response = notificationService.sendEmailNotification(request)
        return ResponseEntity.ok(
            ApiResponse(
                success = response.success,
                message = response.message,
                data = response
            )
        )
    }
}
