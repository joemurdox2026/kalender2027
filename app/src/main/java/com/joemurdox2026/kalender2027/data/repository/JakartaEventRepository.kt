package com.joemurdox2026.kalender2027.data.repository

import com.joemurdox2026.kalender2027.data.remote.RssParser
import com.joemurdox2026.kalender2027.domain.model.EventCategory
import com.joemurdox2026.kalender2027.domain.model.JakartaEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class JakartaEventRepository(
    private val okHttpClient: OkHttpClient
) {
    private val feeds = listOf(
        FeedSource(
            url = "https://news.google.com/rss/search?q=demo+Jakarta+terbaru&hl=id&gl=ID&ceid=ID:id",
            fallbackSource = "Berita Demo Jakarta",
            defaultCategory = EventCategory.DEMO
        ),
        FeedSource(
            url = "https://news.google.com/rss/search?q=konser+musik+festival+Jakarta+2027&hl=id&gl=ID&ceid=ID:id",
            fallbackSource = "Agenda Konser Jakarta",
            defaultCategory = EventCategory.KONSER
        ),
        FeedSource(
            url = "https://news.google.com/rss/search?q=event+pameran+besar+Jakarta+2027&hl=id&gl=ID&ceid=ID:id",
            fallbackSource = "Event & Pameran Jakarta",
            defaultCategory = EventCategory.LAINNYA
        )
    )

    suspend fun fetchJakartaEvents(): Pair<List<JakartaEvent>, Boolean> = withContext(Dispatchers.IO) {
        val collected = mutableListOf<JakartaEvent>()

        for (feed in feeds) {
            try {
                val request = Request.Builder().url(feed.url).build()
                okHttpClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val xml = response.body?.string().orEmpty()
                        val items = RssParser.parse(xml, feed.fallbackSource, maxItems = 8)
                        items.forEachIndexed { index, raw ->
                            val category = classifyCategory(raw.title, raw.description, feed.defaultCategory)
                            collected.add(
                                JakartaEvent(
                                    id = "${feed.defaultCategory.name}_${index}_${raw.title.hashCode()}",
                                    title = raw.title,
                                    summary = raw.description.ifBlank {
                                        "Informasi agenda & berita terkini seputar Jakarta dari ${raw.source}."
                                    },
                                    source = raw.source,
                                    publishedAt = raw.pubDate,
                                    category = category,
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
            val deduplicated = collected.distinctBy { it.title.lowercase() }
            return@withContext Pair(deduplicated, false)
        }

        Pair(curatedFallbackEvents(), true)
    }

    private fun classifyCategory(title: String, summary: String, defaultCategory: EventCategory): EventCategory {
        val text = "$title $summary".lowercase()
        return when {
            text.contains("demo") || text.contains("unjuk rasa") || text.contains("aksi ") ||
                text.contains("buruh") || text.contains("rekayasa lalu lintas") -> EventCategory.DEMO
            text.contains("konser") || text.contains("musik") || text.contains("festival") ||
                text.contains("tour") || text.contains("java jazz") -> EventCategory.KONSER
            else -> defaultCategory
        }
    }

    private fun curatedFallbackEvents(): List<JakartaEvent> {
        return listOf(
            JakartaEvent(
                id = "jkt_fallback_1",
                title = "Pantau Informasi Aksi Unjuk Rasa & Rekayasa Lalu Lintas Jakarta",
                summary = "Cek pembaruan resmi dari Polda Metro Jaya dan Dinas Perhubungan DKI Jakarta terkait potensi aksi massa di kawasan Monas, Patung Kuda, dan DPR RI.",
                source = "Portal Berita Publik (Offline)",
                publishedAt = "Panduan",
                category = EventCategory.DEMO,
                url = "https://www.jakarta.go.id/"
            ),
            JakartaEvent(
                id = "jkt_fallback_2",
                title = "Kalender Konser & Festival Musik Jakarta 2027",
                summary = "Sejumlah festival musik tahunan dan konser internasional biasanya digelar di GBK, ICE BSD, JIExpo Kemayoran, dan Ancol sepanjang tahun.",
                source = "Agenda Musik Jakarta (Offline)",
                publishedAt = "Agenda 2027",
                category = EventCategory.KONSER,
                url = "https://www.jakarta.go.id/"
            ),
            JakartaEvent(
                id = "jkt_fallback_3",
                title = "Pameran & Event Besar Jakarta (JCC, JIExpo & Monas)",
                summary = "Informasi pameran dagang, teknologi, otomotif, dan peringatan HUT DKI Jakarta setiap bulan Juni. Tekan Refresh saat terhubung ke internet untuk berita terbaru.",
                source = "Info Event Jakarta (Offline)",
                publishedAt = "Agenda 2027",
                category = EventCategory.LAINNYA,
                url = "https://www.jakarta.go.id/"
            )
        )
    }

    private data class FeedSource(
        val url: String,
        val fallbackSource: String,
        val defaultCategory: EventCategory
    )
}
