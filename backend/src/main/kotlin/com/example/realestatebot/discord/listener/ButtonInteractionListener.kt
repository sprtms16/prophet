package com.example.realestatebot.discord.listener

import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter
import org.springframework.stereotype.Component

@Component
class ButtonInteractionListener : ListenerAdapter() {

    override fun onButtonInteraction(event: ButtonInteractionEvent) {
        val customId = event.componentId
        val userId = event.user.id
        
        // customId format: action_userId (e.g., next_123456789)
        val parts = customId.split("_")
        if (parts.size < 2) return
        
        val buttonUserId = parts.last()
        
        if (userId != buttonUserId) {
            event.reply("❌ 본인이 실행한 명령어의 버튼만 사용할 수 있습니다.")
                .setEphemeral(true)
                .queue()
            return
        }
        
        // Paginator logic (Phase 4 improvement if needed)
        // Currently we send all news as individual messages for simplicity
    }
}
