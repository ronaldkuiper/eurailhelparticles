package nl.newlin.eurailhelparticles.feature.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import nl.newlin.eurailhelparticles.app.cache.AppCache
import nl.newlin.eurailhelparticles.cache.CacheResult

class HelpArticleViewModel : ViewModel() {
    private val repository = HelpArticleRepository()
    private val cache = AppCache.get()
    private val _articles = MutableStateFlow<List<HelpArticle>>(emptyList())
    val articles: StateFlow<List<HelpArticle>> = _articles.asStateFlow()

    fun loadArticles() {
        viewModelScope.launch {
            // First, check if we have stale cache data
            val cacheKey = "articles_list"
            val cacheTtl = 600_000L // 10 minutes
            
            when (val cached = cache.get<List<nl.newlin.eurailhelparticles.network.HelpArticleListResponse>>(cacheKey, cacheTtl)) {
                is CacheResult.Stale -> {
                    // Show stale data immediately
                    _articles.value = cached.data.map { article ->
                        HelpArticle(article.id, article.title, article.summary, article.lastUpdated)
                    }
                    // Then refresh in background
                    refreshArticles()
                    return@launch
                }
                else -> {
                    // For Hit or Miss, just load normally
                }
            }

            // Normal load (cache hit or miss)
            val result = repository.getArticles()
            if (result.isSuccess) {
                _articles.value = result.getOrDefault(emptyList()).map { article ->
                    HelpArticle(article.id, article.title, article.summary, article.lastUpdated)
                }
            }
        }
    }

    private fun refreshArticles() {
        viewModelScope.launch {
            val result = repository.refreshArticles()
            if (result.isSuccess) {
                _articles.value = result.getOrDefault(emptyList()).map { article ->
                    HelpArticle(article.id, article.title, article.summary, article.lastUpdated)
                }
            }
        }
    }
}