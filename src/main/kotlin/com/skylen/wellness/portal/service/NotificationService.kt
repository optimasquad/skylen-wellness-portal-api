package com.skylen.wellness.portal.service

import com.skylen.wellness.portal.dto.EmailNotificationRequest
import com.skylen.wellness.portal.dto.NotificationResponse
import com.skylen.wellness.portal.dto.WhatsAppNotificationRequest
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.MimeMessageHelper
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.client.WebClient
import java.util.UUID

@Service
class NotificationService(
    private val mailSender: JavaMailSender,
    
    @Value("\${spring.mail.username}")
    private val fromEmail: String,
    
    @Value("\${whatsapp.api.base-url}")
    private val whatsappBaseUrl: String,
    
    @Value("\${whatsapp.api.access-token}")
    private val whatsappAccessToken: String,
    
    @Value("\${whatsapp.api.phone-number-id}")
    private val whatsappPhoneNumberId: String
) {
    private val logger = LoggerFactory.getLogger(NotificationService::class.java)
    
    private val webClient = WebClient.builder()
        .baseUrl(whatsappBaseUrl)
        .build()
    
    fun sendWhatsAppNotification(request: WhatsAppNotificationRequest): NotificationResponse {
        if (whatsappAccessToken.isBlank() || whatsappPhoneNumberId.isBlank()) {
            return NotificationResponse(
                success = false,
                message = "WhatsApp API credentials not configured. Please set WHATSAPP_ACCESS_TOKEN and WHATSAPP_PHONE_NUMBER_ID environment variables."
            )
        }
        
        return try {
            val messageBody = if (request.templateName != null) {
                // Template message
                mapOf(
                    "messaging_product" to "whatsapp",
                    "to" to request.phoneNumber,
                    "type" to "template",
                    "template" to mapOf(
                        "name" to request.templateName,
                        "language" to mapOf("code" to "en"),
                        "components" to (request.templateParams?.map { (key, value) ->
                            mapOf(
                                "type" to "body",
                                "parameters" to listOf(mapOf("type" to "text", "text" to value))
                            )
                        } ?: emptyList())
                    )
                )
            } else {
                // Text message
                mapOf(
                    "messaging_product" to "whatsapp",
                    "to" to request.phoneNumber,
                    "type" to "text",
                    "text" to mapOf("body" to request.message)
                )
            }
            
            val response = webClient.post()
                .uri("/$whatsappPhoneNumberId/messages")
                .header("Authorization", "Bearer $whatsappAccessToken")
                .header("Content-Type", "application/json")
                .body(BodyInserters.fromValue(messageBody))
                .retrieve()
                .bodyToMono(Map::class.java)
                .block()
            
            val messageId = (response?.get("messages") as? List<*>)?.firstOrNull()?.let { 
                (it as? Map<*, *>)?.get("id")?.toString() 
            }
            
            NotificationResponse(
                success = true,
                message = "WhatsApp notification sent successfully",
                messageId = messageId
            )
        } catch (e: Exception) {
            logger.error("Failed to send WhatsApp notification", e)
            NotificationResponse(
                success = false,
                message = "Failed to send WhatsApp notification: ${e.message}"
            )
        }
    }
    
    fun sendEmailNotification(request: EmailNotificationRequest): NotificationResponse {
        if (fromEmail.isBlank()) {
            return NotificationResponse(
                success = false,
                message = "Gmail SMTP credentials not configured. Please set GMAIL_USERNAME and GMAIL_APP_PASSWORD environment variables."
            )
        }
        
        return try {
            val mimeMessage = mailSender.createMimeMessage()
            val helper = MimeMessageHelper(mimeMessage, true, "UTF-8")
            
            helper.setFrom(fromEmail)
            helper.setTo(request.to)
            helper.setSubject(request.subject)
            helper.setText(request.body, request.isHtml)
            
            request.cc?.forEach { helper.addCc(it) }
            request.bcc?.forEach { helper.addBcc(it) }
            
            mailSender.send(mimeMessage)
            
            val messageId = UUID.randomUUID().toString()
            
            logger.info("Email sent successfully to ${request.to}")
            
            NotificationResponse(
                success = true,
                message = "Email sent successfully to ${request.to}",
                messageId = messageId
            )
        } catch (e: Exception) {
            logger.error("Failed to send email notification", e)
            NotificationResponse(
                success = false,
                message = "Failed to send email: ${e.message}"
            )
        }
    }
}
