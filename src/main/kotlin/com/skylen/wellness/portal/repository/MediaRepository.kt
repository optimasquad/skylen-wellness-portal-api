package com.skylen.wellness.portal.repository

import com.skylen.wellness.portal.entity.Media
import com.skylen.wellness.portal.entity.MediaType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface MediaRepository : JpaRepository<Media, Long> {
    fun findByMediaType(mediaType: MediaType): List<Media>
    fun findAllByOrderByUploadedAtDesc(): List<Media>
}
