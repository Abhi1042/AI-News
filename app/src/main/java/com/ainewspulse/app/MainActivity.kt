package com.ainewspulse.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.ainewspulse.app.model.NewsArticle
import com.ainewspulse.app.model.NewsCategory
import com.ainewspulse.app.model.SourcePlatform
import com.ainewspulse.app.ui.theme.AINewsPulseTheme
import com.ainewspulse.app.ui.theme.GoogleBlue
import com.ainewspulse.app.ui.theme.GoogleBlueContainer
import com.ainewspulse.app.ui.theme.GoogleBlueInk
import com.ainewspulse.app.ui.theme.GoogleDivider
import com.ainewspulse.app.ui.theme.GoogleGreen
import com.ainewspulse.app.ui.theme.GoogleInk
import com.ainewspulse.app.ui.theme.GoogleMutedInk
import com.ainewspulse.app.ui.theme.GoogleRed
import com.ainewspulse.app.ui.theme.GoogleSurfaceAlt
import com.ainewspulse.app.ui.theme.GoogleYellow
import com.ainewspulse.app.ui.theme.RedditOrange
import com.ainewspulse.app.ui.theme.XBlack

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AINewsPulseTheme {
                NewsHomeScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsHomeScreen(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val filtered = state.articles.filter { article ->
        val matchesCategory = when (state.selectedCategory) {
            NewsCategory.ALL -> true
            NewsCategory.SAVED -> state.savedIds.contains(article.id)
            NewsCategory.TWITTER -> article.platform == SourcePlatform.TWITTER || article.category == NewsCategory.TWITTER
            NewsCategory.REDDIT -> article.platform == SourcePlatform.REDDIT || article.category == NewsCategory.REDDIT
            else -> article.category == state.selectedCategory
        }
        val q = state.searchQuery.trim()
        val matchesSearch = q.isEmpty() ||
            article.title.contains(q, ignoreCase = true) ||
            article.summary.contains(q, ignoreCase = true) ||
            article.source.contains(q, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Column(modifier = Modifier.background(Color.White)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = GoogleInk
                    ),
                    title = {
                        Column {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = GoogleBlue, fontWeight = FontWeight.Bold)) { append("A") }
                                    withStyle(SpanStyle(color = GoogleRed, fontWeight = FontWeight.Bold)) { append("I") }
                                    withStyle(SpanStyle(color = GoogleYellow, fontWeight = FontWeight.Bold)) { append(" ") }
                                    withStyle(SpanStyle(color = GoogleGreen, fontWeight = FontWeight.SemiBold)) { append("News") }
                                    withStyle(SpanStyle(color = GoogleMutedInk, fontWeight = FontWeight.Normal)) { append(" Pulse") }
                                },
                                fontSize = 21.sp
                            )
                            Text(
                                text = state.statusMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoogleMutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.refresh() }, enabled = !state.isRefreshing) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Refresh AI feeds",
                                tint = GoogleMutedInk
                            )
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
        ) {
            if (state.isRefreshing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = GoogleBlue,
                    trackColor = GoogleBlueContainer
                )
            }

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::updateSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = GoogleSurfaceAlt,
                    unfocusedContainerColor = GoogleSurfaceAlt,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = GoogleInk,
                    unfocusedTextColor = GoogleInk
                ),
                placeholder = {
                    Text("Search AI, X, Reddit, models...", color = GoogleMutedInk)
                },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = GoogleMutedInk)
                },
                singleLine = true
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(NewsCategory.entries) { category ->
                    val selected = state.selectedCategory == category
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.selectCategory(category) },
                        label = {
                            Text(
                                category.label,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            labelColor = GoogleMutedInk,
                            selectedContainerColor = GoogleBlueContainer,
                            selectedLabelColor = GoogleBlueInk
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GoogleDivider,
                            selectedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            HorizontalDivider(color = GoogleDivider, thickness = 0.75.dp)

            if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (state.selectedCategory == NewsCategory.SAVED)
                            "No saved stories yet."
                        else
                            "No stories match your filter.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = GoogleMutedInk
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filtered, key = { it.id }) { article ->
                        GoogleNewsStyleRow(
                            article = article,
                            isSaved = state.savedIds.contains(article.id),
                            onToggleSave = { viewModel.toggleSaved(article.id) },
                            onOpen = {
                                val customTabs = CustomTabsIntent.Builder().build()
                                customTabs.launchUrl(context, Uri.parse(article.url))
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = GoogleDivider,
                            thickness = 0.75.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoogleNewsStyleRow(
    article: NewsArticle,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onOpen: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlatformDot(platform = article.platform)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = article.source,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = GoogleInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    ),
                    fontWeight = FontWeight.Medium,
                    color = GoogleInk,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            ArticleThumbnail(
                imageUrl = article.imageUrl,
                platform = article.platform,
                category = article.category,
                contentDescription = article.title
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = article.publishedLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = GoogleMutedInk
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = when (article.platform) {
                        SourcePlatform.TWITTER -> Color(0xFFF1F3F4)
                        SourcePlatform.REDDIT -> Color(0xFFFFF0EB)
                        SourcePlatform.WEB -> GoogleBlueContainer
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = article.category.label,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = when (article.platform) {
                            SourcePlatform.TWITTER -> XBlack
                            SourcePlatform.REDDIT -> RedditOrange
                            SourcePlatform.WEB -> GoogleBlueInk
                        }
                    )
                }
            }

            IconButton(
                onClick = onToggleSave,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isSaved) "Remove bookmark" else "Bookmark story",
                    tint = if (isSaved) GoogleBlue else GoogleMutedInk,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PlatformDot(platform: SourcePlatform) {
    val (bg, label) = when (platform) {
        SourcePlatform.TWITTER -> XBlack to "𝕏"
        SourcePlatform.REDDIT -> RedditOrange to "r/"
        SourcePlatform.WEB -> GoogleBlue to "AI"
    }
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ArticleThumbnail(
    imageUrl: String?,
    platform: SourcePlatform,
    category: NewsCategory,
    contentDescription: String
) {
    val shape = RoundedCornerShape(12.dp)
    if (!imageUrl.isNullOrBlank()) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(88.dp)
                .clip(shape)
                .background(GoogleSurfaceAlt),
            loading = { ThumbnailFallback(platform, category) },
            error = { ThumbnailFallback(platform, category) }
        )
    } else {
        ThumbnailFallback(platform, category)
    }
}

@Composable
private fun ThumbnailFallback(platform: SourcePlatform, category: NewsCategory) {
    val gradient = when (platform) {
        SourcePlatform.TWITTER -> listOf(Color(0xFF1F2937), Color(0xFF000000))
        SourcePlatform.REDDIT -> listOf(Color(0xFFFF6A33), Color(0xFFFF4500))
        SourcePlatform.WEB -> when (category) {
            NewsCategory.SAFETY -> listOf(Color(0xFF1A73E8), Color(0xFF174EA6))
            NewsCategory.MODELS -> listOf(Color(0xFF6366F1), Color(0xFF4338CA))
            NewsCategory.RESEARCH -> listOf(Color(0xFF0F9D58), Color(0xFF0B8043))
            else -> listOf(Color(0xFF4285F4), Color(0xFF1967D2))
        }
    }
    Box(
        modifier = Modifier
            .size(88.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(gradient)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (platform == SourcePlatform.REDDIT) Icons.Default.Forum else Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = when (platform) {
                    SourcePlatform.TWITTER -> "X POST"
                    SourcePlatform.REDDIT -> "REDDIT"
                    SourcePlatform.WEB -> category.label.take(8).uppercase()
                },
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
