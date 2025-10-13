package dev.kevincampos.githubexplorer.repodetail.di

import dev.kevincampos.githubexplorer.repodetail.RepoDetailsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureRepoDetailModule =
    module {
        viewModel { (id: String) ->
            RepoDetailsViewModel(id, get())
        }
    }
