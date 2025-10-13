package dev.kevincampos.githubexplorer.domain.model

data class RepoPageInfo(
    val items: List<RepoSummary>,
    val hasNextPage: Boolean,
    val endCursor: String?,
)
