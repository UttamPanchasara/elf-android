package `in`.yoursoft.square.domain.repository

import androidx.paging.PagingData
import `in`.yoursoft.square.domain.model.Repo
import kotlinx.coroutines.flow.Flow

interface RepoRepository {

    /**
     * Returns a cold [Flow] of [PagingData] that the ViewModel should pipe through
     * `cachedIn(viewModelScope)` before collecting. Each collection starts fresh
     * unless wrapped.
     */
    fun getOrganizationReposPaged(org: String): Flow<PagingData<Repo>>
}
