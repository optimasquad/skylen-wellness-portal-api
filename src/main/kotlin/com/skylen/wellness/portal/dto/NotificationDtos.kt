package com.skylen.wellness.portal.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Email

data class WhatsAppNotificationRequest(
    @field:NotBlank(message = "Phone number is required")
    val phoneNumber: String,
    
    @field:NotBlank(message = "Message is required")
    val message: String,
    
    val templateName: String? = null,
    val templateParams: Map<String, String>? = null
)

data class EmailNotificationRequest(
    @field:NotBlank(message = "Recipient email is required")
    @field:Email(message = "Invalid email format")
    val to: String,
    
    @field:NotBlank(message = "Subject is required")
    val subject: String,
    
    @field:NotBlank(message = "Body is required")
    val body: String,
    
    val isHtml: Boolean = false,
    val cc: List<String>? = null,
    val bcc: List<String>? = null
)

data class NotificationResponse(
    val success: Boolean,
    val message: String,
    val messageId: String? = null
)
