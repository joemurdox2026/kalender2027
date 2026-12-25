package com.joemurdox2026.kalender2027.data.remote

import android.util.Xml
import com.joemurdox2026.kalender2027.util.SafeUrlHelper
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader

data class RawRssItem(
    val title: String,
    val description: String,
    val link: String,
    val pubDate: String,
    val source: String
)

object RssParser {
    private val htmlTagRegex = Regex("<[^>]*>")
    private val multiWhitespaceRegex = Regex("\\s+")

    fun parse(xmlContent: String, fallbackSource: String, maxItems: Int = 20): List<RawRssItem> {
        val items = mutableListOf<RawRssItem>()
        try {
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(StringReader(xmlContent))

            var eventType = parser.eventType
            var insideItem = false
            var currentTag = ""
            var title = ""
            var description = ""
            var link = ""
            var pubDate = ""
            var source = ""

            while (eventType != XmlPullParser.END_DOCUMENT && items.size < maxItems) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        val tag = parser.name.lowercase()
                        if (tag == "item" || tag == "entry") {
                            insideItem = true
                            title = ""
                            description = ""
                            link = ""
                            pubDate = ""
                            source = ""
                        } else if (insideItem) {
                            currentTag = tag
                            if (tag == "link") {
                                val href = parser.getAttributeValue(null, "href")
                                if (!href.isNullOrBlank()) {
                                    link = href
                                }
                            }
                        }
                    }

                    XmlPullParser.TEXT -> {
                        if (insideItem && currentTag.isNotEmpty()) {
                            val text = parser.text ?: ""
                            when (currentTag) {
                                "title" -> title += text
                                "description", "summary", "content" -> description += text
                                "link" -> if (link.isBlank()) link += text
                                "pubdate", "published", "updated" -> pubDate += text
                                "source" -> source += text
                            }
                        }
                    }

                    XmlPullParser.END_TAG -> {
                        val tag = parser.name.lowercase()
                        if (tag == "item" || tag == "entry") {
                            val cleanTitle = cleanText(title)
                            val safeLink = SafeUrlHelper.sanitizeHttpsUrl(link)
                            if (cleanTitle.isNotBlank() && safeLink != null) {
                                items.add(
                                    RawRssItem(
                                        title = cleanTitle,
                                        description = cleanText(description).take(220),
                                        link = safeLink,
                                        pubDate = formatShortPubDate(cleanText(pubDate)),
                                        source = cleanText(source).ifBlank { fallbackSource }
                                    )
                                )
                            }
                            insideItem = false
                        }
                        currentTag = ""
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {
            return items
        }
        return items
    }

    private fun cleanText(raw: String): String {
        val noTags = raw.replace(htmlTagRegex, " ")
        val decoded = noTags
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")
        return decoded.replace(multiWhitespaceRegex, " ").trim()
    }

    private fun formatShortPubDate(raw: String): String {
        if (raw.isBlank()) return "Terbaru"
        // Typical RSS date: "Thu, 24 Dec 2026 10:30:00 GMT"
        val trimmed = raw.trim()
        return if (trimmed.length > 22) {
            trimmed.substring(0, 22).trimEnd(',', ' ')
        } else {
            trimmed
        }
    }
}
