package `in`.yoursoft.square.presentation.repos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import `in`.yoursoft.square.R
import `in`.yoursoft.square.domain.model.Repo
import `in`.yoursoft.square.ui.theme.SquareTheme
import kotlinx.coroutines.flow.flowOf
import retrofit2.HttpException
import java.io.IOException

/**
 * Stateful entry point. Resolves the [ReposViewModel] from Hilt and collects the
 * paging flow. The rendering lives in the stateless [ReposContent] below, which
 * keeps the UI testable without a real VM.
 */
@Composable
fun ReposRoute(
    viewModel: ReposViewModel = hiltViewModel(),
) {
    val repos = viewModel.repos.collectAsLazyPagingItems()
    ReposContent(repos = repos)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReposContent(
    repos: LazyPagingItems<Repo>,
    modifier: Modifier = Modifier,
) {
    val refresh = repos.loadState.refresh

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.screen_title)) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                actions = {
                    if (repos.itemCount > 0) {
                        IconButton(onClick = { repos.refresh() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh),
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        when {
            refresh is LoadState.Loading && repos.itemCount == 0 ->
                LoadingState(padding)

            refresh is LoadState.Error && repos.itemCount == 0 ->
                ErrorState(
                    error = refresh.error.toRepoError(),
                    onRetry = { repos.retry() },
                    padding = padding,
                )

            else -> PagedList(
                repos = repos,
                isRefreshing = refresh is LoadState.Loading,
                onRefresh = { repos.refresh() },
                padding = padding,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PagedList(
    repos: LazyPagingItems<Repo>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    padding: PaddingValues,
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
    ) {
        if (repos.itemCount == 0) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.empty_list),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            return@PullToRefreshBox
        }

        LazyColumn(
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(
                count = repos.itemCount,
                key = repos.itemKey { it.id },
                contentType = repos.itemContentType { REPO_CONTENT_TYPE },
            ) { index ->
                val repo = repos[index]
                if (repo != null) {
                    RepoListItem(repo = repo)
                }
            }

            // Append footer: spinner while the next page loads, retry row on failure.
            when (val append = repos.loadState.append) {
                is LoadState.Loading -> item(contentType = FOOTER_LOADING_TYPE) {
                    LoadingFooter()
                }
                is LoadState.Error -> item(contentType = FOOTER_ERROR_TYPE) {
                    AppendErrorFooter(
                        error = append.error.toRepoError(),
                        onRetry = { repos.retry() },
                    )
                }
                is LoadState.NotLoading -> Unit
            }
        }
    }
}

@Composable
private fun LoadingState(padding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorState(
    error: RepoError,
    onRetry: () -> Unit,
    padding: PaddingValues,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
            Text(
                text = error.displayMessage(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedButton(onClick = onRetry) {
                Text(stringResource(R.string.action_retry))
            }
        }
    }
}

@Composable
private fun LoadingFooter() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(4.dp))
    }
}

@Composable
private fun AppendErrorFooter(
    error: RepoError,
    onRetry: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Text(
            text = error.displayMessage(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(onClick = onRetry) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun RepoError.displayMessage(): String = when (this) {
    RepoError.Network -> stringResource(R.string.error_network)
    is RepoError.Http -> stringResource(R.string.error_http, code)
    RepoError.Unknown -> stringResource(R.string.error_generic)
}

private fun Throwable.toRepoError(): RepoError = when (this) {
    is IOException -> RepoError.Network
    is HttpException -> RepoError.Http(code())
    else -> RepoError.Unknown
}

private const val REPO_CONTENT_TYPE = "repo"
private const val FOOTER_LOADING_TYPE = "footer_loading"
private const val FOOTER_ERROR_TYPE = "footer_error"

// ---- Previews ----------------------------------------------------------------

private val sampleRepos = listOf(
    Repo(
        id = 1,
        name = "retrofit",
        fullName = "square/retrofit",
        description = "A type-safe HTTP client for Android and the JVM",
        stars = 43000,
        forks = 7500,
        openIssues = 200,
        language = "Kotlin",
        ownerAvatarUrl = "",
        htmlUrl = "",
        isFork = false,
    ),
    Repo(
        id = 2,
        name = "okhttp",
        fullName = "square/okhttp",
        description = "An HTTP+HTTP/2 client for Android and Java applications",
        stars = 45500,
        forks = 9000,
        openIssues = 150,
        language = "Kotlin",
        ownerAvatarUrl = "",
        htmlUrl = "",
        isFork = false,
    ),
)

@Preview(showBackground = true, name = "Content")
@Composable
private fun ReposContentPreview() {
    SquareTheme {
        val items = flowOf(PagingData.from(sampleRepos)).collectAsLazyPagingItems()
        ReposContent(repos = items)
    }
}
