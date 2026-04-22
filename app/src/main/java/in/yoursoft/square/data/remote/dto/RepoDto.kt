package `in`.yoursoft.square.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RepoDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "full_name") val fullName: String,
    @Json(name = "description") val description: String?,
    @Json(name = "stargazers_count") val stars: Int = 0,
    @Json(name = "forks_count") val forks: Int = 0,
    @Json(name = "open_issues_count") val openIssues: Int = 0,
    @Json(name = "language") val language: String?,
    @Json(name = "owner") val owner: OwnerDto,
    @Json(name = "html_url") val htmlUrl: String,
    @Json(name = "fork") val isFork: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class OwnerDto(
    @Json(name = "login") val login: String,
    @Json(name = "avatar_url") val avatarUrl: String,
)
