package com.example.realestatebot.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/status")
class PublicStatusController {

    @GetMapping
    fun getStatus(): Map<String, Any> {
        return mapOf(
            "status" to "running",
            "timestamp" to LocalDateTime.now().toString(),
            "version" to "0.0.1-SNAPSHOT"
        )
    }
}
