package com.example.realestatebot.domain.repository

import com.example.realestatebot.domain.entity.BlacklistedUser
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface BlacklistedUserRepository : JpaRepository<BlacklistedUser, Long> {
    fun findByUserId(userId: String): BlacklistedUser?
    fun existsByUserId(userId: String): Boolean
    fun deleteByExpiresAtBefore(dateTime: LocalDateTime)
}
