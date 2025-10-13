package dev.kevincampos.githubexplorer.localroom.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.localroom.entity.RepoFeedEntryEntity
import dev.kevincampos.githubexplorer.localroom.entity.RepoSummaryEntity

@Dao
interface RepoSummaryDao {
    @Query(
        """
        SELECT r.*
        FROM repo_feed_entries f
        JOIN repo_summaries r ON r.id = f.repoId
        WHERE f.feedKey = :feedKey
        ORDER BY f.rank ASC
    """,
    )
    fun pagingSource(feedKey: String): PagingSource<Int, RepoSummary>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRepos(repos: List<RepoSummaryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFeed(entries: List<RepoFeedEntryEntity>)

    @Query("SELECT COUNT(*) FROM repo_feed_entries WHERE feedKey = :feedKey")
    suspend fun countInFeed(feedKey: String): Long

    @Query("DELETE FROM repo_feed_entries WHERE feedKey = :feedKey")
    suspend fun clearFeed(feedKey: String)

    @Query("SELECT * FROM repo_summaries WHERE id = :id")
    suspend fun getSummaryById(id: String): RepoSummaryEntity?
}
