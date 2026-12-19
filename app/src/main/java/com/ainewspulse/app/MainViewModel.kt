package com.ainewspulse.app

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ainewspulse.app.data.NewsRepository
import com.ainewspulse.app.data.SeedNews
import com.ainewspulse.app.model.NewsArticle
import com.ainewspulse.app.model.NewsCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewsUiState(
    val articles: List<NewsArticle> = SeedNews.initialArticles,
    val selectedCategory: NewsCategory = NewsCategory.ALL,
    val searchQuery: String = "",
    val savedIds: Set<String> = emptySet(),
    val isRefreshing: Boolean = false,
    val statusMessage: String = "Showing latest snapshot • Tap refresh for live feeds"
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NewsRepository()
    private val prefs = application.getSharedPreferences("ai_news_pulse_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        NewsUiState(savedIds = prefs.getStringSet("saved_ids", emptySet())?.toSet() ?: emptySet())
    )
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, statusMessage = "Fetching live AI feeds...") }
            val (liveArticles, failedCount) = repository.fetchAllFeeds()
            _uiState.update { state ->
                if (liveArticles.isNotEmpty()) {
                    val note = if (failedCount > 0) {
                        "Updated ${liveArticles.size} stories ($failedCount feed unavailable)"
                    } else {
                        "Live • ${liveArticles.size} AI stories loaded"
                    }
                    state.copy(articles = liveArticles, isRefreshing = false, statusMessage = note)
                } else {
                    state.copy(
                        isRefreshing = false,
                        statusMessage = "Offline mode • Showing saved December 2026 highlights"
                    )
                }
            }
        }
    }

    fun selectCategory(category: NewsCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleSaved(articleId: String) {
        _uiState.update { state ->
            val updated = state.savedIds.toMutableSet()
            if (!updated.add(articleId)) updated.remove(articleId)
            prefs.edit().putStringSet("saved_ids", updated).apply()
            state.copy(savedIds = updated)
        }
    }
}
