package com.nhoeller.manypixels.search.domain

import androidx.paging.ExperimentalPagingApi
import androidx.paging.PagingData
import com.nhoeller.manypixels.core.domain.Image
import kotlinx.coroutines.flow.Flow

interface ImageRepository {

    @OptIn(ExperimentalPagingApi::class)
    fun searchForImages(
        query: String,
        resultLimit: Int = 15,
    ): Flow<PagingData<Image>>
}