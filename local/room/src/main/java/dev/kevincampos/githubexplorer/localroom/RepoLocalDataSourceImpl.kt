package dev.kevincampos.githubexplorer.localroom

import androidx.paging.PagingSource
import androidx.room.withTransaction
import dev.kevincampos.githubexplorer.data.local.RepoLocalDataSource
import dev.kevincampos.githubexplorer.domain.model.FeedKey
import dev.kevincampos.githubexplorer.domain.model.RepoFeedEntry
import dev.kevincampos.githubexplorer.domain.model.RepoSummary
import dev.kevincampos.githubexplorer.localroom.entity.RepoFeedCursorEntity
import dev.kevincampos.githubexplorer.localroom.entity.RepoFeedEntryEntity
import dev.kevincampos.githubexplorer.localroom.entity.RepoSummaryEntity

class RepoLocalDataSourceImpl(
    private val db: AppDatabase,
) : RepoLocalDataSource {
    val repoDao = db.repoDao()
    val cursorDao = db.cursorDao()

    override fun pagingSource(feedKey: FeedKey): PagingSource<Int, RepoSummary> {
        return repoDao.pagingSource(feedKey.toString())
    }

    override suspend fun getEndCursorForFeed(feedKey: FeedKey): String? {
        return cursorDao.getCursor(feedKey.toString())?.endCursor
    }

    override suspend fun countInFeed(feedKey: FeedKey): Long {
        return repoDao.countInFeed(feedKey.toString())
    }

    override suspend fun upsertRepos(repos: List<RepoSummary>) {
        repoDao.upsertRepos(repos.map { it.toEntity() })
    }

    override suspend fun upsertCursor(
        feedKey: FeedKey,
        endCursor: String?,
    ) {
        return cursorDao.upsert(RepoFeedCursorEntity(feedKey.toString(), endCursor))
    }

    override suspend fun clearFeed(feedKey: FeedKey) {
        db.withTransaction {
            repoDao.clearFeed(feedKey.toString())
            cursorDao.clear(feedKey.toString())
        }
    }

    override suspend fun getRepoSummaryById(id: String): RepoSummary? = repoDao.getSummaryById(id)?.toDomain()

    override suspend fun upsertFeed(feedEntries: List<RepoFeedEntry>) {
        repoDao.upsertFeed(feedEntries.map { it.toEntity() })
    }

    override suspend fun withTransaction(block: suspend () -> Unit) {
        db.withTransaction(block)
    }
}

fun RepoSummaryEntity.toDomain() =
    RepoSummary(
        id = id,
        name = name,
        description = description,
        stars = stars,
        forks = forks,
        primaryLanguage = primaryLanguage,
        primaryLanguageColorHex = primaryLanguageColorHex,
        updatedAtIso = updatedAtIso,
        ownerName = ownerName,
        ownerAvatar = ownerAvatar,
    )

fun RepoFeedEntry.toEntity() =
    RepoFeedEntryEntity(
        feedKey = feedKey.toString(),
        repoId = repoId,
        rank = rank,
    )

fun RepoSummary.toEntity() =
    RepoSummaryEntity(
        id = id,
        name = name,
        description = description,
        stars = stars,
        forks = forks,
        primaryLanguage = primaryLanguage,
        primaryLanguageColorHex = primaryLanguageColorHex,
        updatedAtIso = updatedAtIso,
        ownerName = ownerName,
        ownerAvatar = ownerAvatar,
    )
