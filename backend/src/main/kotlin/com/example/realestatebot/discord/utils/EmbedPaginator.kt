package com.example.realestatebot.discord.utils

import com.example.realestatebot.domain.dto.UnifiedNewsDto
import com.example.realestatebot.discord.embed.NewsEmbedBuilder
import com.example.realestatebot.service.ChartGenerationService
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel
import net.dv8tion.jda.api.utils.FileUpload
import org.springframework.stereotype.Component

@Component
class EmbedPaginator(
    private val newsEmbedBuilder: NewsEmbedBuilder,
    private val chartGenerationService: ChartGenerationService
) {
    /**
     * 첫 번째 메시지로 요약 + 차트 전송 후, 개별 뉴스는 버튼 기반 페이징 없이 각각 전송
     */
    fun sendNewsPages(channel: TextChannel, apartmentName: String, newsList: List<UnifiedNewsDto>) {
        val positive = newsList.count { it.sentiment == "POSITIVE" }
        val negative = newsList.count { it.sentiment == "NEGATIVE" }
        val neutral = newsList.count { it.sentiment == "NEUTRAL" }

        val summaryEmbed = newsEmbedBuilder.buildSummaryEmbed(apartmentName, newsList.size, positive, negative, neutral)
        val chartBytes = chartGenerationService.generateSentimentChart(newsList)

        if (chartBytes != null) {
            channel.sendMessageEmbeds(summaryEmbed)
                .addFiles(FileUpload.fromData(chartBytes, "chart.png"))
                .queue()
        } else {
            channel.sendMessageEmbeds(summaryEmbed).queue()
        }

        newsList.forEachIndexed { index, news ->
            val embed = newsEmbedBuilder.buildNewsEmbed(news, index + 1, newsList.size)
            channel.sendMessageEmbeds(embed).queue()
        }
    }
}
