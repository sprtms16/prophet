package com.example.realestatebot.domain.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "blacklisted_user")
data class BlacklistedUser(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(name = "user_id", nullable = false, length = 50)
    val userId: String,

    @Column(name = "reason", length = 500)
    val reason: String? = null,

    @Column(name = "expires_at")
    val expiresAt: LocalDateTime? = null,

    @Column(name = "created_at", updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
