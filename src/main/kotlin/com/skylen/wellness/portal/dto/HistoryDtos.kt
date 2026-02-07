package com.skylen.wellness.portal.dto

import com.skylen.wellness.portal.entity.Platform
import com.skylen.wellness.portal.entity.PostStatus
import java.time.LocalDateTime

data class PostHistoryResponse(
    val id: Long,
    val content: String,
    val mediaId: Long?,
    val platform: Platform,
    val status: PostStatus,
    val externalPostId: String?,
    val errorMessage: String?,
    val postedAt: LocalDateTime,
    val scheduledPostId: Long?
)
