package com.nhoeller.manypixels.di

import com.nhoeller.manypixels.detail.data.DetailRepoImpl
import com.nhoeller.manypixels.detail.domain.DetailRepo
import com.nhoeller.manypixels.search.data.ImageRepositoryImpl
import com.nhoeller.manypixels.search.domain.ImageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class AppBindings {

    @Binds
    abstract fun bindImageRepository(imageRepositoryImpl: ImageRepositoryImpl): ImageRepository

    @Binds
    abstract fun bindDetailImageRepository(detailRepo: DetailRepoImpl): DetailRepo
}
