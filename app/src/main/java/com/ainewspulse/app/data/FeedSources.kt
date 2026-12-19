package com.ainewspulse.app.data

import com.ainewspulse.app.model.FeedSource
import com.ainewspulse.app.model.NewsCategory
import com.ainewspulse.app.model.SourcePlatform

object FeedSources {
    val all: List<FeedSource> = listOf(
        // Official AI Labs & Top News
        FeedSource(
            name = "Google AI Blog",
            url = "https://blog.google/innovation-and-ai/technology/ai/rss/",
            defaultCategory = NewsCategory.RESEARCH
        ),
        FeedSource(
            name = "OpenAI News",
            url = "https://openai.com/news/rss.xml",
            defaultCategory = NewsCategory.MODELS
        ),
        FeedSource(
            name = "Google DeepMind",
            url = "https://deepmind.google/blog/rss.xml",
            defaultCategory = NewsCategory.RESEARCH
        ),
        FeedSource(
            name = "The Verge AI",
            url = "https://www.theverge.com/rss/ai-artificial-intelligence/index.xml",
            defaultCategory = NewsCategory.INDUSTRY
        ),
        FeedSource(
            name = "TechCrunch AI",
            url = "https://techcrunch.com/category/artificial-intelligence/feed/",
            defaultCategory = NewsCategory.INDUSTRY
        ),
        FeedSource(
            name = "MIT Tech Review AI",
            url = "https://www.technologyreview.com/topic/artificial-intelligence/feed/",
            defaultCategory = NewsCategory.SAFETY
        ),
        FeedSource(
            name = "The Guardian AI",
            url = "https://www.theguardian.com/technology/artificialintelligenceai/rss",
            defaultCategory = NewsCategory.SAFETY
        ),
        FeedSource(
            name = "MarkTechPost",
            url = "https://www.marktechpost.com/feed/",
            defaultCategory = NewsCategory.MODELS
        ),
        FeedSource(
            name = "Hugging Face Blog",
            url = "https://huggingface.co/blog/feed.xml",
            defaultCategory = NewsCategory.MODELS
        ),

        // X / Twitter AI Feeds (FxTwitter per-account RSS + Google News X/Twitter search)
        FeedSource(
            name = "X • @OpenAI",
            url = "https://fxtwitter.com/OpenAI/feed.xml",
            defaultCategory = NewsCategory.TWITTER,
            platform = SourcePlatform.TWITTER
        ),
        FeedSource(
            name = "X • @GoogleDeepMind",
            url = "https://fxtwitter.com/GoogleDeepMind/feed.xml",
            defaultCategory = NewsCategory.TWITTER,
            platform = SourcePlatform.TWITTER
        ),
        FeedSource(
            name = "X • @AnthropicAI",
            url = "https://fxtwitter.com/AnthropicAI/feed.xml",
            defaultCategory = NewsCategory.TWITTER,
            platform = SourcePlatform.TWITTER
        ),
        FeedSource(
            name = "X • @karpathy",
            url = "https://fxtwitter.com/karpathy/feed.xml",
            defaultCategory = NewsCategory.TWITTER,
            platform = SourcePlatform.TWITTER
        ),
        FeedSource(
            name = "X / Twitter AI Buzz",
            url = "https://news.google.com/rss/search?q=AI+(site:x.com+OR+site:twitter.com+OR+%22on+X%22)+when:7d&hl=en-US&gl=US&ceid=US:en",
            defaultCategory = NewsCategory.TWITTER,
            platform = SourcePlatform.TWITTER
        ),

        // Reddit AI Feeds (Google News indexed RSS — works after Reddit shut native RSS Nov 13, 2026)
        FeedSource(
            name = "Reddit • r/LocalLLaMA & ML",
            url = "https://news.google.com/rss/search?q=(site:reddit.com/r/LocalLLaMA+OR+site:reddit.com/r/MachineLearning+OR+site:reddit.com/r/artificial)+when:7d&hl=en-US&gl=US&ceid=US:en",
            defaultCategory = NewsCategory.REDDIT,
            platform = SourcePlatform.REDDIT
        ),
        FeedSource(
            name = "Reddit • r/OpenAI & Singularity",
            url = "https://news.google.com/rss/search?q=(site:reddit.com/r/OpenAI+OR+site:reddit.com/r/singularity)+when:7d&hl=en-US&gl=US&ceid=US:en",
            defaultCategory = NewsCategory.REDDIT,
            platform = SourcePlatform.REDDIT
        )
    )
}
