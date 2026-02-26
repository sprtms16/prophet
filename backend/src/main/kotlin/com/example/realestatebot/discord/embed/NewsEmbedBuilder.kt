package com.example.realestatebot.discord.embed

import com.example.realestatebot.domain.dto.UnifiedNewsDto
import net.dv8tion.jda.api.EmbedBuilder
import net.dv8tion.jda.api.entities.MessageEmbed
import org.springframework.stereotype.Component
import java.awt.Color
import java.time.OffsetDateTime

@Component
class NewsEmbedBuilder {

    fun buildNewsEmbed(news: UnifiedNewsDto, index: Int, total: Int): MessageEmbed {
        val color = when (news.sentiment) {
            "POSITIVE" -> Color(0x2ECC71) // 초록
            "NEGATIVE" -> Color(0xE74C3C) // 빨강
            else -> Color(0x95A5A6)        // 회색
        }

        val sentimentEmoji = when (news.sentiment) {
            "POSITIVE" -> "📈 호재"
            "NEGATIVE" -> "📉 악재"
            else -> "➖ 중립"
        }

        val description = (news.summary ?: news.description).take(1000)

        return EmbedBuilder()
            .setTitle("[$sentimentEmoji] ${news.title.take(256)}", news.link)
            .setDescription(description)
            .setColor(color)
            .addField("🏠 아파트", news.apartmentName, true)
            .addField("📰 출처", news.source, true)
            .addField("🔍 키워드", news.keywords?.joinToString(", ") ?: "-", false)
            .setFooter("$index / $total • ${news.source}", null)
            .setTimestamp(news.publishedAt?.let { OffsetDateTime.now() })
            .build()
    }

    fun buildSummaryEmbed(apartmentName: String, total: Int, positive: Int, negative: Int, neutral: Int): MessageEmbed {
        return EmbedBuilder()
            .setTitle("📊 $apartmentName - 뉴스 분석 요약")
            .setColor(Color(0x3498DB))
            .addField("📈 호재", "${positive}건", true)
            .addField("📉 악재", "${negative}건", true)
            .addField("➖ 중립", "${neutral}건", true)
            .addField("📰 총 기사", "${total}건", false)
            .setImage("attachment://chart.png")
            .build()
    }
}
