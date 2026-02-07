package com.skylen.wellness.portal.controller

import com.skylen.wellness.portal.dto.ApiResponse
import com.skylen.wellness.portal.dto.SchedulePostRequest
import com.skylen.wellness.portal.dto.ScheduledPostResponse
import com.skylen.wellness.portal.service.ScheduleService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/schedule")
class ScheduleController(
    private val scheduleService: ScheduleService
) {
    
    @PostMapping
    fun schedulePost(
        @Valid @RequestBody request: SchedulePostRequest
    ): ResponseEntity<ApiResponse<ScheduledPostResponse>> {
        val response = scheduleService.schedulePost(request)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Post scheduled successfully",
                data = response
            )
        )
    }
    
    @GetMapping
    fun getAllScheduledPosts(): ResponseEntity<ApiResponse<List<ScheduledPostResponse>>> {
        val posts = scheduleService.getAllScheduledPosts()
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Scheduled posts retrieved successfully",
                data = posts
            )
        )
    }
    
    @GetMapping("/pending")
    fun getPendingScheduledPosts(): ResponseEntity<ApiResponse<List<ScheduledPostResponse>>> {
        val posts = scheduleService.getPendingScheduledPosts()
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Pending scheduled posts retrieved successfully",
                data = posts
            )
        )
    }
    
    @GetMapping("/{id}")
    fun getScheduledPostById(@PathVariable id: Long): ResponseEntity<ApiResponse<ScheduledPostResponse>> {
        val post = scheduleService.getScheduledPostById(id)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Scheduled post retrieved successfully",
                data = ScheduledPostResponse(
                    id = post.id,
                    content = post.content,
                    mediaId = post.mediaId,
                    platforms = post.platforms,
                    scheduledAt = post.scheduledAt,
                    status = post.status,
                    createdAt = post.createdAt,
                    executedAt = post.executedAt,
                    errorMessage = post.errorMessage
                )
            )
        )
    }
    
    @DeleteMapping("/{id}")
    fun cancelScheduledPost(@PathVariable id: Long): ResponseEntity<ApiResponse<Unit>> {
        scheduleService.cancelScheduledPost(id)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Scheduled post cancelled successfully"
            )
        )
    }
}
