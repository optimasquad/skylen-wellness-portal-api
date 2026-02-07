package com.skylen.wellness.portal.service

import com.skylen.wellness.portal.dto.PostHistoryResponse
import com.skylen.wellness.portal.entity.Platform
import com.skylen.wellness.portal.entity.PostStatus
import com.skylen.wellness.portal.repository.PostHistoryRepository
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class HistoryService(
    private val postHistoryRepository: PostHistoryRepository
) {
    
    fun getAllHistory(): List<PostHistoryResponse> {
        return postHistoryRepository.findAllByOrderByPostedAtDesc().map { toResponse(it) }
    }
    
    fun getHistoryByPlatform(platform: Platform): List<PostHistoryResponse> {
        return postHistoryRepository.findByPlatform(platform).map { toResponse(it) }
    }
    
    fun getHistoryByStatus(status: PostStatus): List<PostHistoryResponse> {
        return postHistoryRepository.findByStatus(status).map { toResponse(it) }
    }
    
    fun getHistoryByDateRange(start: LocalDateTime, end: LocalDateTime): List<PostHistoryResponse> {
        return postHistoryRepository.findByPostedAtBetween(start, end).map { toResponse(it) }
    }
    
    fun getHistoryByScheduledPostId(scheduledPostId: Long): List<PostHistoryResponse> {
        return postHistoryRepository.findByScheduledPostId(scheduledPostId).map { toResponse(it) }
    }
    
    private fun toResponse(history: com.skylen.wellness.portal.entity.PostHistory): PostHistoryResponse {
        return PostHistoryResponse(
            id = history.id,
            content = history.content,
            mediaId = history.mediaId,
            platform = history.platform,
            status = history.status,
            externalPostId = history.externalPostId,
            errorMessage = history.errorMessage,
            postedAt = history.postedAt,
            scheduledPostId = history.scheduledPostId
        )
    }
}
