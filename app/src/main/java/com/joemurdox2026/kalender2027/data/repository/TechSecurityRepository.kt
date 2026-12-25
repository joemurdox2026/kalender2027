package com.joemurdox2026.kalender2027.data.repository

import com.joemurdox2026.kalender2027.data.remote.RssParser
import com.joemurdox2026.kalender2027.domain.model.TechCategory
import com.joemurdox2026.kalender2027.domain.model.TechSecurityItem
import com.joemurdox2026.kalender2027.domain.model.UrgencyLevel
import com.joemurdox2026.kalender2027.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder

class TechSecurityRepository(
    private val okHttpClient: OkHttpClient
) {
    private val englishMonths = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    suspend fun fetchTechSecurityFeed(month: Int): Pair<List<TechSecurityItem>, Boolean> = withContext(Dispatchers.IO) {
        val safeMonth = month.coerceIn(1, 12)
        val idMonth = DateUtils.monthName(safeMonth)
        val enMonth = englishMonths.getOrElse(safeMonth - 1) { "January" }
        val qMonth = URLEncoder.encode(enMonth, "UTF-8")

        val feeds = listOf(
            FeedSource(
                url = "https://feeds.feedburner.com/TheHackersNews",
                fallbackSource = "The Hacker News"
            ),
            FeedSource(
                url = "https://www.bleepingcomputer.com/feed/",
                fallbackSource = "BleepingComputer"
            ),
            FeedSource(
                url = "https://news.google.com/rss/search?q=AI+database+operating+system+cybersecurity+$qMonth+2027&hl=en&gl=US&ceid=US:en",
                fallbackSource = "Tech & AI ($idMonth)"
            )
        )

        val collected = mutableListOf<TechSecurityItem>()

        for (feed in feeds) {
            try {
                val request = Request.Builder().url(feed.url).build()
                okHttpClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val xml = response.body?.string().orEmpty()
                        val items = RssParser.parse(xml, feed.fallbackSource, maxItems = 6)
                        items.forEachIndexed { index, raw ->
                            val category = classifyCategory(raw.title, raw.description)
                            val urgency = classifyUrgency(raw.title, raw.description, category)
                            collected.add(
                                TechSecurityItem(
                                    id = "m${safeMonth}_${feed.fallbackSource.hashCode()}_${index}_${raw.title.hashCode()}",
                                    title = raw.title,
                                    summary = raw.description.ifBlank {
                                        "Laporan teknologi dan keamanan siber periode $idMonth 2027 dari ${raw.source}."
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
                // Continue gracefully
            }
        }

        val monthlyHighlights = curatedMonthlyAgenda(safeMonth, idMonth)

        if (collected.isNotEmpty()) {
            val combined = (monthlyHighlights + collected).distinctBy { it.title.lowercase() }
            return@withContext Pair(combined, false)
        }

        Pair(monthlyHighlights, true)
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

    private fun curatedMonthlyAgenda(month: Int, monthName: String): List<TechSecurityItem> {
        val agenda = when (month) {
            1 -> Triple("CES 2027 & Siklus Patch Keamanan Awal Tahun", "Rilis inovasi hardware AI, edge computing, serta Patch Tuesday OS & browser Januari 2027.", TechCategory.AI)
            2 -> Triple("MWC Barcelona & FOSDEM 2027 (Open Source & OS)", "Pembahasan ekosistem mobile OS, kernel Linux, serta keamanan jaringan 5G/6G.", TechCategory.OS)
            3 -> Triple("KubeCon EU & Agenda Cloud Database Maret 2027", "Konferensi cloud-native, skalabilitas PostgreSQL/distributed DB, dan zero-trust security.", TechCategory.DB)
            4 -> Triple("RSA Conference 2027 (Global Cybersecurity)", "Agenda utama keamanan siber enterprise: deteksi ransomware, AI defense, dan respons breach.", TechCategory.SECURITY)
            5 -> Triple("Google I/O & Microsoft Build 2027 (AI & OS)", "Pembaruan besar model AI generatif, Android/Windows developer platform, dan keamanan app.", TechCategory.AI)
            6 -> Triple("WWDC 2027 & Audit Keamanan Tengah Tahun", "Rilis preview ekosistem OS terbaru dan tinjauan insiden data breach semester pertama.", TechCategory.OS)
            7 -> Triple("Pantauan Zero-Day & Ransomware Kuartal 3", "Evaluasi patch keamanan database kritis dan ancaman ransomware musiman Juli 2027.", TechCategory.BREACH_RANSOMWARE)
            8 -> Triple("Black Hat USA & DEF CON 2027", "Pengungkapan riset kerentanan terbaru, exploit mitigation, dan simulasi pertahanan siber.", TechCategory.SECURITY)
            9 -> Triple("Rilis Mayor PostgreSQL & Konferensi Database", "Pembaruan fitur SQL, performa vector search untuk AI, serta hardening basis data enterprise.", TechCategory.DB)
            10 -> Triple("Ubuntu LTS Update & Cybersecurity Awareness Month", "Momentum penguatan keamanan siber organisasi dan pembaruan sistem operasi Linux/server.", TechCategory.OS)
            11 -> Triple("AWS re:Invent & Enterprise Cloud AI Summit", "Peluncuran layanan cloud AI, managed database generasi baru, dan keamanan multi-cloud.", TechCategory.AI)
            else -> Triple("Laporan Tahunan Breach & Ransomware 2027", "Rekapitulasi insiden siber terbesar sepanjang 2027 dan prediksi ancaman tahun berikutnya.", TechCategory.BREACH_RANSOMWARE)
        }

        return listOf(
            TechSecurityItem(
                id = "tech_curated_${month}_1",
                title = agenda.first,
                summary = agenda.second,
                source = "Agenda Tech $monthName 2027",
                publishedAt = "$monthName 2027",
                category = agenda.third,
                urgency = if (agenda.third == TechCategory.BREACH_RANSOMWARE) UrgencyLevel.TINGGI else UrgencyLevel.INFO,
                url = "https://thehackernews.com/"
            ),
            TechSecurityItem(
                id = "tech_curated_${month}_2",
                title = "Radar Breach & Ransomware — $monthName 2027",
                summary = "Pantauan insiden kebocoran data dan serangan ransomware global untuk referensi periode $monthName 2027.",
                source = "Radar Siber",
                publishedAt = "$monthName 2027",
                category = TechCategory.BREACH_RANSOMWARE,
                urgency = UrgencyLevel.TINGGI,
                url = "https://www.bleepingcomputer.com/"
            )
        )
    }

    private data class FeedSource(
        val url: String,
        val fallbackSource: String
    )
}
