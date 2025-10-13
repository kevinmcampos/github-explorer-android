package dev.kevincampos.githubexplorer.domain.model

data class RepoSummary(
    val id: String,
    val name: String,
    val description: String?,
    val stars: Long,
    val forks: Long,
    val primaryLanguage: String?,
    val primaryLanguageColorHex: String?,
    val updatedAtIso: String,
    val ownerName: String,
    val ownerAvatar: String,
)
