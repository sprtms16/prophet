package com.example.realestatebot.controller

import com.example.realestatebot.domain.dto.UnifiedNewsDto
import com.example.realestatebot.service.NewsAggregationService
import com.example.realestatebot.external.llm.LlmAnalysisService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/news")
class NewsController(
    private val newsAggregationService: NewsAggregationService,
    private val llmAnalysisService: LlmAnalysisService
) {

    @GetMapping("/search")
    fun searchNews(@RequestParam keyword: String): List<UnifiedNewsDto> {
        val newsList = newsAggregationService.aggregateNews(keyword)
        // Optionally analyze them for the dashboard as well
        return newsList.take(10).map { news ->
            val analysis = llmAnalysisService.analyzeNews(news.title, news.description)
            news.copy(
                summary = analysis.summary,
                sentiment = analysis.sentiment,
                keywords = analysis.keywords
            )
        }
    }
}
