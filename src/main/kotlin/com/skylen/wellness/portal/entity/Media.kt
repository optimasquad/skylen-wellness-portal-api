package com.skylen.wellness.portal.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "media")
data class Media(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @Column(nullable = false)
    val fileName: String,
    
    @Column(nullable = false)
    val originalFileName: String,
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    val mediaType: MediaType,
    
    @Column(nullable = false)
    val filePath: String,
    
    @Column(length = 5000)
    val textContent: String? = null,
    
    @Column(nullable = false)
    val fileSize: Long,
    
    @Column(nullable = false)
    val mimeType: String,
    
    @Column(nullable = false)
    val uploadedAt: LocalDateTime = LocalDateTime.now(),
    
    @Column(nullable = false)
    val uploadedBy: String = "skylen"
)

enum class MediaType {
    IMAGE,
    VIDEO,
    TEXT
}
