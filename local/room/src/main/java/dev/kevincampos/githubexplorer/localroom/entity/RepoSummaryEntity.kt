package dev.kevincampos.githubexplorer.localroom.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "repo_summaries")
data class RepoSummaryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String?,
    val primaryLanguage: String?,
    val primaryLanguageColorHex: String?,
    val stars: Long,
    val forks: Long,
    val updatedAtIso: String,
    val ownerName: String,
    val ownerAvatar: String,
)
