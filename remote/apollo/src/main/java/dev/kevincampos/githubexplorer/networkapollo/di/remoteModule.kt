package dev.kevincampos.githubexplorer.networkapollo.di

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.network.okHttpClient
import dev.kevincampos.githubexplorer.apollo.BuildConfig
import dev.kevincampos.githubexplorer.data.remote.RepoRemoteDataSource
import dev.kevincampos.githubexplorer.networkapollo.ApolloRemoteDataSourceImpl
import okhttp3.OkHttpClient
import org.koin.core.qualifier.StringQualifier
import org.koin.core.qualifier.qualifier
import org.koin.dsl.module

val remoteModule =
    module {
        single(StringQualifier("GraphQL")) {
            OkHttpClient.Builder()
                .addInterceptor { chain ->
                    chain.proceed(
                        chain.request().newBuilder()
                            .addHeader(
                                "Authorization",
                                "Bearer ${BuildConfig.GITHUB_TOKEN}",
                            )
                            .build(),
                    )
                }
                .build()
        }
        single {
            // Apollo is a plain network transport here; Room is the source of truth
            // for the paged feed (via the RemoteMediator).
            ApolloClient.Builder()
                .serverUrl("https://api.github.com/graphql")
                .okHttpClient(get(qualifier("GraphQL")))
                .build()
        }
        single<RepoRemoteDataSource> { ApolloRemoteDataSourceImpl(get()) }
    }
