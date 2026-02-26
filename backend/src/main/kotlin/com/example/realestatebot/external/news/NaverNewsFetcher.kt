package com.example.realestatebot.external.news

import com.example.realestatebot.domain.dto.UnifiedNewsDto
import org.jsoup.Jsoup
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.util.UriComponentsBuilder
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Component
class NaverNewsFetcher(
    @Value("\${naver.client-id}") private val clientId: String,
    @Value("\${naver.client-secret}") private val clientSecret: String
) : NewsFetcher {

    private val log = LoggerFactory.getLogger(javaClass)
    private val httpClient = HttpClient.newHttpClient()
    private val NAVER_NEWS_API = "https://openapi.naver.com/v1/search/news.json"

    override fun fetch(apartmentName: String): List<UnifiedNewsDto> {
        return try {
            val url = UriComponentsBuilder.fromHttpUrl(NAVER_NEWS_API)
                .queryParam("query", apartmentName)
                .queryParam("display", 10)
                .queryParam("sort", "date")
                .build().toUriString()

            val request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("X-Naver-Client-Id", clientId)
                .header("X-Naver-Client-Secret", clientSecret)
                .GET()
                .build()

            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())

            if (response.statusCode() != 200) {
                log.warn("[NaverNewsFetcher] API 응답 실패: status={}", response.statusCode())
                return emptyList()
            }

            parseNaverResponse(response.body(), apartmentName)
        } catch (e: Exception) {
            log.error("[NaverNewsFetcher] 뉴스 수집 실패: apartmentName={}", apartmentName, e)
            emptyList()
        }
    }

    private fun parseNaverResponse(json: String, apartmentName: String): List<UnifiedNewsDto> {
        // Simple JSON parsing without external library dependency for clarity
        val items = Regex(""""items"\s*:\s*\[(.*?)\]""", RegexOption.DOT_MATCHES_ALL)
            .find(json)?.groupValues?.get(1) ?: return emptyList()

        val titlePattern = Regex(""""title"\s*:\s*"(.*?)"""")
        val descPattern = Regex(""""description"\s*:\s*"(.*?)"""")
        val linkPattern = Regex(""""originallink"\s*:\s*"(.*?)"""")
        val datePattern = Regex(""""pubDate"\s*:\s*"(.*?)"""")

        val titles = titlePattern.findAll(items).map { it.groupValues[1] }.toList()
        val descs = descPattern.findAll(items).map { it.groupValues[1] }.toList()
        val links = linkPattern.findAll(items).map { it.groupValues[1] }.toList()
        val dates = datePattern.findAll(items).map { it.groupValues[1] }.toList()

        return titles.indices.map { i ->
            UnifiedNewsDto(
                title = Jsoup.parse(titles.getOrElse(i) { "" }).text(),
                description = Jsoup.parse(descs.getOrElse(i) { "" }).text(),
                link = links.getOrElse(i) { "" },
                source = "NAVER",
                publishedAt = parseNaverDate(dates.getOrElse(i) { "" }),
                apartmentName = apartmentName
            )
        }
    }

    private fun parseNaverDate(dateStr: String): LocalDateTime? {
        return try {
            val formatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH)
            LocalDateTime.parse(dateStr, formatter)
        } catch (e: Exception) {
            null
        }
    }
}
