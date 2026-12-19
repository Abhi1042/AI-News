package com.ainewspulse.app.data

import com.ainewspulse.app.model.NewsArticle
import com.ainewspulse.app.model.NewsCategory
import com.ainewspulse.app.model.SourcePlatform

object SeedNews {
    val initialArticles: List<NewsArticle> = listOf(
        NewsArticle(
            id = "seed-1",
            title = "Leading Google AI researcher resigns, warning of 'AI Chernobyl' and calling for slowdown",
            summary = "Researcher departs to join AI risk-evaluation firm METR, warning about autonomous AI agents and urging stronger third-party oversight.",
            url = "https://www.theguardian.com/technology/2026/dec/18/google-ai-researcher-resigns-slowdown",
            source = "The Guardian",
            category = NewsCategory.SAFETY,
            publishedLabel = "Dec 18, 2026",
            publishedEpochMs = 1766016000000L,
            imageUrl = "https://i.guim.co.uk/img/media/fdf5bbe4cc6fe819c0f9b399a501a2411cc3c174/238_0_3781_3024/master/3781.jpg?width=465&dpr=1&s=none&crop=none",
            platform = SourcePlatform.WEB
        ),
        NewsArticle(
            id = "seed-2",
            title = "SK Hynix outlines integrated AI memory platform at IEDM 2026",
            summary = "Keynote covers HBM design challenges, 176-layer ferroelectric NAND, and vertical-gate capacitor-less DRAM for frontier AI clusters.",
            url = "https://solutionsreview.com/ai-news-for-the-week-of-december-18-updates-from-denodo-gartner-the-linux-foundation-more/",
            source = "Solutions Review",
            category = NewsCategory.INDUSTRY,
            publishedLabel = "Dec 18, 2026",
            publishedEpochMs = 1766012400000L,
            imageUrl = "https://solutionsreview.com/wp-content/uploads/2026/12/Artificial-Intelligence-2026-12-18.jpg",
            platform = SourcePlatform.WEB
        ),
        NewsArticle(
            id = "seed-3",
            title = "Google's 2026 Year in Review: Research breakthroughs for the agentic era",
            summary = "Highlights include Gemma 4 open models under Apache 2.0, EmbeddingGemma 2, Project Suncatcher TPU satellite milestones, and Empirical Research Assistance (ERA).",
            url = "https://blog.google/innovation-and-ai/technology/ai/2026-google-year-in-review/",
            source = "Google AI Blog",
            category = NewsCategory.RESEARCH,
            publishedLabel = "Dec 18, 2026",
            publishedEpochMs = 1766008800000L,
            imageUrl = null,
            platform = SourcePlatform.WEB
        ),
        NewsArticle(
            id = "seed-4",
            title = "Inkling 2 Small (594B-A17B) announcement & local quantization discussions trend on r/LocalLLaMA",
            summary = "Community highlights open-weight announcements, Foundry Local agentic coding, and end-to-end desktop quantization workflows for GGUF, MLX, and ONNX.",
            url = "https://www.reddit.com/r/LocalLLaMA/",
            source = "Reddit • r/LocalLLaMA",
            category = NewsCategory.REDDIT,
            publishedLabel = "Dec 19, 2026",
            publishedEpochMs = 1766019600000L,
            imageUrl = null,
            platform = SourcePlatform.REDDIT
        ),
        NewsArticle(
            id = "seed-5",
            title = "Live duplex AI wave sparks discussion on X across OpenAI, Google, and Thinking Machines",
            summary = "Researchers and developers on X compare three real-time live interaction models released within three days alongside latency benchmarks.",
            url = "https://latent.space/p/ainews-gpt-live-1-2/",
            source = "X / Twitter AI Buzz",
            category = NewsCategory.TWITTER,
            publishedLabel = "Dec 19, 2026",
            publishedEpochMs = 1766018000000L,
            imageUrl = null,
            platform = SourcePlatform.TWITTER
        ),
        NewsArticle(
            id = "seed-6",
            title = "December 2026 model wave: Gemini Decision 2, Nemotron 3.5 Decision 8B & DeepSeek-V4.1-Flash",
            summary = "Overview of 28 major December releases spanning multimodal LLMs, routing/decision models, and full-duplex voice agents.",
            url = "https://beevr.ai/blog/ai-model-releases-december-2026",
            source = "BeevR Tracker",
            category = NewsCategory.MODELS,
            publishedLabel = "Dec 15, 2026",
            publishedEpochMs = 1765756800000L,
            imageUrl = null,
            platform = SourcePlatform.WEB
        ),
        NewsArticle(
            id = "seed-7",
            title = "Four states sue OpenAI and Anthropic over AI risks to healthcare and utilities",
            summary = "Attorneys general seek an expedited preliminary injunction and stronger external safety evaluations for frontier deployments.",
            url = "https://www.beckershospitalreview.com/healthcare-information-technology/ai/4-states-sue-openai-anthropic-over-ai-risks-to-healthcare-utilities/",
            source = "Becker's Health IT",
            category = NewsCategory.SAFETY,
            publishedLabel = "Dec 18, 2026",
            publishedEpochMs = 1766005000000L,
            imageUrl = null,
            platform = SourcePlatform.WEB
        ),
        NewsArticle(
            id = "seed-8",
            title = "Microsoft's Brad Smith calls for mandatory government evaluations for frontier AI",
            summary = "Five-step proposal urging legal limits on dangerous capabilities, cloud customer vetting, incident resilience, and international coordination.",
            url = "https://blogs.microsoft.com/blog/2026/12/08/ai-safety-cant-wait/",
            source = "Microsoft Blog",
            category = NewsCategory.SAFETY,
            publishedLabel = "Dec 8, 2026",
            publishedEpochMs = 1765152000000L,
            imageUrl = null,
            platform = SourcePlatform.WEB
        )
    )
}
