package com.example.realestatebot.domain.repository

import com.example.realestatebot.domain.entity.ApartmentSubscription
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ApartmentSubscriptionRepository : JpaRepository<ApartmentSubscription, Long> {
    fun findByGuildIdAndActiveTrue(guildId: String): List<ApartmentSubscription>
    fun findByUserIdAndActiveTrue(userId: String): List<ApartmentSubscription>
    fun findByChannelIdAndActiveTrue(channelId: String): List<ApartmentSubscription>
    fun findByActiveTrue(): List<ApartmentSubscription>
    fun existsByApartmentNameAndChannelId(apartmentName: String, channelId: String): Boolean
}
