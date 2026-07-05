package dev.kevincampos.githubexplorer.app.di

import dev.kevincampos.githubexplorer.app.nav.AppCoordinator
import dev.kevincampos.githubexplorer.app.nav.Coordinator
import org.koin.dsl.module

val appModule =
    module {
        single<Coordinator> { AppCoordinator() }
    }
