package com.skylen.wellness.portal.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "scheduled_posts")
data class ScheduledPost(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @Column(nullable = false, length = 5000)
    val content: String,
    
    @Column(name = "media_id")
    val mediaId: Long? = null,
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "scheduled_post_platforms", joinColumns = [JoinColumn(name = "post_id")])
    @Column(name = "platform")
    @Enumerated(EnumType.STRING)
    val platforms: Set<Platform> = emptySet(),
    
    @Column(nullable = false)
    val scheduledAt: LocalDateTime,
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var status: ScheduleStatus = ScheduleStatus.PENDING,
    
    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @Column
    var executedAt: LocalDateTime? = null,
    
    @Column(length = 1000)
    var errorMessage: String? = null,
    
    @Column(nullable = false)
    val createdBy: String = "skylen"
)

enum class Platform {
    INSTAGRAM,
    FACEBOOK
}

enum class ScheduleStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED,
    CANCELLED
}
