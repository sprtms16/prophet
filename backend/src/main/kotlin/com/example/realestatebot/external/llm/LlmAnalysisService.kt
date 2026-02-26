package com.example.realestatebot.external.llm

import com.example.realestatebot.domain.dto.LlmAnalysisResult
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.util.retry.Retry
import java.time.Duration

@Service
class LlmAnalysisService(
    @Value("\${gemini.api-key}") private val apiKey: String,
    @Value("\${gemini.model}") private val model: String,
    @Value("\${gemini.base-url}") private val baseUrl: String,
    @Value("\${gemini.retry.max-attempts}") private val maxAttempts: Long,
    @Value("\${gemini.retry.initial-delay-ms}") private val initialDelayMs: Long,
    @Value("\${gemini.retry.multiplier}") private val multiplier: Double,
    private val objectMapper: ObjectMapper
) {

    private val log = LoggerFactory.getLogger(javaClass)

    private val webClient = WebClient.builder()
        .baseUrl(baseUrl)
        .codecs { it.defaultCodecs().maxInMemorySize(2 * 1024 * 1024) }
        .build()

    private val POSITIVE_KEYWORDS = listOf("상승", "통과", "호재", "승인", "개발", "수익", "급등", "재건축", "재개발", "인프라")
    private val NEGATIVE_KEYWORDS = listOf("하락", "지연", "취소", "규제", "급락", "미분양", "침체", "하한가")

    fun analyze(title: String, description: String, apartmentName: String): LlmAnalysisResult {
        return try {
            callGeminiWithRetry(title, description, apartmentName)
        } catch (e: Exception) {
            log.warn("[LlmAnalysisService] Gemini API 실패, Fallback 실행: {}", e.message)
            fallbackAnalysis(title, description)
        }
    }

    private fun callGeminiWithRetry(title: String, description: String, apartmentName: String): LlmAnalysisResult {
        val url = "/models/$model:generateContent?key=$apiKey"
        val body = buildRequestBody(title, description, apartmentName)

        val response = webClient.post()
            .uri(url)
            .header("Content-Type", "application/json")
            .bodyValue(body)
            .retrieve()
            .bodyToMono<String>()
            .retryWhen(
                Retry.backoff(maxAttempts, Duration.ofMillis(initialDelayMs))
                    .multiplier(multiplier)
                    .maxBackoff(Duration.ofSeconds(30))
                    .filter { it is Exception }
                    .doBeforeRetry { signal ->
                        log.warn("[LlmAnalysisService] Gemini API 재시도 #{}: {}", signal.totalRetries() + 1, signal.failure().message)
                    }
            )
            .block(Duration.ofSeconds(60))
            ?: throw RuntimeException("Gemini API 응답 없음")

        return parseGeminiResponse(response)
    }

    private fun buildRequestBody(title: String, description: String, apartmentName: String): Map<String, Any> {
        return mapOf(
            "systemInstruction" to mapOf(
                "parts" to listOf(mapOf(
                    "text" to """
                        당신은 부동산 뉴스 분석 전문가입니다.
                        주어진 뉴스 기사를 분석하여 반드시 JSON 형식으로만 응답해야 합니다.
                        - sentiment: "POSITIVE"(호재), "NEGATIVE"(악재), "NEUTRAL"(중립) 중 하나
                        - summary: 뉴스 핵심 요약 (100자 이내)
                        - keywords: 핵심 키워드 배열 (최대 5개)
                        - confidence: 판단 신뢰도 0.0~1.0
                    """.trimIndent()
                ))
            ),
            "contents" to listOf(mapOf(
                "parts" to listOf(mapOf(
                    "text" to "아파트: $apartmentName\n제목: $title\n내용: $description"
                ))
            )),
            "generationConfig" to mapOf(
                "responseMimeType" to "application/json",
                "temperature" to 0.2,
                "maxOutputTokens" to 512
            )
        )
    }

    private fun parseGeminiResponse(responseJson: String): LlmAnalysisResult {
        val root = objectMapper.readTree(responseJson)
        val text = root
            .path("candidates").get(0)
            .path("content")
            .path("parts").get(0)
            .path("text").asText()

        val parsed = objectMapper.readTree(text)

        return LlmAnalysisResult(
            sentiment = parsed.path("sentiment").asText("NEUTRAL"),
            summary = parsed.path("summary").asText("요약 없음"),
            keywords = parsed.path("keywords").map { it.asText() },
            confidence = parsed.path("confidence").asDouble(0.5)
        )
    }

    fun fallbackAnalysis(title: String, description: String): LlmAnalysisResult {
        val content = "$title $description"
        val positiveScore = POSITIVE_KEYWORDS.count { content.contains(it) }
        val negativeScore = NEGATIVE_KEYWORDS.count { content.contains(it) }

        val sentiment = when {
            positiveScore > negativeScore -> "POSITIVE"
            negativeScore > positiveScore -> "NEGATIVE"
            else -> "NEUTRAL"
        }

        val matchedKeywords = (POSITIVE_KEYWORDS + NEGATIVE_KEYWORDS)
            .filter { content.contains(it) }
            .take(5)

        return LlmAnalysisResult(
            sentiment = sentiment,
            summary = title.take(100),
            keywords = matchedKeywords,
            confidence = 0.4,
            isFallback = true
        )
    }
}
