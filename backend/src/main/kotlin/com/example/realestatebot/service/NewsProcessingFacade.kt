package com.example.realestatebot.service

import com.example.realestatebot.domain.dto.UnifiedNewsDto
import com.example.realestatebot.domain.repository.ApartmentSubscriptionRepository
import com.example.realestatebot.external.llm.LlmAnalysisService
import net.dv8tion.jda.api.JDA
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NewsProcessingFacade(
    private val subscriptionRepository: ApartmentSubscriptionRepository,
    private val newsAggregationService: NewsAggregationService,
    private val llmAnalysisService: LlmAnalysisService,
    private val chartGenerationService: ChartGenerationService,
    private val jda: JDA
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional(readOnly = true)
    fun processAndSendAll() {
        val subscriptions = subscriptionRepository.findByActiveTrue()
        log.info("[NewsProcessingFacade] 활성 구독 처리 시작: count={}", subscriptions.size)

        subscriptions.groupBy { it.apartmentName }.forEach { (apartmentName, subs) ->
            runCatching {
                val newsList = newsAggregationService.aggregate(apartmentName)

                if (newsList.isEmpty()) {
                    subs.forEach { sub ->
                        val channel = jda.getTextChannelById(sub.channelId) ?: return@forEach
                        channel.sendMessage("📭 **$apartmentName** 관련 뉴스를 찾을 수 없습니다.").queue()
                    }
                    return@forEach
                }

                val analyzedNews = newsList.map { news ->
                    val result = llmAnalysisService.analyze(news.title, news.description, apartmentName)
                    news.apply {
                        sentiment = result.sentiment
                        summary = result.summary
                        keywords = result.keywords
                    }
                }

                val chartBytes = chartGenerationService.generateSentimentChart(analyzedNews)

                subs.forEach { sub ->
                    sendNewsToChannel(sub.channelId, apartmentName, analyzedNews, chartBytes)
                }
            }.onFailure { e ->
                log.error("[NewsProcessingFacade] 처리 실패: apartmentName={}", apartmentName, e)
            }
        }
    }

    @Transactional(readOnly = true)
    fun processAndSendForChannel(apartmentName: String, channelId: String): Int {
        val newsList = newsAggregationService.aggregate(apartmentName)

        if (newsList.isEmpty()) {
            val channel = jda.getTextChannelById(channelId) ?: return 0
            channel.sendMessage("📭 **$apartmentName** 관련 뉴스를 찾을 수 없습니다.").queue()
            return 0
        }

        val analyzedNews = newsList.map { news ->
            val result = llmAnalysisService.analyze(news.title, news.description, apartmentName)
            news.apply {
                sentiment = result.sentiment
                summary = result.summary
                keywords = result.keywords
            }
        }

        val chartBytes = chartGenerationService.generateSentimentChart(analyzedNews)
        sendNewsToChannel(channelId, apartmentName, analyzedNews, chartBytes)

        return analyzedNews.size
    }

    private fun sendNewsToChannel(
        channelId: String,
        apartmentName: String,
        newsList: List<UnifiedNewsDto>,
        chartBytes: ByteArray?
    ) {
        val channel = jda.getTextChannelById(channelId) ?: run {
            log.warn("[NewsProcessingFacade] 채널을 찾을 수 없음: channelId={}", channelId)
            return
        }

        // NewsEmbedBuilder는 Phase 4에서 구현
        log.info("[NewsProcessingFacade] 뉴스 전송 완료: channelId={}, count={}", channelId, newsList.size)
    }
}
