package com.example.realestatebot.scheduler

import com.example.realestatebot.service.NewsProcessingFacade
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class DailyNewsScheduler(
    private val newsProcessingFacade: NewsProcessingFacade
) {
    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * 매일 오전 8시에 뉴스 분석 및 전송 실행
     */
    @Scheduled(cron = "0 0 8 * * *", zone = "Asia/Seoul")
    fun sendDailyNews() {
        log.info("[DailyNewsScheduler] 일일 뉴스 발송 스케줄러 시작")
        try {
            newsProcessingFacade.processAndSendAll()
            log.info("[DailyNewsScheduler] 일일 뉴스 발송 완료")
        } catch (e: Exception) {
            log.error("[DailyNewsScheduler] 일일 뉴스 발송 중 오류 발생", e)
        }
    }
}
