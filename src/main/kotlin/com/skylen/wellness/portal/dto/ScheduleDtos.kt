package com.skylen.wellness.portal.dto

import com.skylen.wellness.portal.entity.Platform
import com.skylen.wellness.portal.entity.ScheduleStatus
import jakarta.validation.constraints.Future
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import java.time.LocalDateTime

data class SchedulePostRequest(
    @field:NotBlank(message = "Content is required")
    val content: String,
    
    val mediaId: Long? = null,
    
    @field:NotEmpty(message = "At least one platform is required")
    val platforms: Set<Platform>,
    
    @field:Future(message = "Scheduled time must be in the future")
    val scheduledAt: LocalDateTime
)

data class ScheduledPostResponse(
    val id: Long,
    val content: String,
    val mediaId: Long?,
    val platforms: Set<Platform>,
    val scheduledAt: LocalDateTime,
    val status: ScheduleStatus,
    val createdAt: LocalDateTime,
    val executedAt: LocalDateTime?,
    val errorMessage: String?
)
