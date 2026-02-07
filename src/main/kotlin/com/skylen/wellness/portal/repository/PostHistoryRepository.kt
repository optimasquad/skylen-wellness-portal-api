package com.skylen.wellness.portal.repository

import com.skylen.wellness.portal.entity.Platform
import com.skylen.wellness.portal.entity.PostHistory
import com.skylen.wellness.portal.entity.PostStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface PostHistoryRepository : JpaRepository<PostHistory, Long> {
    fun findByPlatform(platform: Platform): List<PostHistory>
    fun findByStatus(status: PostStatus): List<PostHistory>
    fun findByPostedAtBetween(start: LocalDateTime, end: LocalDateTime): List<PostHistory>
    fun findAllByOrderByPostedAtDesc(): List<PostHistory>
    fun findByScheduledPostId(scheduledPostId: Long): List<PostHistory>
}
