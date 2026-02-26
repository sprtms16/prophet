package com.example.realestatebot.domain.dto

data class LlmAnalysisResult(
    val sentiment: String,       // "POSITIVE", "NEGATIVE", "NEUTRAL"
    val summary: String,
    val keywords: List<String>,
    val confidence: Double,      // 0.0 ~ 1.0
    val isFallback: Boolean = false
)
