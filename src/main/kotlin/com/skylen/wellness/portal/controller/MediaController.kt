package com.skylen.wellness.portal.controller

import com.skylen.wellness.portal.dto.ApiResponse
import com.skylen.wellness.portal.dto.MediaResponse
import com.skylen.wellness.portal.dto.TextMediaRequest
import com.skylen.wellness.portal.service.MediaService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/media")
class MediaController(
    private val mediaService: MediaService
) {
    
    @PostMapping("/upload")
    fun uploadFile(
        @RequestParam("file") file: MultipartFile
    ): ResponseEntity<ApiResponse<MediaResponse>> {
        val response = mediaService.uploadFile(file)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "File uploaded successfully",
                data = response
            )
        )
    }
    
    @PostMapping("/upload/text")
    fun uploadText(
        @RequestBody request: TextMediaRequest
    ): ResponseEntity<ApiResponse<MediaResponse>> {
        val response = mediaService.uploadText(request)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Text content uploaded successfully",
                data = response
            )
        )
    }
    
    @GetMapping
    fun getAllMedia(): ResponseEntity<ApiResponse<List<MediaResponse>>> {
        val media = mediaService.getAllMedia()
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Media retrieved successfully",
                data = media
            )
        )
    }
    
    @GetMapping("/{id}")
    fun getMediaById(@PathVariable id: Long): ResponseEntity<ApiResponse<MediaResponse>> {
        val media = mediaService.getMediaById(id)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Media retrieved successfully",
                data = MediaResponse(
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
            )
        )
    }
    
    @DeleteMapping("/{id}")
    fun deleteMedia(@PathVariable id: Long): ResponseEntity<ApiResponse<Unit>> {
        mediaService.deleteMedia(id)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Media deleted successfully"
            )
        )
    }
}
