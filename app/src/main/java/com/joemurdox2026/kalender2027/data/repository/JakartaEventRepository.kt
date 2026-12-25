package com.joemurdox2026.kalender2027.data.repository

import com.joemurdox2026.kalender2027.data.remote.RssParser
import com.joemurdox2026.kalender2027.domain.model.EventCategory
import com.joemurdox2026.kalender2027.domain.model.JakartaEvent
import com.joemurdox2026.kalender2027.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder

class JakartaEventRepository(
    private val okHttpClient: OkHttpClient
) {
    suspend fun fetchJakartaEvents(month: Int): Pair<List<JakartaEvent>, Boolean> = withContext(Dispatchers.IO) {
        val safeMonth = month.coerceIn(1, 12)
        val monthName = DateUtils.monthName(safeMonth)
        val qMonth = URLEncoder.encode(monthName, "UTF-8")

        val feeds = listOf(
            FeedSource(
                url = "https://news.google.com/rss/search?q=demo+Jakarta+$qMonth+2027&hl=id&gl=ID&ceid=ID:id",
                fallbackSource = "Berita Demo $monthName",
                defaultCategory = EventCategory.DEMO
            ),
            FeedSource(
                url = "https://news.google.com/rss/search?q=konser+musik+festival+Jakarta+$qMonth+2027&hl=id&gl=ID&ceid=ID:id",
                fallbackSource = "Agenda Konser $monthName",
                defaultCategory = EventCategory.KONSER
            ),
            FeedSource(
                url = "https://news.google.com/rss/search?q=event+pameran+Jakarta+$qMonth+2027&hl=id&gl=ID&ceid=ID:id",
                fallbackSource = "Event & Pameran $monthName",
                defaultCategory = EventCategory.LAINNYA
            )
        )

        val collected = mutableListOf<JakartaEvent>()

        for (feed in feeds) {
            try {
                val request = Request.Builder().url(feed.url).build()
                okHttpClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val xml = response.body?.string().orEmpty()
                        val items = RssParser.parse(xml, feed.fallbackSource, maxItems = 6)
                        items.forEachIndexed { index, raw ->
                            val category = classifyCategory(raw.title, raw.description, feed.defaultCategory)
                            collected.add(
                                JakartaEvent(
                                    id = "m${safeMonth}_${feed.defaultCategory.name}_${index}_${raw.title.hashCode()}",
                                    title = raw.title,
                                    summary = raw.description.ifBlank {
                                        "Agenda & berita Jakarta periode $monthName 2027 dari ${raw.source}."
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
                // Continue gracefully
            }
        }

        val monthlyHighlights = curatedMonthlyEvents(safeMonth, monthName)

        if (collected.isNotEmpty()) {
            val merged = (monthlyHighlights + collected).distinctBy { it.title.lowercase() }
            return@withContext Pair(merged, false)
        }

        Pair(monthlyHighlights, true)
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

    private fun curatedMonthlyEvents(month: Int, monthName: String): List<JakartaEvent> {
        val highlight = when (month) {
            1 -> Triple(
                "Event Tahun Baru & Car Free Day Perdana Januari 2027",
                "Rangkaian perayaan awal tahun di kawasan Bundaran HI, Monas, dan Ancol serta potensi rekayasa lalu lintas awal bulan.",
                EventCategory.LAINNYA
            )
            2 -> Triple(
                "Festival Imlek & Pameran Kreatif Jakarta Februari 2027",
                "Agenda perayaan Imlek 2578 Kongzili di Glodok/Pantjoran serta jadwal konser dan pameran akhir pekan.",
                EventCategory.KONSER
            )
            3 -> Triple(
                "Agenda Ramadan, Mudik Lebaran & Java Jazz Watch Maret 2027",
                "Pantauan pengamanan arus mudik, konser musik besar, serta potensi aksi aspirasi pekerja menjelang libur Idulfitri 1448 H.",
                EventCategory.KONSER
            )
            4 -> Triple(
                "Pameran Otomotif & Persiapan May Day April 2027",
                "Agenda pameran besar di JIExpo/ICE BSD serta koordinasi keamanan menjelang peringatan Hari Buruh.",
                EventCategory.LAINNYA
            )
            5 -> Triple(
                "Pantauan Aksi Hari Buruh (May Day) 1 Mei 2027",
                "Informasi potensi unjuk rasa buruh tahunan di kawasan Patung Kuda, Monas, dan Gedung DPR/MPR RI beserta rekayasa lalu lintas.",
                EventCategory.DEMO
            )
            6 -> Triple(
                "Jakarta Fair (PRJ) & HUT DKI Jakarta Juni 2027",
                "Perayaan puncak HUT DKI Jakarta dan pameran akbar tahunan di JIExpo Kemayoran lengkap dengan panggung konser musik.",
                EventCategory.KONSER
            )
            7 -> Triple(
                "Festival Musik Musim Panas & Pameran Nasional Juli 2027",
                "Jadwal festival musik, pameran buku/teknologi, serta kegiatan olahraga lari di GBK dan Senayan.",
                EventCategory.KONSER
            )
            8 -> Triple(
                "Pesta Rakyat HUT ke-82 RI & Pameran Agustus 2027",
                "Rangkaian upacara kenegaraan, karnaval kemerdekaan di Monas, dan rekayasa lalu lintas sekitar Istana Merdeka.",
                EventCategory.LAINNYA
            )
            9 -> Triple(
                "Konferensi, Pameran Bisnis & Konser September 2027",
                "Agenda pameran industri di JCC Senayan serta rangkaian konser musik internasional di GBK dan ICE BSD.",
                EventCategory.KONSER
            )
            10 -> Triple(
                "Pantauan Aksi Mahasiswa/Buruh & Festival Oktober 2027",
                "Waspadai potensi aksi penyampaian pendapat terkait evaluasi kebijakan publik serta agenda festival seni Jakarta.",
                EventCategory.DEMO
            )
            11 -> Triple(
                "Pameran Akhir Tahun & Konser Musik November 2027",
                "Deretan festival musik akhir tahun, expo teknologi, dan agenda bazar kreatif di Jakarta Selatan & Pusat.",
                EventCategory.KONSER
            )
            else -> Triple(
                "Pengamanan Nataru & Malam Tahun Baru Desember 2027",
                "Agenda konser malam pergantian tahun, car free night Sudirman-Thamrin, serta rekayasa lalu lintas Natal & Tahun Baru.",
                EventCategory.LAINNYA
            )
        }

        return listOf(
            JakartaEvent(
                id = "jkt_curated_${month}_1",
                title = highlight.first,
                summary = highlight.second,
                source = "Agenda $monthName 2027",
                publishedAt = "$monthName 2027",
                category = highlight.third,
                url = "https://www.jakarta.go.id/"
            ),
            JakartaEvent(
                id = "jkt_curated_${month}_2",
                title = "Pantauan Lalu Lintas & Potensi Demo Jakarta ($monthName 2027)",
                summary = "Cek kanal resmi Polda Metro Jaya & Dishub DKI Jakarta untuk pembaruan titik unjuk rasa dan pengalihan arus selama $monthName 2027.",
                source = "Info Lalu Lintas & Demo",
                publishedAt = "$monthName 2027",
                category = EventCategory.DEMO,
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
