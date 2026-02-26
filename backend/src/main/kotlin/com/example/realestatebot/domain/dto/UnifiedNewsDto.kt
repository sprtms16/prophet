package com.example.realestatebot.domain.dto

import java.time.LocalDateTime

data class UnifiedNewsDto(
    val title: String,
    val description: String,
    val link: String,
    val source: String,            // "NAVER" or "GOOGLE"
    val publishedAt: LocalDateTime?,
    val apartmentName: String,
    var sentiment: String? = null,  // "POSITIVE", "NEGATIVE", "NEUTRAL"
    var summary: String? = null,
    var keywords: List<String>? = null
)
