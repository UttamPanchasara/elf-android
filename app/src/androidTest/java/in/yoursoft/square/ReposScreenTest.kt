package `in`.yoursoft.square

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import `in`.yoursoft.square.domain.model.Repo
import `in`.yoursoft.square.presentation.repos.ReposContent
import `in`.yoursoft.square.ui.theme.SquareTheme
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test

/**
 * UI smoke test for the stateless [ReposContent]. Feeds a fake `PagingData` flow
 * so the composable renders without Hilt, a ViewModel, or a real network.
 */
class ReposScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun rendersRepoNameAndDescription_fromPagingData() {
        val repo = Repo(
            id = 1,
            name = "retrofit",
            fullName = "square/retrofit",
            description = "A type-safe HTTP client for Android and the JVM",
            stars = 43000,
            forks = 7500,
            openIssues = 100,
            language = "Kotlin",
            ownerAvatarUrl = "",
            htmlUrl = "",
            isFork = false,
        )

        composeRule.setContent {
            SquareTheme {
                val items = flowOf(PagingData.from(listOf(repo))).collectAsLazyPagingItems()
                ReposContent(repos = items)
            }
        }

        composeRule.onNodeWithText("retrofit").assertIsDisplayed()
        composeRule.onNodeWithText(
            "A type-safe HTTP client for Android and the JVM",
        ).assertIsDisplayed()
    }
}
