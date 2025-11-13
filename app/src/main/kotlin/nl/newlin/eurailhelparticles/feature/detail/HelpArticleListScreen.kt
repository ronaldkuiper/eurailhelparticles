package nl.newlin.eurailhelparticles.feature.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

data class HelpArticle(val id: String, val title: String, val details: String)

@Composable
fun HelpArticleListScreen(onArticleClick: (HelpArticle) -> Unit) {
    val testItems = listOf(
        HelpArticle("1", "Article 1", ""),
        HelpArticle("2","Article 2", ""),
        HelpArticle("3", "Article 3", "Details 3"),
    )
    LazyColumn {
        items(testItems) { article ->
            HelpArticleListItem(article.title, Modifier.clickable {
                onArticleClick(article)
            })
        }

    }
}

@Composable
fun HelpArticleListItem(title: String, modifier: Modifier = Modifier) {
    Text(title, modifier)
}