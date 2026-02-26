package com.example.realestatebot.service

import com.example.realestatebot.domain.entity.BlacklistedUser
import com.example.realestatebot.domain.repository.BlacklistedUserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class BlacklistService(
    private val blacklistedUserRepository: BlacklistedUserRepository
) {

    @Transactional(readOnly = true)
    fun isBlacklisted(userId: String): Boolean {
        val entry = blacklistedUserRepository.findByUserId(userId) ?: return false
        if (entry.expiresAt != null && entry.expiresAt.isBefore(LocalDateTime.now())) {
            return false  // 만료됨 (Scheduler가 정리)
        }
        return true
    }

    @Transactional
    fun addToBlacklist(userId: String, reason: String?, expiresAt: LocalDateTime?): BlacklistedUser {
        val existing = blacklistedUserRepository.findByUserId(userId)
        if (existing != null) {
            blacklistedUserRepository.delete(existing)
        }
        return blacklistedUserRepository.save(
            BlacklistedUser(
                userId = userId,
                reason = reason,
                expiresAt = expiresAt
            )
        )
    }

    @Transactional
    fun removeFromBlacklist(userId: String) {
        blacklistedUserRepository.findByUserId(userId)?.let {
            blacklistedUserRepository.delete(it)
        }
    }

    @Transactional
    fun cleanupExpired() {
        blacklistedUserRepository.deleteByExpiresAtBefore(LocalDateTime.now())
    }
}
