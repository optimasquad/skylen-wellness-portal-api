package com.skylen.wellness.portal.dto

import com.skylen.wellness.portal.entity.MediaType
import java.time.LocalDateTime

data class MediaResponse(
    val id: Long,
    val fileName: String,
    val originalFileName: String,
    val mediaType: MediaType,
    val textContent: String?,
    val fileSize: Long,
    val mimeType: String,
    val uploadedAt: LocalDateTime,
    val downloadUrl: String
)

data class TextMediaRequest(
    val content: String,
    val fileName: String? = null
)
