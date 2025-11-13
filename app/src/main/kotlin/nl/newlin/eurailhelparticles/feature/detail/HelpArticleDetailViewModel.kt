package nl.newlin.eurailhelparticles.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import nl.newlin.eurailhelparticles.core.ui.navigation.MainRoutes

class HelpArticleDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val repository = HelpArticleDetailRepository()
    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val articleId: String = savedStateHandle.toRoute<MainRoutes.Detail>().articleId

    fun loadArticleDetail() {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            val result = repository.getArticleDetail(articleId)
            _uiState.value = if (result.isSuccess) {
                DetailUiState.Success(result.getOrThrow())
            } else {
                DetailUiState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }
}