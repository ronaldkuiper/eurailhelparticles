package nl.newlin.eurailhelparticles.feature.list

sealed class ListUiState {
    data object Loading : ListUiState()
    data class Success(val articles: List<HelpArticle>) : ListUiState()
    data class Error(val message: String) : ListUiState()
}