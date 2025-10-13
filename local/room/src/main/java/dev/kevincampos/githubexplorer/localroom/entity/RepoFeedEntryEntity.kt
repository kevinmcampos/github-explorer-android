package dev.kevincampos.githubexplorer.localroom.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "repo_feed_entries",
    primaryKeys = ["feedKey", "repoId"],
    indices = [Index("rank")],
)
data class RepoFeedEntryEntity(
    val feedKey: String,
    val repoId: String,
    val rank: Long,
)
