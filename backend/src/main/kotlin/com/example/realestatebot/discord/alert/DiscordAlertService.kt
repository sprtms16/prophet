package com.example.realestatebot.discord.alert

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient

@Service
class DiscordAlertService(
    @Value("\${discord.webhook-url}") private val webhookUrl: String
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val webClient = WebClient.create()

    fun sendAdminAlert(message: String) {
        if (webhookUrl.isBlank()) {
            log.warn("[DiscordAlertService] Webhook URL이 설정되지 않았습니다.")
            return
        }

        val payload = mapOf("content" to "🚨 **[Admin Alert]** $message")

        webClient.post()
            .uri(webhookUrl)
            .bodyValue(payload)
            .retrieve()
            .toBodilessEntity()
            .subscribe(
                { log.info("[DiscordAlertService] 관리자 알림 전송 완료") },
                { e -> log.error("[DiscordAlertService] 관리자 알림 전송 실패", e) }
            )
    }
}
