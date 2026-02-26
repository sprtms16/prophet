package com.example.realestatebot.discord.listener

import com.example.realestatebot.domain.entity.ApartmentSubscription
import com.example.realestatebot.domain.repository.ApartmentSubscriptionRepository
import com.example.realestatebot.service.BlacklistService
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.springframework.stereotype.Component

@Component
class DiscordSubscriptionListener(
    private val subscriptionRepository: ApartmentSubscriptionRepository,
    private val blacklistService: BlacklistService
) : ListenerAdapter() {

    override fun onSlashCommandInteraction(event: SlashCommandInteractionEvent) {
        if (event.name != "구독") return

        val userId = event.user.id
        if (blacklistService.isBlacklisted(userId)) {
            event.reply("❌ 블랙리스트에 등록된 사용자는 명령어를 사용할 수 없습니다.").setEphemeral(true).queue()
            return
        }

        val apartmentName = event.getOption("아파트")?.asString ?: return
        val guildId = event.guild?.id ?: return
        val channelId = event.channel.id

        if (subscriptionRepository.existsByApartmentNameAndChannelId(apartmentName, channelId)) {
            event.reply("이미 이 채널에서 **$apartmentName**을(를) 구독 중입니다.").setEphemeral(true).queue()
            return
        }

        val subscription = ApartmentSubscription(
            apartmentName = apartmentName,
            guildId = guildId,
            channelId = channelId,
            userId = userId
        )

        subscriptionRepository.save(subscription)
        event.reply("✅ **$apartmentName** 구독이 완료되었습니다. 매일 정해진 시간에 뉴스를 보내드립니다.").queue()
    }

    // Command registration check is usually handled in DiscordBotConfig or a separate runner
}
