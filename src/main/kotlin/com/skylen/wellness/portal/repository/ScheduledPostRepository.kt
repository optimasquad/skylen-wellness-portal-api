package com.skylen.wellness.portal.repository

import com.skylen.wellness.portal.entity.ScheduleStatus
import com.skylen.wellness.portal.entity.ScheduledPost
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface ScheduledPostRepository : JpaRepository<ScheduledPost, Long> {
    fun findByStatus(status: ScheduleStatus): List<ScheduledPost>
    
    fun findByStatusAndScheduledAtBefore(
        status: ScheduleStatus,
        dateTime: LocalDateTime
    ): List<ScheduledPost>
    
    fun findAllByOrderByScheduledAtAsc(): List<ScheduledPost>
    
    fun findByStatusInOrderByScheduledAtAsc(statuses: List<ScheduleStatus>): List<ScheduledPost>
}
