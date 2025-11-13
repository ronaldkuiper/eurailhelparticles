package nl.newlin.eurailhelparticles.feature.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import nl.newlin.eurailhelparticles.core.ui.components.ErrorScreen
import nl.newlin.eurailhelparticles.core.ui.components.LoadingScreen
import nl.newlin.eurailhelparticles.core.utils.ConnectivityObserver
import nl.newlin.eurailhelparticles.core.utils.NetworkConnectivityObserver
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class ConnectivityConfig(
    val text: String,
    val backgroundColor: Color,
    val textColor: Color
    )

@Composable
fun connectivityUiConfig(): Map<ConnectivityObserver.Status, ConnectivityConfig> {
    val connectivityUiConfig = mapOf(
        ConnectivityObserver.Status.Available to ConnectivityConfig(
            "Connection available",
            Color.Transparent,
            MaterialTheme.colorScheme.primary
        ),
        ConnectivityObserver.Status.Unavailable to ConnectivityConfig(
            "Connection unavailable",
            MaterialTheme.colorScheme.error,
            MaterialTheme.colorScheme.onError
        ),
        ConnectivityObserver.Status.Losing to ConnectivityConfig(
            "Losing connection",
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.primary
        ),
        ConnectivityObserver.Status.Lost to ConnectivityConfig(
            "Connection available",
            MaterialTheme.colorScheme.error,
            MaterialTheme.colorScheme.onError
        ),
    )
    return connectivityUiConfig
}

@Composable
fun HelpArticleListScreen(onArticleClick: (HelpArticle) -> Unit) {
    val viewModel = viewModel<HelpArticleListViewModel>()
    val lifecycleOwner = LocalLifecycleOwner.current

    val uitState by viewModel.uiState.collectAsState()
    val onlineStatus = NetworkConnectivityObserver(LocalContext.current)
    val onlineState by onlineStatus.observe().collectAsState()

    // Refresh when app resumes (comes back to foreground)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadArticles()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(onlineState) {
        if (onlineState == ConnectivityObserver.Status.Available) {
            // this function checks if we have stale data and if refresh is needed
            viewModel.loadArticles()
        }
    }

    val connectivityUiConfig = connectivityUiConfig()

    Column {
        connectivityUiConfig.getOrDefault(onlineState, null)?.let { config ->
            Text(config.text, Modifier.fillMaxWidth().background(config.backgroundColor), color = config.textColor)
        }

        when(val state = uitState) {
            is ListUiState.Error -> ErrorScreen(state.message, retry = { viewModel.loadArticles() })
            ListUiState.Loading -> LoadingScreen()
            is ListUiState.Success -> ArticlesListWithFilter(state.articles, onArticleClick)
        }

    }
}

@Composable
fun ArticlesListWithFilter(articles: List<HelpArticle>, onArticleClick: (HelpArticle) -> Unit) {
    var filterText by remember { mutableStateOf("") }
    
    val filteredArticles = remember(articles, filterText) {
        if (filterText.isBlank()) {
            articles
        } else {
            articles.filter { article ->
                article.title.contains(filterText, ignoreCase = true) ||
                article.summery.contains(filterText, ignoreCase = true)
            }
        }
    }
    
    Column {
        OutlinedTextField(
            value = filterText,
            onValueChange = { filterText = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("Search articles...") },
            trailingIcon = {
                if (filterText.isNotEmpty()) {
                    IconButton(onClick = { filterText = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            }
        )
        
        ArticlesList(filteredArticles, onArticleClick)
    }
}

@Composable
fun ArticlesList(articles: List<HelpArticle>, onArticleClick: (HelpArticle) -> Unit) {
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