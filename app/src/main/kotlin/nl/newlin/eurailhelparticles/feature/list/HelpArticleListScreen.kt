package nl.newlin.eurailhelparticles.feature.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HelpArticleListScreen(onArticleClick: (HelpArticle) -> Unit) {
    val viewModel = viewModel<HelpArticleViewModel>()
    LaunchedEffect(viewModel) {
        viewModel.loadArticles()
    }
    val articles by viewModel.articles.collectAsState()

    LazyColumn {
        items(articles) { article ->
            HelpArticleListItem(
                title = article.title,
                summery = article.summery,
                timestamp = article.lastUpdated,
                modifier = Modifier.clickable {
                    onArticleClick(article)
                }
            )
        }
    }
}

@Composable
@Preview
fun HelpArticleListItemPreview() {
    HelpArticleListItem(
        "Test", "Summery", 1336
    )
}

@Composable
fun HelpArticleListItem(title: String,
                        summery: String,
                        timestamp: Long,
                        modifier: Modifier = Modifier) {
    Card(modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp)) {
        Text(title, fontWeight = FontWeight.Bold)
        Text(summery)
        Text("last updated " + formatTimestamp(timestamp), Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
fun formatTimestamp(epochMillis: Long): String {
    val zoned = remember(epochMillis) {
        Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
    }
    return DateTimeFormatter.ofPattern("dd MMM yyyy")
        .format(zoned)
}