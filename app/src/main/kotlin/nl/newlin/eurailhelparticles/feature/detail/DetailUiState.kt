package nl.newlin.eurailhelparticles.feature.detail

sealed class DetailUiState {
    data object Loading : DetailUiState()
    data class Success(val contents: String) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}