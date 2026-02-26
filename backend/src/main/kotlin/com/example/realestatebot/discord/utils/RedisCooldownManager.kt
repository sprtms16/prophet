package com.example.realestatebot.discord.utils

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

@Component
class RedisCooldownManager(
    private val redisTemplate: StringRedisTemplate
) {
    private val COOLDOWN_PREFIX = "cooldown:"

    fun isOnCooldown(userId: String, command: String): Boolean {
        val key = "$COOLDOWN_PREFIX$command:$userId"
        return redisTemplate.hasKey(key)
    }

    fun setCooldown(userId: String, command: String, seconds: Long) {
        val key = "$COOLDOWN_PREFIX$command:$userId"
        redisTemplate.opsForValue().set(key, "active", seconds, TimeUnit.SECONDS)
    }

    fun getRemainingCooldown(userId: String, command: String): Long {
        val key = "$COOLDOWN_PREFIX$command:$userId"
        return redisTemplate.getExpire(key, TimeUnit.SECONDS)
    }
}
