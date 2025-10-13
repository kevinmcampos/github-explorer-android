package dev.kevincampos.githubexplorer.localroom.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "repo_feed_cursors")
data class RepoFeedCursorEntity(
    @PrimaryKey val feedKey: String,
    val endCursor: String?,
)
