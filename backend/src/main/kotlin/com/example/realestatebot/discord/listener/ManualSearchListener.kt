package com.example.realestatebot.discord.listener

import com.example.realestatebot.discord.utils.EmbedPaginator
import com.example.realestatebot.discord.utils.RedisCooldownManager
import com.example.realestatebot.service.BlacklistService
import com.example.realestatebot.service.NewsAggregationService
import com.example.realestatebot.service.NewsProcessingFacade
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter
import org.springframework.stereotype.Component

@Component
class ManualSearchListener(
    private val newsProcessingFacade: NewsProcessingFacade,
    private val blacklistService: BlacklistService,
    private val cooldownManager: RedisCooldownManager
) : ListenerAdapter() {

    override fun onSlashCommandInteraction(event: SlashCommandInteractionEvent) {
        if (event.name != "검색") return

        val userId = event.user.id
        if (blacklistService.isBlacklisted(userId)) {
            event.reply("❌ 블랙리스트에 등록된 사용자는 명령어를 사용할 수 없습니다.").setEphemeral(true).queue()
            return
        }

        if (cooldownManager.isOnCooldown(userId, "검색")) {
            val remain = cooldownManager.getRemainingCooldown(userId, "검색")
            event.reply("⏳ 쿨타임 중입니다. ${remain}초 후에 다시 시도해주세요.").setEphemeral(true).queue()
            return
        }

        val apartmentName = event.getOption("아파트")?.asString ?: return
        
        event.deferReply().queue()
        
        try {
            val count = newsProcessingFacade.processAndSendForChannel(apartmentName, event.channel.id)
            if (count > 0) {
                event.hook.sendMessage("✅ **$apartmentName** 검색이 완료되었습니다.").setEphemeral(true).queue()
                cooldownManager.setCooldown(userId, "검색", 60)
            } else {
                event.hook.sendMessage("❌ 검색 결과가 없습니다.").setEphemeral(true).queue()
            }
        } catch (e: Exception) {
            event.hook.sendMessage("❌ 검색 중 오류가 발생했습니다.").setEphemeral(true).queue()
        }
    }
}
