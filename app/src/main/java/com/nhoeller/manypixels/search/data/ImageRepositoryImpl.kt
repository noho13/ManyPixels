package com.nhoeller.manypixels.search.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.nhoeller.manypixels.core.data.database.ImageEntity
import com.nhoeller.manypixels.core.data.database.ImagesDatabase
import com.nhoeller.manypixels.core.domain.Image
import com.nhoeller.manypixels.search.data.mappers.toImage
import com.nhoeller.manypixels.search.domain.ImageRepository
import com.nhoeller.manypixels.search.presentation.PAGE_SIZE
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ImageRepositoryImpl @Inject constructor(
    private val imagesDatabase: ImagesDatabase,
    private val httpClient: HttpClient,
) : ImageRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun searchForImages(
        query: String,
        resultLimit: Int,
    ): Flow<PagingData<Image>> {
        return Pager(
            config = PagingConfig(
                pageSize = PAGE_SIZE,
                prefetchDistance = 0,
            ),
            pagingSourceFactory = {
                imagesDatabase.getImagesDao().getImages()
            },
            remoteMediator = ImagesRemoteMediator(
                httpClient = httpClient,
                db = imagesDatabase,
                query = query
            )
        ).flow.map { pagingData ->
            pagingData.map { imageEntity ->
                imageEntity.toImage()
            }
        }
    }
}
