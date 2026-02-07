package com.skylen.wellness.portal.controller

import com.skylen.wellness.portal.dto.ApiResponse
import com.skylen.wellness.portal.dto.PostHistoryResponse
import com.skylen.wellness.portal.entity.Platform
import com.skylen.wellness.portal.entity.PostStatus
import com.skylen.wellness.portal.service.HistoryService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/history")
class HistoryController(
    private val historyService: HistoryService
) {
    
    @GetMapping
    fun getAllHistory(
        @RequestParam(required = false) platform: Platform?,
        @RequestParam(required = false) status: PostStatus?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) startDate: LocalDateTime?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) endDate: LocalDateTime?
    ): ResponseEntity<ApiResponse<List<PostHistoryResponse>>> {
        val history = when {
            platform != null -> historyService.getHistoryByPlatform(platform)
            status != null -> historyService.getHistoryByStatus(status)
            startDate != null && endDate != null -> historyService.getHistoryByDateRange(startDate, endDate)
            else -> historyService.getAllHistory()
        }
        
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Post history retrieved successfully",
                data = history
            )
        )
    }
    
    @GetMapping("/scheduled/{scheduledPostId}")
    fun getHistoryByScheduledPost(
        @PathVariable scheduledPostId: Long
    ): ResponseEntity<ApiResponse<List<PostHistoryResponse>>> {
        val history = historyService.getHistoryByScheduledPostId(scheduledPostId)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Post history for scheduled post retrieved successfully",
                data = history
            )
        )
    }
}
