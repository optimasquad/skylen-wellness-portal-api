package com.skylen.wellness.portal.dto

import com.skylen.wellness.portal.entity.Platform
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty

data class SocialPostRequest(
    @field:NotBlank(message = "Content is required")
    val content: String,
    
    val mediaId: Long? = null,
    
    @field:NotEmpty(message = "At least one platform is required")
    val platforms: Set<Platform>
)

data class SocialPostResponse(
    val success: Boolean,
    val platform: Platform,
    val postId: String?,
    val message: String
)
