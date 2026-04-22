package `in`.yoursoft.square.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import `in`.yoursoft.square.data.remote.api.GithubApi
import `in`.yoursoft.square.data.remote.dto.toDomain
import `in`.yoursoft.square.domain.model.Repo
import retrofit2.HttpException
import java.io.IOException

/**
 * Page-based [PagingSource] for GitHub's `/orgs/{org}/repos` endpoint.
 *
 * GitHub pages are 1-indexed. A response smaller than [LoadParams.loadSize] or empty
 * means we've walked past the last page — we signal end-of-list by returning `nextKey = null`.
 *
 * The initial load uses `params.loadSize == initialLoadSize` (set to [PAGE_SIZE] in the
 * [PagingConfig][androidx.paging.PagingConfig]); subsequent appends use `pageSize`.
 */
class SquareReposPagingSource(
    private val api: GithubApi,
    private val org: String,
) : PagingSource<Int, Repo>() {

    override fun getRefreshKey(state: PagingState<Int, Repo>): Int? =
        state.anchorPosition?.let { anchor ->
            val closest = state.closestPageToPosition(anchor) ?: return null
            closest.prevKey?.plus(1) ?: closest.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Repo> {
        val page = params.key ?: STARTING_PAGE
        return try {
            val dtos = api.getOrganizationRepos(
                org = org,
                page = page,
                perPage = params.loadSize,
            )
            LoadResult.Page(
                data = dtos.map { it.toDomain() },
                prevKey = if (page == STARTING_PAGE) null else page - 1,
                nextKey = if (dtos.size < params.loadSize) null else page + 1,
            )
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
    }

    companion object {
        const val STARTING_PAGE = 1
    }
}
