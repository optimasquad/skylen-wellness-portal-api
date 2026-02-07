package com.skylen.wellness.portal.controller

import com.skylen.wellness.portal.dto.ApiResponse
import com.skylen.wellness.portal.dto.SocialPostRequest
import com.skylen.wellness.portal.dto.SocialPostResponse
import com.skylen.wellness.portal.service.SocialMediaService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/social")
class SocialController(
    private val socialMediaService: SocialMediaService
) {
    
    @PostMapping("/post")
    fun postToSocialMedia(
        @Valid @RequestBody request: SocialPostRequest
    ): ResponseEntity<ApiResponse<List<SocialPostResponse>>> {
        val responses = socialMediaService.postToSocialMedia(request)
        val allSuccess = responses.all { it.success }
        
        return ResponseEntity.ok(
            ApiResponse(
                success = allSuccess,
                message = if (allSuccess) "Posted successfully to all platforms" else "Some posts failed",
                data = responses
            )
        )
    }
}
