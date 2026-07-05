package dev.kevincampos.githubexplorer.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import dev.kevincampos.githubexplorer.app.di.appModule
import dev.kevincampos.githubexplorer.core.di.coreModule
import dev.kevincampos.githubexplorer.data.di.dataModule
import dev.kevincampos.githubexplorer.localroom.di.databaseModule
import dev.kevincampos.githubexplorer.networkapollo.di.remoteModule
import dev.kevincampos.githubexplorer.repodetail.di.featureRepoDetailModule
import dev.kevincampos.githubexplorer.repos.di.featureReposModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin

class MainApplication : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MainApplication)
            modules(
                appModule,
                coreModule,
                featureReposModule,
                featureRepoDetailModule,
                dataModule,
                remoteModule,
                databaseModule,
            )
        }
    }

    // Configure Coil for offline usage
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizePercent(0.02)
                    .build()
            }
            .build()
    }
}
