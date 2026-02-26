package com.example.realestatebot.domain.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "apartment_subscription")
data class ApartmentSubscription(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(name = "apartment_name", nullable = false)
    val apartmentName: String,

    @Column(name = "guild_id", nullable = false, length = 50)
    val guildId: String,

    @Column(name = "channel_id", nullable = false, length = 50)
    val channelId: String,

    @Column(name = "user_id", nullable = false, length = 50)
    val userId: String,

    @Column(name = "dnd_start_hour")
    val dndStartHour: Int = 23,

    @Column(name = "dnd_end_hour")
    val dndEndHour: Int = 7,

    @Column(name = "active")
    var active: Boolean = true,

    @Column(name = "created_at", updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at")
    var updatedAt: LocalDateTime = LocalDateTime.now()
)
