package com.example.realestatebot.scheduler

import com.example.realestatebot.service.BlacklistService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class BlacklistCleanupScheduler(
    private val blacklistService: BlacklistService
) {
    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * 매 시 정각마다 만료된 블랙리스트 정리
     */
    @Scheduled(cron = "0 0 * * * *")
    fun cleanupBlacklist() {
        log.info("[BlacklistCleanupScheduler] 만료된 블랙리스트 정리 시작")
        try {
            blacklistService.cleanupExpired()
            log.info("[BlacklistCleanupScheduler] 만료된 블랙리스트 정리 완료")
        } catch (e: Exception) {
            log.error("[BlacklistCleanupScheduler] 블랙리스트 정리 중 오류 발생", e)
        }
    }
}
