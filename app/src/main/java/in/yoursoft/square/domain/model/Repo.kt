package `in`.yoursoft.square.domain.model

data class Repo(
    val id: Long,
    val name: String,
    val fullName: String,
    val description: String?,
    val stars: Int,
    val forks: Int,
    val openIssues: Int,
    val language: String?,
    val ownerAvatarUrl: String,
    val htmlUrl: String,
    val isFork: Boolean,
)
