package com.example.realestatebot.service

import com.example.realestatebot.domain.dto.UnifiedNewsDto
import com.example.realestatebot.external.news.GoogleNewsFetcher
import com.example.realestatebot.external.news.NaverNewsFetcher
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class NewsAggregationService(
    private val naverNewsFetcher: NaverNewsFetcher,
    private val googleNewsFetcher: GoogleNewsFetcher
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun aggregate(apartmentName: String): List<UnifiedNewsDto> {
        log.info("[NewsAggregationService] 뉴스 수집 시작: apartmentName={}", apartmentName)

        val naverNews = try {
            naverNewsFetcher.fetch(apartmentName)
        } catch (e: Exception) {
            log.error("[NewsAggregationService] 네이버 뉴스 수집 실패", e)
            emptyList()
        }

        val googleNews = try {
            googleNewsFetcher.fetch(apartmentName)
        } catch (e: Exception) {
            log.error("[NewsAggregationService] 구글 뉴스 수집 실패", e)
            emptyList()
        }

        val combined = (naverNews + googleNews)
            .distinctBy { it.link }
            .sortedByDescending { it.publishedAt }

        log.info("[NewsAggregationService] 수집 완료: naver={}, google={}, total={}", naverNews.size, googleNews.size, combined.size)
        return combined
    }
}
