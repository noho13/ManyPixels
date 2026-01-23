package com.nhoeller.manypixels.search.data

import androidx.paging.Pager
import androidx.paging.PagingData
import androidx.paging.map
import com.nhoeller.manypixels.core.data.database.ImageEntity
import com.nhoeller.manypixels.core.domain.Image
import com.nhoeller.manypixels.search.data.mappers.toImage
import com.nhoeller.manypixels.search.domain.ImageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ImageRepositoryImpl @Inject constructor(
    private val pager: Pager<Int, ImageEntity>,
) : ImageRepository {

    override fun searchForImages(
        query: String,
        resultLimit: Int,
    ): Flow<PagingData<Image>> {
        return pager.flow
            .map { pagingData ->
                pagingData.map { imageEntity ->
                    imageEntity.toImage()
                }
            }
    }
}
