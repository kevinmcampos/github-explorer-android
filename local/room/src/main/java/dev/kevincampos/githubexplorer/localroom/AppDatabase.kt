package dev.kevincampos.githubexplorer.localroom

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.kevincampos.githubexplorer.localroom.dao.RepoFeedCursorDao
import dev.kevincampos.githubexplorer.localroom.dao.RepoSummaryDao
import dev.kevincampos.githubexplorer.localroom.entity.RepoFeedCursorEntity
import dev.kevincampos.githubexplorer.localroom.entity.RepoFeedEntryEntity
import dev.kevincampos.githubexplorer.localroom.entity.RepoSummaryEntity

@Database(
    entities = [RepoSummaryEntity::class, RepoFeedCursorEntity::class, RepoFeedEntryEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun repoDao(): RepoSummaryDao

    abstract fun cursorDao(): RepoFeedCursorDao
}
