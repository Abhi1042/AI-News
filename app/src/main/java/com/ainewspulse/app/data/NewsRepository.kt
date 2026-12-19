package com.ainewspulse.app.data

import com.ainewspulse.app.model.FeedSource
import com.ainewspulse.app.model.NewsArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class NewsRepository(
    private val sources: List<FeedSource> = FeedSources.all
) {
    suspend fun fetchAllFeeds(): Pair<List<NewsArticle>, Int> = withContext(Dispatchers.IO) {
        val results = coroutineScope {
            sources.map { source ->
                async {
                    try {
                        val xml = downloadFeed(source.url)
                        RssParser.parse(xml, source)
                    } catch (_: Exception) {
                        emptyList()
                    }
                }
            }.awaitAll()
        }

        val failedCount = results.count { it.isEmpty() }
        val merged = results
            .flatten()
            .distinctBy { it.url }
            .sortedByDescending { it.publishedEpochMs }

        merged to failedCount
    }

    private fun downloadFeed(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("User-Agent", "AINewsPulse-Android/1.0")
            instanceFollowRedirects = true
        }
        return try {
            if (connection.responseCode in 200..299) {
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                ""
            }
        } finally {
            connection.disconnect()
        }
    }
}
