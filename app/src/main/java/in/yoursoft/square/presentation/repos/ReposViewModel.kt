package `in`.yoursoft.square.presentation.repos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import `in`.yoursoft.square.domain.model.Repo
import `in`.yoursoft.square.domain.repository.RepoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class ReposViewModel @Inject constructor(
    repository: RepoRepository,
) : ViewModel() {

    /**
     * Paged stream of repos. `cachedIn(viewModelScope)` keeps the fetched pages
     * alive across configuration changes, so rotating the device does not trigger
     * a re-fetch of everything the user already scrolled past.
     */
    val repos: Flow<PagingData<Repo>> =
        repository.getOrganizationReposPaged(ORG).cachedIn(viewModelScope)

    companion object {
        const val ORG = "square"
    }
}
