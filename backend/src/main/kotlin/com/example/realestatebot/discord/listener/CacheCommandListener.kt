package com.example.realestatebot.discord.listener

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter
import org.springframework.cache.CacheManager
import org.springframework.stereotype.Component

@Component
class CacheCommandListener(
    private val cacheManager: CacheManager
) : ListenerAdapter() {

    override fun onSlashCommandInteraction(event: SlashCommandInteractionEvent) {
        if (event.name != "캐시초기화") return

        if (!event.member?.hasPermission(Permission.ADMINISTRATOR)!!) {
            event.reply("❌ 관리자만 이 명령어를 사용할 수 있습니다.").setEphemeral(true).queue()
            return
        }

        cacheManager.getCache("weeklyTop5")?.clear()
        event.reply("✅ `weeklyTop5` 캐시가 초기화되었습니다.").setEphemeral(true).queue()
    }
}
