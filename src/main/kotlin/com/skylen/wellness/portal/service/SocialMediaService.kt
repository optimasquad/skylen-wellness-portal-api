package com.skylen.wellness.portal.service

import com.skylen.wellness.portal.dto.SocialPostRequest
import com.skylen.wellness.portal.dto.SocialPostResponse
import com.skylen.wellness.portal.entity.Platform
import com.skylen.wellness.portal.entity.PostHistory
import com.skylen.wellness.portal.entity.PostStatus
import com.skylen.wellness.portal.repository.PostHistoryRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.client.WebClient
import java.nio.file.Files
import java.nio.file.Paths

@Service
class SocialMediaService(
    private val mediaService: MediaService,
    private val postHistoryRepository: PostHistoryRepository,
    
    @Value("\${meta.api.base-url}")
    private val metaBaseUrl: String,
    
    @Value("\${meta.api.access-token}")
    private val metaAccessToken: String,
    
    @Value("\${meta.api.page-id}")
    private val pageId: String,
    
    @Value("\${meta.api.instagram-account-id}")
    private val instagramAccountId: String
) {
    private val logger = LoggerFactory.getLogger(SocialMediaService::class.java)
    
    private val webClient = WebClient.builder()
        .baseUrl(metaBaseUrl)
        .build()
    
    fun postToSocialMedia(request: SocialPostRequest, scheduledPostId: Long? = null): List<SocialPostResponse> {
        val responses = mutableListOf<SocialPostResponse>()
        
        for (platform in request.platforms) {
            val response = when (platform) {
                Platform.FACEBOOK -> postToFacebook(request, scheduledPostId)
                Platform.INSTAGRAM -> postToInstagram(request, scheduledPostId)
            }
            responses.add(response)
        }
        
        return responses
    }
    
    private fun postToFacebook(request: SocialPostRequest, scheduledPostId: Long?): SocialPostResponse {
        if (metaAccessToken.isBlank() || pageId.isBlank()) {
            val history = createPostHistory(request, Platform.FACEBOOK, PostStatus.FAILED, 
                null, "Meta API credentials not configured", scheduledPostId)
            postHistoryRepository.save(history)
            
            return SocialPostResponse(
                success = false,
                platform = Platform.FACEBOOK,
                postId = null,
                message = "Meta API credentials not configured. Please set META_ACCESS_TOKEN and META_PAGE_ID environment variables."
            )
        }
        
        return try {
            val postData = mutableMapOf<String, Any>(
                "message" to request.content,
                "access_token" to metaAccessToken
            )
            
            // If there's media, handle it
            if (request.mediaId != null) {
                val media = mediaService.getMediaById(request.mediaId)
                when (media.mediaType) {
                    com.skylen.wellness.portal.entity.MediaType.IMAGE -> {
                        // For images, we need to upload to a different endpoint
                        val imageUrl = getMediaPublicUrl(media.fileName)
                        postData["url"] = imageUrl
                    }
                    else -> {}
                }
            }
            
            val response = webClient.post()
                .uri("/$pageId/feed")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("message", request.content)
                    .with("access_token", metaAccessToken))
                .retrieve()
                .bodyToMono(Map::class.java)
                .block()
            
            val postId = response?.get("id")?.toString()
            
            val history = createPostHistory(request, Platform.FACEBOOK, PostStatus.SUCCESS, 
                postId, null, scheduledPostId)
            postHistoryRepository.save(history)
            
            SocialPostResponse(
                success = true,
                platform = Platform.FACEBOOK,
                postId = postId,
                message = "Successfully posted to Facebook"
            )
        } catch (e: Exception) {
            logger.error("Failed to post to Facebook", e)
            
            val history = createPostHistory(request, Platform.FACEBOOK, PostStatus.FAILED, 
                null, e.message, scheduledPostId)
            postHistoryRepository.save(history)
            
            SocialPostResponse(
                success = false,
                platform = Platform.FACEBOOK,
                postId = null,
                message = "Failed to post to Facebook: ${e.message}"
            )
        }
    }
    
    private fun postToInstagram(request: SocialPostRequest, scheduledPostId: Long?): SocialPostResponse {
        if (metaAccessToken.isBlank() || instagramAccountId.isBlank()) {
            val history = createPostHistory(request, Platform.INSTAGRAM, PostStatus.FAILED, 
                null, "Meta API credentials not configured", scheduledPostId)
            postHistoryRepository.save(history)
            
            return SocialPostResponse(
                success = false,
                platform = Platform.INSTAGRAM,
                postId = null,
                message = "Meta API credentials not configured. Please set META_ACCESS_TOKEN and META_INSTAGRAM_ACCOUNT_ID environment variables."
            )
        }
        
        return try {
            // Instagram requires media for posts
            if (request.mediaId == null) {
                val history = createPostHistory(request, Platform.INSTAGRAM, PostStatus.FAILED, 
                    null, "Instagram requires media for posts", scheduledPostId)
                postHistoryRepository.save(history)
                
                return SocialPostResponse(
                    success = false,
                    platform = Platform.INSTAGRAM,
                    postId = null,
                    message = "Instagram requires media (image or video) for posts"
                )
            }
            
            val media = mediaService.getMediaById(request.mediaId)
            val mediaUrl = getMediaPublicUrl(media.fileName)
            
            // Step 1: Create media container
            val createMediaResponse = webClient.post()
                .uri("/$instagramAccountId/media")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("image_url", mediaUrl)
                    .with("caption", request.content)
                    .with("access_token", metaAccessToken))
                .retrieve()
                .bodyToMono(Map::class.java)
                .block()
            
            val creationId = createMediaResponse?.get("id")?.toString()
                ?: throw RuntimeException("Failed to create Instagram media container")
            
            // Step 2: Publish the container
            val publishResponse = webClient.post()
                .uri("/$instagramAccountId/media_publish")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("creation_id", creationId)
                    .with("access_token", metaAccessToken))
                .retrieve()
                .bodyToMono(Map::class.java)
                .block()
            
            val postId = publishResponse?.get("id")?.toString()
            
            val history = createPostHistory(request, Platform.INSTAGRAM, PostStatus.SUCCESS, 
                postId, null, scheduledPostId)
            postHistoryRepository.save(history)
            
            SocialPostResponse(
                success = true,
                platform = Platform.INSTAGRAM,
                postId = postId,
                message = "Successfully posted to Instagram"
            )
        } catch (e: Exception) {
            logger.error("Failed to post to Instagram", e)
            
            val history = createPostHistory(request, Platform.INSTAGRAM, PostStatus.FAILED, 
                null, e.message, scheduledPostId)
            postHistoryRepository.save(history)
            
            SocialPostResponse(
                success = false,
                platform = Platform.INSTAGRAM,
                postId = null,
                message = "Failed to post to Instagram: ${e.message}"
            )
        }
    }
    
    private fun createPostHistory(
        request: SocialPostRequest,
        platform: Platform,
        status: PostStatus,
        externalPostId: String?,
        errorMessage: String?,
        scheduledPostId: Long?
    ): PostHistory {
        return PostHistory(
            content = request.content,
            mediaId = request.mediaId,
            platform = platform,
            status = status,
            externalPostId = externalPostId,
            errorMessage = errorMessage,
            scheduledPostId = scheduledPostId
        )
    }
    
    private fun getMediaPublicUrl(fileName: String): String {
        // In production, this should return a publicly accessible URL
        // For now, return the local path (which won't work for actual API calls)
        return "http://localhost:8080/uploads/$fileName"
    }
}
