package com.nhoeller.manypixels.search.data

import com.nhoeller.manypixels.BuildConfig
import com.nhoeller.manypixels.core.data.networking.constructUrl
import com.nhoeller.manypixels.core.data.networking.dto.ImageSearchResponseDto
import com.nhoeller.manypixels.core.data.networking.safeCall
import com.nhoeller.manypixels.core.domain.Image
import com.nhoeller.manypixels.core.domain.utils.NetworkError
import com.nhoeller.manypixels.core.domain.utils.Result
import com.nhoeller.manypixels.core.domain.utils.map
import com.nhoeller.manypixels.search.data.mappers.toImage
import com.nhoeller.manypixels.search.domain.ImageRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import javax.inject.Inject

class ImageRepositoryImpl @Inject constructor(
    private val httpClient: HttpClient,
) : ImageRepository {

    val apiKey = BuildConfig.API_KEY

    override suspend fun searchForImages(
        query: String,
        resultLimit: Int,
    ): Result<List<Image>, NetworkError> {
        return safeCall<ImageSearchResponseDto> {
            httpClient.get(
                urlString = constructUrl("/search/photos"),
            ) {
                header("Authorization", apiKey)
                header("Accept-Version", "1")

                parameter("query", query)
                parameter("per_page", 10)
            }
        }.map { response ->
            response.results.map { it.toImage(topic = query) }
        }
    }
}
