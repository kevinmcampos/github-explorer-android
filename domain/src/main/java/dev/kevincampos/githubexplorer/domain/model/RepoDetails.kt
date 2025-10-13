package dev.kevincampos.githubexplorer.domain.model

data class RepoDetails(
    val id: String,
    val name: String,
    val description: String?,
    val stars: Long,
    val forks: Long,
    val issues: Long,
    val primaryLanguage: String?,
    val primaryLanguageColorHex: String?,
    val updatedAtIso: String,
    val ownerName: String,
    val ownerAvatarUrl: String,
    val url: String,
    val contributorsCount: Long,
    val contributors: List<Contributor> = emptyList(),
    val commits: List<Commit> = emptyList(),
)

data class Contributor(val name: String, val avatarUrl: String)

data class Commit(
    val title: String,
    val author: String,
    val avatarUrl: String?,
    val date: String,
    val commitUrl: String,
)
