package com.nhoeller.manypixels.di

import android.content.Context
import androidx.room.Room
import com.nhoeller.manypixels.core.data.database.ImagesDatabase
import com.nhoeller.manypixels.core.data.networking.HttpClientFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.engine.cio.CIO
import javax.inject.Singleton

private const val DATABASE_NAME = "ImagesDatabase"

@Module
@InstallIn(SingletonComponent::class)
class SingletonModule {

    @Provides
    @Singleton
    fun provideHttpClient() = HttpClientFactory.create(CIO.create())

    @Provides
    @Singleton
    fun provideImageDatabase(@ApplicationContext context: Context): ImagesDatabase {
        return Room
            .databaseBuilder(context, ImagesDatabase::class.java, DATABASE_NAME)
            .build()
    }

    @Provides
    @Singleton
    fun provideImageDao(imagesDatabase: ImagesDatabase) = imagesDatabase.getImagesDao()

    @Provides
    @Singleton
    fun provideRemoteKeysDao(imagesDatabase: ImagesDatabase) = imagesDatabase.getRemoteKeysDao()
}
