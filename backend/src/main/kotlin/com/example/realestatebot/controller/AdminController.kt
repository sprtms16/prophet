package com.example.realestatebot.controller

import com.example.realestatebot.domain.entity.BlacklistedUser
import com.example.realestatebot.service.BlacklistService
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/admin/blacklist")
class AdminController(
    private val blacklistService: BlacklistService
) {

    @GetMapping
    fun getBlacklist(): List<BlacklistedUser> {
        return blacklistService.getAllBlacklisted()
    }

    @PostMapping
    fun addToBlacklist(@RequestBody request: Map<String, String>) {
        val userId = request["userId"] ?: throw IllegalArgumentException("userId is required")
        val reason = request["reason"] ?: "Admin manual ban"
        val hours = request["hours"]?.toLong()
        
        blacklistService.addToBlacklist(userId, reason, hours)
    }

    @DeleteMapping("/{userId}")
    fun removeFromBlacklist(@PathVariable userId: String) {
        blacklistService.removeFromBlacklist(userId)
    }
}
