package com.nhoeller.manypixels.detail.data

import com.nhoeller.manypixels.BuildConfig
import com.nhoeller.manypixels.core.data.networking.constructUrl
import com.nhoeller.manypixels.core.data.networking.dto.DetailImageDto
import com.nhoeller.manypixels.core.data.networking.dto.toDetailImage
import com.nhoeller.manypixels.core.data.networking.safeCall
import com.nhoeller.manypixels.core.domain.DetailImage
import com.nhoeller.manypixels.core.domain.utils.NetworkError
import com.nhoeller.manypixels.core.domain.utils.Result
import com.nhoeller.manypixels.core.domain.utils.map
import com.nhoeller.manypixels.detail.domain.DetailRepo
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import javax.inject.Inject

class DetailRepoImpl @Inject constructor(
    private val httpClient: HttpClient,
) : DetailRepo {

    val apiKey = BuildConfig.API_KEY

    override suspend fun fetchDetail(id: String): Result<DetailImage, NetworkError> {
        return safeCall<DetailImageDto> {
            httpClient.get(
                urlString = constructUrl("/photos/$id"),
            ) {
                header("Authorization", apiKey)
                header("Accept-Version", "1")
            }
        }.map { response ->
            response.toDetailImage()
        }
    }
}