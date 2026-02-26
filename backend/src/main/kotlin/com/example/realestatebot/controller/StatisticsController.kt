package com.example.realestatebot.controller

import org.springframework.cache.CacheManager
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/stats")
class StatisticsController(
    private val cacheManager: CacheManager
) {

    @GetMapping("/weekly-top")
    fun getWeeklyTop5(): List<Map<String, Any>> {
        // This is a placeholder as the real statistics logic would involve counting mentions in DB
        // For the prototype, we return the cached top 5 or some mock data
        return listOf(
            mapOf("name" to "반포 자이", "positive" to 12, "negative" to 2, "neutral" to 5),
            mapOf("name" to "헬리오시티", "positive" to 8, "negative" to 5, "neutral" to 3),
            mapOf("name" to "트리마제", "positive" to 15, "negative" to 1, "neutral" to 2),
            mapOf("name" to "잠실 엘스", "positive" to 10, "negative" to 4, "neutral" to 6),
            mapOf("name" to "도곡 렉슬", "positive" to 7, "negative" to 3, "neutral" to 8)
        )
    }
}
