package `in`.yoursoft.square.presentation.repos

/**
 * UI-side classification of a throwable surfaced by Paging's `LoadState.Error`.
 * Kept in the presentation layer so the repository's contract stays about data,
 * not user-visible error copy.
 */
sealed interface RepoError {
    data object Network : RepoError
    data class Http(val code: Int) : RepoError
    data object Unknown : RepoError
}
