package com.ainewspulse.app

import com.ainewspulse.app.data.RssParser
import com.ainewspulse.app.model.FeedSource
import com.ainewspulse.app.model.NewsCategory
import com.ainewspulse.app.model.SourcePlatform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RssParserTest {
    @Test
    fun parsesRssItemWithMediaThumbnail() {
        val sample = """
            <rss xmlns:media="http://search.yahoo.com/mrss/"><channel>
              <item>
                <title>Open-Weight LLM Release Sets New Benchmark</title>
                <link>https://example.com/ai-model</link>
                <media:thumbnail url="https://cdn.example.com/thumb.jpg" />
                <description><![CDATA[<p>New <b>open-weight</b> model released today.</p>]]></description>
                <pubDate>Fri, 18 Dec 2026 10:00:00 +0000</pubDate>
              </item>
            </channel></rss>
        """.trimIndent()

        val feed = FeedSource("Test Feed", "https://example.com/rss", NewsCategory.INDUSTRY)
        val parsed = RssParser.parse(sample, feed)

        assertEquals(1, parsed.size)
        assertEquals("https://cdn.example.com/thumb.jpg", parsed[0].imageUrl)
        assertEquals(NewsCategory.MODELS, parsed[0].category)
        assertTrue(parsed[0].summary.contains("open-weight"))
    }

    @Test
    fun extractsInlineImgAndPreservesRedditPlatform() {
        val sample = """
            <rss><channel>
              <item>
                <title>LocalLLaMA quantization thread</title>
                <link>https://www.reddit.com/r/LocalLLaMA/comments/abc123</link>
                <description>&lt;img src="https://i.redd.it/example.png" /&gt; Great benchmark results.</description>
                <pubDate>Sat, 19 Dec 2026 08:00:00 +0000</pubDate>
              </item>
            </channel></rss>
        """.trimIndent()

        val feed = FeedSource(
            "Reddit • r/LocalLLaMA",
            "https://news.google.com/rss/search?q=site:reddit.com/r/LocalLLaMA",
            NewsCategory.REDDIT,
            SourcePlatform.REDDIT
        )
        val parsed = RssParser.parse(sample, feed)

        assertEquals(1, parsed.size)
        assertEquals(SourcePlatform.REDDIT, parsed[0].platform)
        assertEquals(NewsCategory.REDDIT, parsed[0].category)
        assertEquals("https://i.redd.it/example.png", parsed[0].imageUrl)
    }
}
