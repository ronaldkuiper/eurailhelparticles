package nl.newlin.eurailhelparticles.feature.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HelpArticleViewModel : ViewModel() {
    private val repository = HelpArticleRepository()
    private val _articles = MutableStateFlow<List<HelpArticle>>(emptyList())
    val articles: StateFlow<List<HelpArticle>> = _articles.asStateFlow()

    fun loadArticles() {
        viewModelScope.launch {
            val result = repository.getArticles()
            if (result.isSuccess) {
                _articles.value = result.getOrDefault(emptyList()).map { article ->
                    HelpArticle(article.id, article.title, article.summary, article.lastUpdated)
                }
            }
        }
    }
}