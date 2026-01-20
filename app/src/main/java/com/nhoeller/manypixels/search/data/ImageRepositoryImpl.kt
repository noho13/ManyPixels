package com.nhoeller.manypixels.search.data

import com.nhoeller.manypixels.core.domain.utils.Image
import com.nhoeller.manypixels.core.domain.utils.NetworkError
import com.nhoeller.manypixels.core.domain.utils.Result
import com.nhoeller.manypixels.search.domain.ImageRepository
import javax.inject.Inject

class ImageRepositoryImpl @Inject constructor() : ImageRepository {

    override suspend fun searchForImages(
        query: String,
        resultLimit: Int,
    ): Result<List<Image>, NetworkError> {
        TODO("Not yet implemented")
    }
}