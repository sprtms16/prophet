package com.example.realestatebot.config

import net.dv8tion.jda.api.JDA
import net.dv8tion.jda.api.JDABuilder
import net.dv8tion.jda.api.requests.GatewayIntent
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class DiscordBotConfig(
    @Value("${discord.bot-token}") private val botToken: String,
    private val subscriptionListener: DiscordSubscriptionListener,
    private val manualSearchListener: ManualSearchListener,
    private val guildJoinListener: GuildJoinListener,
    private val buttonInteractionListener: ButtonInteractionListener,
    private val cacheCommandListener: CacheCommandListener
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Bean
    fun jda(): JDA {
        log.info("[DiscordBotConfig] JDA 초기화 시작")
        val jda = JDABuilder.createDefault(botToken)
            .enableIntents(
                GatewayIntent.GUILD_MESSAGES,
                GatewayIntent.MESSAGE_CONTENT,
                GatewayIntent.GUILD_MEMBERS
            )
            .addEventListeners(
                subscriptionListener,
                manualSearchListener,
                guildJoinListener,
                buttonInteractionListener,
                cacheCommandListener
            )
            .build()
            .awaitReady()

        registerCommands(jda)

        log.info("[DiscordBotConfig] JDA 초기화 완료: ping={}ms", jda.gatewayPing)
        return jda
    }

    private fun registerCommands(jda: JDA) {
        jda.updateCommands().addCommands(
            Commands.slash("구독", "부동산 뉴스 구독")
                .addOption(OptionType.STRING, "아파트", "구독할 아파트 이름", true),
            Commands.slash("검색", "실시간 부동산 뉴스 검색")
                .addOption(OptionType.STRING, "아파트", "검색할 아파트 이름", true),
            Commands.slash("캐시초기화", "관리자용 캐시 초기화")
        ).queue()
        log.info("[DiscordBotConfig] 슬래시 명령어 등록 완료")
    }
}
