package dev.kevincampos.githubexplorer.repos.di

import dev.kevincampos.githubexplorer.repos.ReposViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val featureReposModule =
    module {
        viewModelOf(::ReposViewModel)
    }
