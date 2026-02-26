package com.example.realestatebot.controller

import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/user")
class UserController {

    @GetMapping("/me")
    fun getMe(@AuthenticationPrincipal principal: OAuth2User?): Map<String, Any?> {
        if (principal == null) return mapOf("authenticated" to false)
        
        return mapOf(
            "authenticated" to true,
            "name" to principal.getAttribute<String>("username"),
            "avatar" to "https://cdn.discordapp.com/avatars/${principal.getAttribute<String>("id")}/${principal.getAttribute<String>("avatar")}.png",
            "discordId" to principal.getAttribute<String>("id")
        )
    }
}
