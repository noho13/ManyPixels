package com.nhoeller.manypixels.detail.domain

import com.nhoeller.manypixels.core.domain.DetailImage
import com.nhoeller.manypixels.core.domain.utils.NetworkError
import com.nhoeller.manypixels.core.domain.utils.Result

interface DetailRepo {

    suspend fun fetchDetail(id: String): Result<DetailImage, NetworkError>
}