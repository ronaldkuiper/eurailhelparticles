package nl.newlin.eurailhelparticles

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import nl.newlin.eurailhelparticles.feature.list.ArticlesList
import nl.newlin.eurailhelparticles.feature.list.ArticlesListWithFilter
import nl.newlin.eurailhelparticles.feature.list.HelpArticle
import org.junit.Rule
import org.junit.Test

class HelpArticleListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun articlesList_displaysArticles() {
        val testArticles = listOf(
            HelpArticle(
                id = "1",
                title = "Test Article 1",
                summery = "This is a test summary",
                lastUpdated = 1699876543000L
            ),
            HelpArticle(
                id = "2",
                title = "Test Article 2",
                summery = "Another test summary",
                lastUpdated = 1699876543000L
            )
        )

        composeTestRule.setContent {
            ArticlesList(
                articles = testArticles,
                onArticleClick = {}
            )
        }

        composeTestRule.onNodeWithText("Test Article 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Test Article 2").assertIsDisplayed()
        composeTestRule.onNodeWithText("This is a test summary").assertIsDisplayed()
    }

    @Test
    fun articlesList_clickTriggersCallback() {
        val testArticles = listOf(
            HelpArticle(
                id = "1",
                title = "Clickable Article",
                summery = "Click me",
                lastUpdated = 1699876543000L
            )
        )

        var clickedArticle: HelpArticle? = null

        composeTestRule.setContent {
            ArticlesList(
                articles = testArticles,
                onArticleClick = { article ->
                    clickedArticle = article
                }
            )
        }

        composeTestRule.onNodeWithText("Clickable Article").performClick()

        assert(clickedArticle?.id == "1")
        assert(clickedArticle?.title == "Clickable Article")
    }

    @Test
    fun articlesList_emptyList_displaysNothing() {
        composeTestRule.setContent {
            ArticlesList(
                articles = emptyList(),
                onArticleClick = {}
            )
        }

        composeTestRule.onNodeWithText("Test Article").assertDoesNotExist()
    }
}
