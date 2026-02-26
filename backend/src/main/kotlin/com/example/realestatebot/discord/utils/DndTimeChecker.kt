package com.example.realestatebot.discord.utils

import org.springframework.stereotype.Component
import java.time.LocalTime

@Component
class DndTimeChecker {

    /**
     * DND 시간대 여부 확인
     * start: 23, end: 7 → 23:00~07:00 사이면 true
     */
    fun isDndTime(startHour: Int, endHour: Int): Boolean {
        val now = LocalTime.now().hour
        return if (startHour > endHour) {
            // 자정 넘어가는 경우 (23~07)
            now >= startHour || now < endHour
        } else if (startHour < endHour) {
            // 동일 날짜 내 (예: 09~18)
            now in startHour until endHour
        } else {
            // 시작과 끝이 같으면 DND 없음
            false
        }
    }
}
