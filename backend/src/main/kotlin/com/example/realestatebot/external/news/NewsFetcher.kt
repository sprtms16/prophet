package com.example.realestatebot.external.news

import com.example.realestatebot.domain.dto.UnifiedNewsDto

interface NewsFetcher {
    fun fetch(apartmentName: String): List<UnifiedNewsDto>
}
