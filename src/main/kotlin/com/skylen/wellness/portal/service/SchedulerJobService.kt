package com.skylen.wellness.portal.service

import com.skylen.wellness.portal.dto.SocialPostRequest
import com.skylen.wellness.portal.entity.ScheduleStatus
import com.skylen.wellness.portal.repository.ScheduledPostRepository
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class SchedulerJobService(
    private val scheduledPostRepository: ScheduledPostRepository,
    private val socialMediaService: SocialMediaService,
    private val scheduleService: ScheduleService
) {
    private val logger = LoggerFactory.getLogger(SchedulerJobService::class.java)
    
    @Scheduled(fixedRate = 60000) // Run every minute
    @Transactional
    fun executeScheduledPosts() {
        logger.debug("Checking for scheduled posts to execute...")
        
        val postsToExecute = scheduledPostRepository.findByStatusAndScheduledAtBefore(
            ScheduleStatus.PENDING,
            LocalDateTime.now()
        )
        
        if (postsToExecute.isEmpty()) {
            return
        }
        
        logger.info("Found ${postsToExecute.size} scheduled post(s) to execute")
        
        for (post in postsToExecute) {
            try {
                // Mark as processing
                scheduleService.updateStatus(post.id, ScheduleStatus.PROCESSING)
                
                logger.info("Executing scheduled post ${post.id} for platforms: ${post.platforms}")
                
                val request = SocialPostRequest(
                    content = post.content,
                    mediaId = post.mediaId,
                    platforms = post.platforms
                )
                
                val responses = socialMediaService.postToSocialMedia(request, post.id)
                
                // Check if all posts were successful
                val allSuccess = responses.all { it.success }
                val failedPlatforms = responses.filter { !it.success }.map { it.platform }
                
                if (allSuccess) {
                    scheduleService.updateStatus(post.id, ScheduleStatus.COMPLETED)
                    logger.info("Successfully executed scheduled post ${post.id}")
                } else {
                    val errorMessage = "Failed for platforms: ${failedPlatforms.joinToString()}"
                    scheduleService.updateStatus(post.id, ScheduleStatus.FAILED, errorMessage)
                    logger.warn("Scheduled post ${post.id} partially failed: $errorMessage")
                }
                
            } catch (e: Exception) {
                logger.error("Error executing scheduled post ${post.id}", e)
                scheduleService.updateStatus(post.id, ScheduleStatus.FAILED, e.message)
            }
        }
    }
}
