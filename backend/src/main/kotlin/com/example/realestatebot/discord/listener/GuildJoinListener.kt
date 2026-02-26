package com.example.realestatebot.discord.listener

import net.dv8tion.jda.api.EmbedBuilder
import net.dv8tion.jda.api.events.guild.GuildJoinEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter
import org.springframework.stereotype.Component
import java.awt.Color

@Component
class GuildJoinListener : ListenerAdapter() {

    override fun onGuildJoin(event: GuildJoinEvent) {
        val channel = event.guild.defaultChannel?.asTextChannel() ?: return
        
        val embed = EmbedBuilder()
            .setTitle("🏠 부동산 뉴스 알림 봇")
            .setDescription("안녕하세요! 특정 아파트의 호재/악재 뉴스를 분석하여 알려드리는 봇입니다.\n\n" +
                    "**주요 명령어**\n" +
                    "`/구독 [아파트명]` : 해당 아파트의 뉴스를 매일 받아봅니다.\n" +
                    "`/검색 [아파트명]` : 실시간으로 뉴스를 검색하고 분석합니다.")
            .setColor(Color(0x3498DB))
            .setFooter("Real Estate News Bot", null)
            .build()
            
        channel.sendMessageEmbeds(embed).queue()
    }
}
