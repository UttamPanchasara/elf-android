package `in`.yoursoft.square.data.remote.dto

import `in`.yoursoft.square.domain.model.Repo

internal fun RepoDto.toDomain(): Repo = Repo(
    id = id,
    name = name,
    fullName = fullName,
    description = description,
    stars = stars,
    forks = forks,
    openIssues = openIssues,
    language = language,
    ownerAvatarUrl = owner.avatarUrl,
    htmlUrl = htmlUrl,
    isFork = isFork,
)
