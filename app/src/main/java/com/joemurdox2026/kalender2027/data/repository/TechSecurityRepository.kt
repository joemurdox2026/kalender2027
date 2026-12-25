package com.joemurdox2026.kalender2027.data.repository

import com.joemurdox2026.kalender2027.data.remote.RssParser
import com.joemurdox2026.kalender2027.domain.model.TechCategory
import com.joemurdox2026.kalender2027.domain.model.TechSecurityItem
import com.joemurdox2026.kalender2027.domain.model.UrgencyLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class TechSecurityRepository(
    private val okHttpClient: OkHttpClient
) {
    private val feeds = listOf(
        FeedSource(
            url = "https://feeds.feedburner.com/TheHackersNews",
            fallbackSource = "The Hacker News"
        ),
        FeedSource(
            url = "https://www.bleepingcomputer.com/feed/",
            fallbackSource = "BleepingComputer"
        ),
        FeedSource(
            url = "https://news.google.com/rss/search?q=AI+database+operating+system+conference+2027&hl=en&gl=US&ceid=US:en",
            fallbackSource = "Tech & AI Agenda"
        )
    )

    suspend fun fetchTechSecurityFeed(): Pair<List<TechSecurityItem>, Boolean> = withContext(Dispatchers.IO) {
        val collected = mutableListOf<TechSecurityItem>()

        for (feed in feeds) {
            try {
                val request = Request.Builder().url(feed.url).build()
                okHttpClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val xml = response.body?.string().orEmpty()
                        val items = RssParser.parse(xml, feed.fallbackSource, maxItems = 8)
                        items.forEachIndexed { index, raw ->
                            val category = classifyCategory(raw.title, raw.description)
                            val urgency = classifyUrgency(raw.title, raw.description, category)
                            collected.add(
                                TechSecurityItem(
                                    id = "${feed.fallbackSource.hashCode()}_${index}_${raw.title.hashCode()}",
                                    title = raw.title,
                                    summary = raw.description.ifBlank {
                                        "Laporan teknologi dan keamanan siber dari ${raw.source}."
                                    },
                                    source = raw.source,
                                    publishedAt = raw.pubDate,
                                    category = category,
                                    urgency = urgency,
                                    url = raw.link
                                )
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                // Continue gracefully with other feeds or fallback
            }
        }

        if (collected.isNotEmpty()) {
            val combined = (curatedAgendaHighlights().take(3) + collected)
                .distinctBy { it.title.lowercase() }
            return@withContext Pair(combined, false)
        }

        Pair(curatedAgendaHighlights(), true)
    }

    private fun classifyCategory(title: String, summary: String): TechCategory {
        val text = "$title $summary".lowercase()
        return when {
            text.contains("ransomware") || text.contains("data breach") ||
                text.contains("breach") || text.contains("hacked") ||
                text.contains("extortion") || text.contains("leak") -> TechCategory.BREACH_RANSOMWARE
            text.contains("ai ") || text.contains("llm") || text.contains("openai") ||
                text.contains("gemini") || text.contains("machine learning") ||
                text.contains("neural") -> TechCategory.AI
            text.contains("postgres") || text.contains("mysql") || text.contains("oracle") ||
                text.contains("mongodb") || text.contains("database") ||
                text.contains("sql") -> TechCategory.DB
            text.contains("linux") || text.contains("windows") || text.contains("android") ||
                text.contains("ios") || text.contains("macos") ||
                text.contains("kernel") || text.contains("ubuntu") -> TechCategory.OS
            else -> TechCategory.SECURITY
        }
    }

    private fun classifyUrgency(title: String, summary: String, category: TechCategory): UrgencyLevel {
        val text = "$title $summary".lowercase()
        return when {
            category == TechCategory.BREACH_RANSOMWARE ||
                text.contains("zero-day") || text.contains("0-day") ||
                text.contains("critical") || text.contains("actively exploited") ||
                text.contains("rce") -> UrgencyLevel.TINGGI
            category == TechCategory.SECURITY ||
                text.contains("vulnerability") || text.contains("patch") ||
                text.contains("cve-") || text.contains("flaw") -> UrgencyLevel.SEDANG
            else -> UrgencyLevel.INFO
        }
    }

    private fun curatedAgendaHighlights(): List<TechSecurityItem> {
        return listOf(
            TechSecurityItem(
                id = "tech_agenda_1",
                title = "Agenda RSA Conference & Black Hat 2027 (Cybersecurity)",
                summary = "Konferensi keamanan siber global utama yang membahas ancaman ransomware, zero-trust architecture, AI security, dan respons insiden tingkat enterprise.",
                source = "Agenda Tech 2027",
                publishedAt = "Q2 - Q3 2027",
                category = TechCategory.SECURITY,
                urgency = UrgencyLevel.INFO,
                url = "https://www.rsaconference.com/"
            ),
            TechSecurityItem(
                id = "tech_agenda_2",
                title = "Google I/O, Android 17/18 Preview & AI Developer Summit",
                summary = "Pembaruan ekosistem Android, model AI generatif, dan peningkatan privasi serta keamanan aplikasi mobile modern.",
                source = "Agenda Tech 2027",
                publishedAt = "Mei 2027",
                category = TechCategory.AI,
                urgency = UrgencyLevel.INFO,
                url = "https://io.google/"
            ),
            TechSecurityItem(
                id = "tech_agenda_3",
                title = "Rilis Pembaruan Database & Enterprise OS (PostgreSQL, Linux LTS)",
                summary = "Pemantauan rilis patch keamanan kernel Linux, pembaruan Windows/Android bulanan, serta versi mayor PostgreSQL dan sistem basis data cloud.",
                source = "Agenda Tech 2027",
                publishedAt = "Sepanjang 2027",
                category = TechCategory.DB,
                urgency = UrgencyLevel.SEDANG,
                url = "https://www.postgresql.org/"
            ),
            TechSecurityItem(
                id = "tech_agenda_4",
                title = "Panduan Pemantauan Insiden Breach & Ransomware Global",
                summary = "Hubungkan perangkat ke internet lalu tekan Refresh untuk menarik feed keamanan terkini dari The Hacker News dan BleepingComputer.",
                source = "Radar Keamanan (Offline)",
                publishedAt = "Terkurasi",
                category = TechCategory.BREACH_RANSOMWARE,
                urgency = UrgencyLevel.TINGGI,
                url = "https://thehackernews.com/"
            )
        )
    }

    private data class FeedSource(
        val url: String,
        val fallbackSource: String
    )
}
