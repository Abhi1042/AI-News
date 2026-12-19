# AI News Pulse v2.0 — Google News White Theme + X + Reddit + Thumbnails

A native **Kotlin + Jetpack Compose + Material 3** Android app modeled after **Google AI News** (crisp white theme, Google Blue accents, rounded right-side thumbnails on every story, offline bookmarking, and live RSS/Atom aggregation across Web, X/Twitter, and Reddit).

## Fastest Way to Get Your Installable `.apk` (No Local Setup)
1. Unzip this folder and push its contents to a new GitHub repository.
2. Open the **Actions** tab → select **Build Installable Android APK** (runs automatically on push or via **Run workflow**).
3. Download **`AINewsPulse-installable-apk`** (`app-debug.apk`), copy it to your Android phone, and tap to install (enable *Install unknown apps* if prompted).

## Included Sources (Verified Dec 2026)
- **Web & Official Labs:** Google AI Blog, OpenAI News, Google DeepMind, The Verge AI, TechCrunch AI, MIT Tech Review AI, The Guardian AI, MarkTechPost, Hugging Face Blog.
- **X / Twitter:** FxTwitter per-account RSS (`@OpenAI`, `@GoogleDeepMind`, `@AnthropicAI`, `@karpathy`) + Google News X/Twitter AI Buzz RSS.
- **Reddit:** Google News indexed RSS for `r/LocalLLaMA`, `r/MachineLearning`, `r/artificial`, `r/OpenAI`, and `r/singularity` (works reliably even after Reddit shut down native public RSS feeds on November 13, 2026).

## Thumbnails
- Uses **Coil 2.7.0** to load thumbnails from `<media:thumbnail>`, `<media:content>`, `<enclosure>`, and inline HTML `<img>` tags.
- Stories without a remote image show a crisp color-coded category/platform thumbnail badge (`X POST`, `REDDIT`, `SAFETY`, `MODELS`, `RESEARCH`) so every card stays visually balanced.
