package `in`.yoursoft.square.data.remote.api

import `in`.yoursoft.square.data.remote.dto.RepoDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GithubApi {

    /**
     * GitHub paginates org-repo listings via `page` (1-indexed) and `per_page` (max 100).
     * Returns an empty list once the caller walks past the last page — that's how the
     * PagingSource knows it has hit the end.
     */
    @GET("orgs/{org}/repos")
    suspend fun getOrganizationRepos(
        @Path("org") org: String,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
        @Query("sort") sort: String = "updated",
    ): List<RepoDto>
}
