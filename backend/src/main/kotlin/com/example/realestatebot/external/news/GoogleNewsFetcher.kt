package com.example.realestatebot.external.news

import com.example.realestatebot.domain.dto.UnifiedNewsDto
import com.rometools.rome.io.SyndFeedInput
import com.rometools.rome.io.XmlReader
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.util.UriComponentsBuilder
import java.net.URL
import java.time.LocalDateTime
import java.time.ZoneId

@Component
class GoogleNewsFetcher : NewsFetcher {

    private val log = LoggerFactory.getLogger(javaClass)
    private val GOOGLE_RSS_BASE = "https://news.google.com/rss/search"

    override fun fetch(apartmentName: String): List<UnifiedNewsDto> {
        return try {
            val url = UriComponentsBuilder.fromHttpUrl(GOOGLE_RSS_BASE)
                .queryParam("q", "$apartmentName 아파트")
                .queryParam("hl", "ko")
                .queryParam("gl", "KR")
                .queryParam("ceid", "KR:ko")
                .build().toUriString()

            val input = SyndFeedInput()
            val feed = input.build(XmlReader(URL(url)))

            feed.entries.take(10).map { entry ->
                UnifiedNewsDto(
                    title = entry.title ?: "",
                    description = entry.description?.value ?: "",
                    link = entry.link ?: "",
                    source = "GOOGLE",
                    publishedAt = entry.publishedDate?.toInstant()
                        ?.atZone(ZoneId.of("Asia/Seoul"))
                        ?.toLocalDateTime(),
                    apartmentName = apartmentName
                )
            }
        } catch (e: Exception) {
            log.error("[GoogleNewsFetcher] RSS 수집 실패: apartmentName={}", apartmentName, e)
            emptyList()
        }
    }
}
