package com.skylen.wellness.portal.service

import com.skylen.wellness.portal.dto.MediaResponse
import com.skylen.wellness.portal.dto.TextMediaRequest
import com.skylen.wellness.portal.entity.Media
import com.skylen.wellness.portal.entity.MediaType
import com.skylen.wellness.portal.repository.MediaRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.*

@Service
class MediaService(
    private val mediaRepository: MediaRepository,
    
    @Value("\${storage.upload-dir}")
    private val uploadDir: String
) {
    
    init {
        val uploadPath = Paths.get(uploadDir)
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath)
        }
    }
    
    fun uploadFile(file: MultipartFile): MediaResponse {
        val originalFileName = file.originalFilename ?: "unknown"
        val fileExtension = originalFileName.substringAfterLast(".", "")
        val fileName = "${UUID.randomUUID()}.$fileExtension"
        val filePath = Paths.get(uploadDir, fileName)
        
        Files.copy(file.inputStream, filePath, StandardCopyOption.REPLACE_EXISTING)
        
        val mediaType = determineMediaType(file.contentType ?: "application/octet-stream")
        
        val media = Media(
            fileName = fileName,
            originalFileName = originalFileName,
            mediaType = mediaType,
            filePath = filePath.toString(),
            fileSize = file.size,
            mimeType = file.contentType ?: "application/octet-stream"
        )
        
        val savedMedia = mediaRepository.save(media)
        return toResponse(savedMedia)
    }
    
    fun uploadText(request: TextMediaRequest): MediaResponse {
        val fileName = request.fileName ?: "${UUID.randomUUID()}.txt"
        val filePath = Paths.get(uploadDir, fileName)
        
        Files.writeString(filePath, request.content)
        
        val media = Media(
            fileName = fileName,
            originalFileName = fileName,
            mediaType = MediaType.TEXT,
            filePath = filePath.toString(),
            textContent = request.content,
            fileSize = request.content.toByteArray().size.toLong(),
            mimeType = "text/plain"
        )
        
        val savedMedia = mediaRepository.save(media)
        return toResponse(savedMedia)
    }
    
    fun getAllMedia(): List<MediaResponse> {
        return mediaRepository.findAllByOrderByUploadedAtDesc().map { toResponse(it) }
    }
    
    fun getMediaById(id: Long): Media {
        return mediaRepository.findById(id)
            .orElseThrow { MediaNotFoundException("Media not found with id: $id") }
    }
    
    fun deleteMedia(id: Long) {
        val media = getMediaById(id)
        
        // Delete file from disk
        val filePath = Paths.get(media.filePath)
        if (Files.exists(filePath)) {
            Files.delete(filePath)
        }
        
        mediaRepository.delete(media)
    }
    
    private fun determineMediaType(mimeType: String): MediaType {
        return when {
            mimeType.startsWith("image/") -> MediaType.IMAGE
            mimeType.startsWith("video/") -> MediaType.VIDEO
            mimeType.startsWith("text/") -> MediaType.TEXT
            else -> MediaType.TEXT
        }
    }
    
    private fun toResponse(media: Media): MediaResponse {
        return MediaResponse(
            id = media.id,
            fileName = media.fileName,
            originalFileName = media.originalFileName,
            mediaType = media.mediaType,
            textContent = media.textContent,
            fileSize = media.fileSize,
            mimeType = media.mimeType,
            uploadedAt = media.uploadedAt,
            downloadUrl = "/uploads/${media.fileName}"
        )
    }
}

class MediaNotFoundException(message: String) : RuntimeException(message)
