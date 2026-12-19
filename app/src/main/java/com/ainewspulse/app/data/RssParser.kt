package com.ainewspulse.app.data

import com.ainewspulse.app.model.FeedSource
import com.ainewspulse.app.model.NewsArticle
import com.ainewspulse.app.model.NewsCategory
import com.ainewspulse.app.model.SourcePlatform
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object RssParser {

    private val imgSrcRegex = Regex("<img[^>]+src=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)

    private val dateFormats = listOf(
        SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH),
        SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.ENGLISH),
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ENGLISH),
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.ENGLISH),
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.ENGLISH)
    )

    fun parse(xml: String, feed: FeedSource, maxItems: Int = 15): List<NewsArticle> {
        val articles = mutableListOf<NewsArticle>()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var insideEntry = false
        var title = ""
        var summaryRaw = ""
        var link = ""
        var pubDateRaw = ""
        var imageUrl: String? = null

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && articles.size < maxItems) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.lowercase(Locale.ROOT)
                    if (tag == "item" || tag == "entry") {
                        insideEntry = true
                        title = ""
                        summaryRaw = ""
                        link = ""
                        pubDateRaw = ""
                        imageUrl = null
                    } else if (insideEntry) {
                        when (tag) {
                            "title" -> title = safeNextText(parser)
                            "description", "summary", "content", "content:encoded" -> {
                                val text = safeNextText(parser)
                                if (summaryRaw.isBlank()) {
                                    summaryRaw = text
                                }
                                if (imageUrl == null) {
                                    imageUrl = extractImageUrlFromHtml(text)
                                }
                            }
                            "link" -> {
                                val href = parser.getAttributeValue(null, "href")
                                val rel = parser.getAttributeValue(null, "rel")
                                val type = parser.getAttributeValue(null, "type") ?: ""
                                if (!href.isNullOrBlank() && (rel == "enclosure" || type.startsWith("image/"))) {
                                    if (imageUrl == null) imageUrl = normalizeImageUrl(href)
                                } else if (!href.isNullOrBlank()) {
                                    link = href.trim()
                                } else {
                                    val text = safeNextText(parser)
                                    if (text.isNotBlank()) link = text.trim()
                                }
                            }
                            "media:thumbnail", "media:content", "itunes:image" -> {
                                val candidate = parser.getAttributeValue(null, "url")
                                    ?: parser.getAttributeValue(null, "href")
                                val medium = parser.getAttributeValue(null, "medium") ?: ""
                                val type = parser.getAttributeValue(null, "type") ?: ""
                                if (imageUrl == null && !candidate.isNullOrBlank()) {
                                    if (tag == "media:thumbnail" || tag == "itunes:image" ||
                                        medium == "image" || type.startsWith("image/") ||
                                        looksLikeImageUrl(candidate)
                                    ) {
                                        imageUrl = normalizeImageUrl(candidate)
                                    }
                                }
                            }
                            "enclosure" -> {
                                val type = parser.getAttributeValue(null, "type") ?: ""
                                val candidate = parser.getAttributeValue(null, "url")
                                if (imageUrl == null && !candidate.isNullOrBlank() &&
                                    (type.startsWith("image/") || looksLikeImageUrl(candidate))
                                ) {
                                    imageUrl = normalizeImageUrl(candidate)
                                }
                            }
                            "pubdate", "published", "updated" -> {
                                if (pubDateRaw.isBlank()) {
                                    pubDateRaw = safeNextText(parser)
                                }
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name.lowercase(Locale.ROOT)
                    if ((tag == "item" || tag == "entry") && insideEntry) {
                        insideEntry = false
                        val cleanTitle = stripHtml(title).trim()
                        val cleanUrl = link.trim()
                        if (cleanTitle.isNotEmpty() && cleanUrl.startsWith("http")) {
                            val cleanSummary = stripHtml(summaryRaw).trim().take(220)
                            val epoch = parseDateToEpoch(pubDateRaw)
                            val label = formatDateLabel(epoch, pubDateRaw)
                            val category = when (feed.platform) {
                                SourcePlatform.TWITTER -> NewsCategory.TWITTER
                                SourcePlatform.REDDIT -> NewsCategory.REDDIT
                                SourcePlatform.WEB -> classify(cleanTitle, cleanSummary, feed.defaultCategory)
                            }
                            articles.add(
                                NewsArticle(
                                    id = sha256(cleanUrl).take(16),
                                    title = cleanTitle,
                                    summary = cleanSummary.ifEmpty { "Tap to read full coverage on ${feed.name}." },
                                    url = cleanUrl,
                                    source = feed.name,
                                    category = category,
                                    publishedLabel = label,
                                    publishedEpochMs = epoch,
                                    imageUrl = imageUrl,
                                    platform = feed.platform
                                )
                            )
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return articles
    }

    internal fun extractImageUrlFromHtml(rawHtml: String): String? {
        val unescaped = rawHtml
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&amp;", "&")
        val match = imgSrcRegex.find(unescaped) ?: return null
        val url = match.groupValues.getOrNull(1)?.trim() ?: return null
        if (url.contains("1x1") || url.contains("pixel") || url.contains("feedburner")) return null
        return normalizeImageUrl(url)
    }

    private fun normalizeImageUrl(raw: String): String? {
        val trimmed = raw.trim().replace("&amp;", "&")
        return when {
            trimmed.startsWith("https://") || trimmed.startsWith("http://") -> trimmed
            trimmed.startsWith("//") -> "https:$trimmed"
            else -> null
        }
    }

    private fun looksLikeImageUrl(url: String): Boolean {
        val lower = url.lowercase(Locale.ROOT).substringBefore("?")
        return listOf(".jpg", ".jpeg", ".png", ".webp", ".gif").any { lower.endsWith(it) }
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return try {
            parser.nextText() ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun stripHtml(raw: String): String {
        return raw
            .replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace(Regex("\s+"), " ")
    }

    private fun parseDateToEpoch(raw: String): Long {
        if (raw.isBlank()) return System.currentTimeMillis()
        for (fmt in dateFormats) {
            try {
                val parsed = synchronized(fmt) { fmt.parse(raw.trim()) }
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // try next format
            }
        }
        return System.currentTimeMillis()
    }

    private fun formatDateLabel(epochMs: Long, raw: String): String {
        if (raw.isBlank()) return "Recent"
        val out = SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH)
        return out.format(Date(epochMs))
    }

    internal fun classify(title: String, summary: String, fallback: NewsCategory): NewsCategory {
        val text = "$title $summary".lowercase(Locale.ROOT)
        return when {
            listOf("safety", "regulation", "lawsuit", "sue", "policy", "governance", "resign", "ethics").any { it in text } ->
                NewsCategory.SAFETY
            listOf("model", "release", "llm", "weights", "open-weight", "gpt", "gemini", "claude", "llama", "deepseek", "qwen").any { it in text } ->
                NewsCategory.MODELS
            listOf("paper", "research", "study", "benchmark", "breakthrough", "arxiv", "quantum", "science").any { it in text } ->
                NewsCategory.RESEARCH
            listOf("funding", "acquisition", "chip", "gpu", "nvidia", "hynix", "startup", "revenue", "enterprise").any { it in text } ->
                NewsCategory.INDUSTRY
            else -> fallback
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
