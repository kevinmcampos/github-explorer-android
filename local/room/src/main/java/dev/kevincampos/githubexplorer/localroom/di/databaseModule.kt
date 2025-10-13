package dev.kevincampos.githubexplorer.localroom.di

import androidx.room.Room
import dev.kevincampos.githubexplorer.data.local.RepoLocalDataSource
import dev.kevincampos.githubexplorer.localroom.AppDatabase
import dev.kevincampos.githubexplorer.localroom.RepoLocalDataSourceImpl
import org.koin.dsl.module

val databaseModule =
    module {
        single {
            Room.databaseBuilder(
                get(),
                AppDatabase::class.java,
                "repos.db",
            ).fallbackToDestructiveMigration(dropAllTables = true).build()
        }
        single { get<AppDatabase>().repoDao() }
        single<RepoLocalDataSource> { RepoLocalDataSourceImpl(get()) }
    }
