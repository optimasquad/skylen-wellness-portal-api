package com.skylen.wellness.portal.service

import com.skylen.wellness.portal.dto.SchedulePostRequest
import com.skylen.wellness.portal.dto.ScheduledPostResponse
import com.skylen.wellness.portal.entity.ScheduleStatus
import com.skylen.wellness.portal.entity.ScheduledPost
import com.skylen.wellness.portal.repository.ScheduledPostRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ScheduleService(
    private val scheduledPostRepository: ScheduledPostRepository
) {
    
    @Transactional
    fun schedulePost(request: SchedulePostRequest): ScheduledPostResponse {
        val scheduledPost = ScheduledPost(
            content = request.content,
            mediaId = request.mediaId,
            platforms = request.platforms,
            scheduledAt = request.scheduledAt
        )
        
        val saved = scheduledPostRepository.save(scheduledPost)
        return toResponse(saved)
    }
    
    fun getAllScheduledPosts(): List<ScheduledPostResponse> {
        return scheduledPostRepository.findAllByOrderByScheduledAtAsc().map { toResponse(it) }
    }
    
    fun getPendingScheduledPosts(): List<ScheduledPostResponse> {
        return scheduledPostRepository.findByStatusInOrderByScheduledAtAsc(
            listOf(ScheduleStatus.PENDING, ScheduleStatus.PROCESSING)
        ).map { toResponse(it) }
    }
    
    fun getScheduledPostById(id: Long): ScheduledPost {
        return scheduledPostRepository.findById(id)
            .orElseThrow { ScheduledPostNotFoundException("Scheduled post not found with id: $id") }
    }
    
    @Transactional
    fun cancelScheduledPost(id: Long) {
        val scheduledPost = getScheduledPostById(id)
        
        if (scheduledPost.status != ScheduleStatus.PENDING) {
            throw IllegalStateException("Cannot cancel a post that is not in PENDING status")
        }
        
        scheduledPost.status = ScheduleStatus.CANCELLED
        scheduledPostRepository.save(scheduledPost)
    }
    
    @Transactional
    fun updateStatus(id: Long, status: ScheduleStatus, errorMessage: String? = null) {
        val scheduledPost = getScheduledPostById(id)
        scheduledPost.status = status
        scheduledPost.errorMessage = errorMessage
        
        if (status == ScheduleStatus.COMPLETED || status == ScheduleStatus.FAILED) {
            scheduledPost.executedAt = java.time.LocalDateTime.now()
        }
        
        scheduledPostRepository.save(scheduledPost)
    }
    
    private fun toResponse(scheduledPost: ScheduledPost): ScheduledPostResponse {
        return ScheduledPostResponse(
            id = scheduledPost.id,
            content = scheduledPost.content,
            mediaId = scheduledPost.mediaId,
            platforms = scheduledPost.platforms,
            scheduledAt = scheduledPost.scheduledAt,
            status = scheduledPost.status,
            createdAt = scheduledPost.createdAt,
            executedAt = scheduledPost.executedAt,
            errorMessage = scheduledPost.errorMessage
        )
    }
}

class ScheduledPostNotFoundException(message: String) : RuntimeException(message)
