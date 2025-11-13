package nl.newlin.eurailhelparticles.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import nl.newlin.eurailhelparticles.app.cache.AppCache
import nl.newlin.eurailhelparticles.cache.CacheResult
import nl.newlin.eurailhelparticles.core.ui.navigation.MainRoutes

class HelpArticleDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val repository = HelpArticleDetailRepository()
    private val cache = AppCache.get()
    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val articleId: String = savedStateHandle.toRoute<MainRoutes.Detail>().articleId

    fun loadArticleDetail() {
        viewModelScope.launch {
            val cacheKey = "article_detail_$articleId"
            val cacheTtl = 3600_000L // 1 hour
            
            // Check if we have stale cache data
            when (val cached = cache.get<String>(cacheKey, cacheTtl)) {
                is CacheResult.Stale -> {
                    // Show stale data immediately
                    _uiState.value = DetailUiState.Success(cached.data)
                    // Then refresh in background
                    refreshArticleDetail()
                    return@launch
                }
                else -> {
                    // For Hit or Miss, show loading and load normally
                    _uiState.value = DetailUiState.Loading
                }
            }

            // Normal load (cache hit or miss)
            val result = repository.getArticleDetail(articleId)
            _uiState.value = if (result.isSuccess) {
                DetailUiState.Success(result.getOrThrow())
            } else {
                DetailUiState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    private fun refreshArticleDetail() {
        viewModelScope.launch {
            val result = repository.refreshArticleDetail(articleId)
            if (result.isSuccess) {
                _uiState.value = DetailUiState.Success(result.getOrThrow())
            }
            // If refresh fails, keep showing the stale data
        }
    }
}