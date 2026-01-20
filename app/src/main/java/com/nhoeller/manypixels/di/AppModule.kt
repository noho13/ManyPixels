package com.nhoeller.manypixels.di

import com.nhoeller.manypixels.core.data.networking.HttpClientFactory
import com.nhoeller.manypixels.search.data.ImageRepositoryImpl
import com.nhoeller.manypixels.search.domain.ImageRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.components.SingletonComponent
import io.ktor.client.engine.cio.CIO
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppModule {

    @Provides
    @Singleton
    fun provideHttpClient() = HttpClientFactory.create(CIO.create())
}