package com.ainewspulse.app.model

enum class SourcePlatform(val badge: String) {
    WEB("Web"),
    TWITTER("X"),
    REDDIT("Reddit")
}

enum class NewsCategory(val label: String) {
    ALL("For you"),
    TWITTER("X / Twitter"),
    REDDIT("Reddit"),
    MODELS("Models"),
    SAFETY("Safety & Policy"),
    RESEARCH("Research"),
    INDUSTRY("Industry"),
    SAVED("Following")
}

data class NewsArticle(
    val id: String,
    val title: String,
    val summary: String,
    val url: String,
    val source: String,
    val category: NewsCategory,
    val publishedLabel: String,
    val publishedEpochMs: Long,
    val imageUrl: String? = null,
    val platform: SourcePlatform = SourcePlatform.WEB
)

data class FeedSource(
    val name: String,
    val url: String,
    val defaultCategory: NewsCategory,
    val platform: SourcePlatform = SourcePlatform.WEB
)
