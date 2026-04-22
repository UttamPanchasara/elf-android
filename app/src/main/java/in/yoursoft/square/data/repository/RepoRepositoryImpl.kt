package `in`.yoursoft.square.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import `in`.yoursoft.square.data.paging.SquareReposPagingSource
import `in`.yoursoft.square.data.remote.api.GithubApi
import `in`.yoursoft.square.domain.model.Repo
import `in`.yoursoft.square.domain.repository.RepoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RepoRepositoryImpl @Inject constructor(
    private val api: GithubApi,
) : RepoRepository {

    override fun getOrganizationReposPaged(org: String): Flow<PagingData<Repo>> =
        Pager(
            config = PagingConfig(
                pageSize = PAGE_SIZE,
                initialLoadSize = PAGE_SIZE,
                enablePlaceholders = false,
            ),
            pagingSourceFactory = { SquareReposPagingSource(api, org) },
        ).flow

    companion object {
        const val PAGE_SIZE = 20
    }
}
