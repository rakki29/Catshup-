package com.catchup.app

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class ProgramItem(
    val id: String,
    val name: String,
    val channel: String,
    val pageUrl: String,
    val tag: String
)

data class CuratedEpisode(
    val title: String,
    val programName: String,
    val dateLabel: String,
    val pageUrl: String,
    val channel: String
)

object CatalogData {

    fun recentDates(count: Int = 8): List<String> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val list = mutableListOf<String>()
        for (i in 0 until count) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            list.add(fmt.format(cal.time))
        }
        return list
    }

    fun programsFor(channel: String): List<ProgramItem> {
        return if (channel == "2M") {
            listOf(
                ProgramItem("2m_jt", "نشرة الأخبار المسائية 2M", "2M", "https://2m.ma/ar/replay", "إخباري • محدث"),
                ProgramItem("2m_mij", "مداولات / مواضيع الساعة", "2M", "https://2m.ma/ar/replay", "حواري • محدث"),
                ProgramItem("2m_sabah", "صباحيات دوزيم", "2M", "https://2m.ma/ar/replay", "مجتمع • محدث"),
                ProgramItem("2m_doc", "وثائقيات وتقارير دوزيم", "2M", "https://2m.ma/ar/replay", "وثائقي • محدث"),
                ProgramItem("2m_sport", "حصاد الرياضة الوطنية", "2M", "https://2m.ma/ar/replay", "رياضة • محدث"),
                ProgramItem("2m_eco", "الاقتصاد والمقاولة", "2M", "https://2m.ma/ar/replay", "اقتصاد • محدث"),
                ProgramItem("2m_cult", "ثقافة وفنون المغرب", "2M", "https://2m.ma/ar/replay", "ثقافة • محدث"),
                ProgramItem("2m_inv", "تحقيقات وميدان", "2M", "https://2m.ma/ar/replay", "استقصاء • محدث")
            )
        } else {
            listOf(
                ProgramItem("aj_mbl", "ما وراء الخبر", "AJ360", "https://www.aljazeera360.com/", "تحليل • محدث"),
                ProgramItem("aj_doc", "الجزيرة الوثائقية — مختارات", "AJ360", "https://www.aljazeera360.com/", "وثائقي • محدث"),
                ProgramItem("aj_eco", "في العمق الاقتصادي", "AJ360", "https://www.aljazeera360.com/", "اقتصاد • محدث"),
                ProgramItem("aj_tech", "العلم والتكنولوجيا", "AJ360", "https://www.aljazeera360.com/", "تقنية • محدث"),
                ProgramItem("aj_hist", "ذاكرة وتاريخ", "AJ360", "https://www.aljazeera360.com/", "تاريخ • محدث"),
                ProgramItem("aj_talk", "حوارات الجزيرة 360", "AJ360", "https://www.aljazeera360.com/", "حوار • محدث")
            )
        }
    }

    fun buildRandomCuratedPool(channel: String): List<CuratedEpisode> {
        val dates = recentDates(7)
        val progs = programsFor(channel)
        val pool = mutableListOf<CuratedEpisode>()
        progs.forEachIndexed { idx, p ->
            val d = dates[idx % dates.size]
            pool.add(
                CuratedEpisode(
                    title = "${p.name} — حلقة مختارة ($d)",
                    programName = p.name,
                    dateLabel = d,
                    pageUrl = p.pageUrl,
                    channel = channel
                )
            )
        }
        return pool.shuffled()
    }
}

