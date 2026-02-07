package com.skylen.wellness.portal.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "post_history")
data class PostHistory(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @Column(nullable = false, length = 5000)
    val content: String,
    
    @Column(name = "media_id")
    val mediaId: Long? = null,
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val platform: Platform,
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val status: PostStatus,
    
    @Column
    val externalPostId: String? = null,
    
    @Column(length = 1000)
    val errorMessage: String? = null,
    
    @Column(nullable = false)
    val postedAt: LocalDateTime = LocalDateTime.now(),
    
    @Column
    val scheduledPostId: Long? = null,
    
    @Column(nullable = false)
    val postedBy: String = "skylen"
)

enum class PostStatus {
    SUCCESS,
    FAILED,
    PENDING
}
