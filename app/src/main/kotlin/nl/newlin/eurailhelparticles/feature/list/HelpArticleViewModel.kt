package nl.newlin.eurailhelparticles.feature.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nl.newlin.eurailhelparticles.app.cache.AppCache
import nl.newlin.eurailhelparticles.cache.CacheResult

class HelpArticleListViewModel() : ViewModel() {
    private val repository = HelpArticleRepository()
    private val cache = AppCache.get()

    private val _uiState = MutableStateFlow<ListUiState>(ListUiState.Loading)
    val uiState: StateFlow<ListUiState> = _uiState.asStateFlow()

    fun loadArticles() {
        viewModelScope.launch {

            // First, check if we have stale cache data
            val cacheKey = "articles_list"
            val cacheTtl = 600_000L // 10 minutes

            val cached = cache.get<List<nl.newlin.eurailhelparticles.network.HelpArticleListResponse>>(cacheKey, cacheTtl)
            when (cached) {
                is CacheResult.Stale -> {
                    // Show stale data immediately
                    _uiState.update {
                        ListUiState.Success(cached.data.map { article ->
                            HelpArticle(
                                article.id,
                                article.title,
                                article.summary,
                                article.lastUpdated
                            )
                        })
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
                _uiState.update {
                    ListUiState.Success(result.getOrDefault(emptyList()).map { article ->
                        HelpArticle(article.id, article.title, article.summary, article.lastUpdated)
                    })
                }
            } else if (result.isFailure && cached is CacheResult.Miss) {
                _uiState.update { ListUiState.Error(result.exceptionOrNull()?.message ?: "Unknown error") }
            }
        }
    }

    private fun refreshArticles() {
        viewModelScope.launch {
            val result = repository.refreshArticles()
            if (result.isSuccess) {
                _uiState.update {
                    ListUiState.Success(result.getOrDefault(emptyList()).map { article ->
                        HelpArticle(article.id, article.title, article.summary, article.lastUpdated)
                    })
                }
            }
        }
    }
}