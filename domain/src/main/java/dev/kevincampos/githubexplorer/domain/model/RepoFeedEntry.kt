package dev.kevincampos.githubexplorer.domain.model

data class RepoFeedEntry(
    val feedKey: FeedKey,
    val repoId: String,
    val rank: Long,
)
