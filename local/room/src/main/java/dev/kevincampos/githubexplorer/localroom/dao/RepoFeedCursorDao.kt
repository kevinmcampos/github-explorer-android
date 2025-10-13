package dev.kevincampos.githubexplorer.localroom.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.kevincampos.githubexplorer.localroom.entity.RepoFeedCursorEntity

@Dao
interface RepoFeedCursorDao {
    @Query("SELECT * FROM repo_feed_cursors WHERE feedKey = :feedKey")
    suspend fun getCursor(feedKey: String): RepoFeedCursorEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(cursor: RepoFeedCursorEntity)

    @Query("DELETE FROM repo_feed_cursors WHERE feedKey = :feedKey")
    suspend fun clear(feedKey: String)
}
