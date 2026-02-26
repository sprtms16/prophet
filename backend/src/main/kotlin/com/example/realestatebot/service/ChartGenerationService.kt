package com.example.realestatebot.service

import com.example.realestatebot.domain.dto.UnifiedNewsDto
import org.jfree.chart.ChartFactory
import org.jfree.chart.ChartUtils
import org.jfree.chart.plot.PlotOrientation
import org.jfree.data.category.DefaultCategoryDataset
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.io.ByteArrayOutputStream

@Service
class ChartGenerationService {

    private val log = LoggerFactory.getLogger(javaClass)

    fun generateSentimentChart(newsList: List<UnifiedNewsDto>): ByteArray? {
        return try {
            val dataset = DefaultCategoryDataset()
            val positiveCount = newsList.count { it.sentiment == "POSITIVE" }
            val negativeCount = newsList.count { it.sentiment == "NEGATIVE" }
            val neutralCount = newsList.count { it.sentiment == "NEUTRAL" }

            dataset.addValue(positiveCount.toDouble(), "count", "호재")
            dataset.addValue(negativeCount.toDouble(), "count", "악재")
            dataset.addValue(neutralCount.toDouble(), "count", "중립")

            val chart = ChartFactory.createBarChart(
                "뉴스 감성 분석",
                "감성",
                "건수",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false
            )

            val out = ByteArrayOutputStream()
            ChartUtils.writeChartAsPNG(out, chart, 400, 300)
            out.toByteArray()
        } catch (e: Exception) {
            log.error("[ChartGenerationService] 차트 생성 실패", e)
            null
        }
    }
}
