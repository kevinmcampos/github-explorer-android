package dev.kevincampos.githubexplorer.data.di

import dev.kevincampos.githubexplorer.data.repository.RepoRepositoryImpl
import dev.kevincampos.githubexplorer.domain.repository.RepoRepository
import org.koin.dsl.module

val dataModule =
    module {
        single<RepoRepository> { RepoRepositoryImpl(local = get(), remote = get()) }
    }
