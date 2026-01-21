package com.nhoeller.manypixels.search.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.nhoeller.manypixels.BuildConfig
import com.nhoeller.manypixels.core.data.database.ImagesDatabase
import com.nhoeller.manypixels.core.data.database.RemoteKeyEntity
import com.nhoeller.manypixels.core.data.networking.constructUrl
import com.nhoeller.manypixels.core.data.networking.dto.ImageSearchResponseDto
import com.nhoeller.manypixels.core.data.networking.safeCall
import com.nhoeller.manypixels.core.domain.Image
import com.nhoeller.manypixels.core.domain.utils.map
import com.nhoeller.manypixels.core.domain.utils.onError
import com.nhoeller.manypixels.core.domain.utils.onSuccess
import com.nhoeller.manypixels.search.data.mappers.toImage
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalPagingApi::class)
class ImagesRemoteMediator(
    private val httpClient: HttpClient,
    private val db: ImagesDatabase,
    private val query: String,
) : RemoteMediator<Int, Image>() {

    val apiKey = BuildConfig.API_KEY
    lateinit var result: MediatorResult

    override suspend fun initialize(): InitializeAction {
        val cacheTimeout = TimeUnit.MILLISECONDS.convert(1, TimeUnit.HOURS)

        return if (System.currentTimeMillis() - (db.getRemoteKeysDao().getCreationTime() ?: 0) < cacheTimeout) {
            InitializeAction.SKIP_INITIAL_REFRESH
        } else {
            InitializeAction.LAUNCH_INITIAL_REFRESH
        }
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, Image>,
    ): MediatorResult {
        val page: Int = when (loadType) {
            LoadType.REFRESH -> {
                val remoteKeys = getRemoteKeyClosestToCurrentPosition(state)
                remoteKeys?.nextKey?.minus(1) ?: 1
            }
            LoadType.PREPEND -> {
                val remoteKeys = getRemoteKeyForFirstItem(state)
                val prevKey = remoteKeys?.prevKey
                prevKey ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
            }
            LoadType.APPEND -> {
                val remoteKeys = getRemoteKeyForLastItem(state)
                val nextKey = remoteKeys?.nextKey
                nextKey ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
            }
        }

        safeCall<ImageSearchResponseDto> {
            httpClient.get(
                urlString = constructUrl("/search/photos"),
            ) {
                header("Authorization", apiKey)
                header("Accept-Version", "1")

                parameter("query", query)
                parameter("per_page", 10)
            }
        }.map { response ->
            val page = response.totalPages
            response.results.map { it.toImage(page) }
        }.onSuccess {

            db.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    db.getRemoteKeysDao().clearRemoteKeys()
                    db.getImagesDao().clearAllMovies()
                }
                val prevKey = if (page > 1) page - 1 else null
                val nextKey = if (it.isEmpty()) null else page + 1
                val remoteKeys = it.map { image ->
                    RemoteKeyEntity(
                        imageId = image.id,
                        prevKey = prevKey,
                        currentPage = page,
                        nextKey = nextKey
                    )
                }

                db.getRemoteKeysDao().insertAll(remoteKeys)
                db.getImagesDao().insertAll(it.onEachIndexed { _, image -> image.copy(page = page) })
            }


            result = MediatorResult.Success(endOfPaginationReached = it.isEmpty())
        }.onError {
            result = MediatorResult.Error(Throwable(it.name))
        }

        return result
    }

    private suspend fun getRemoteKeyClosestToCurrentPosition(state: PagingState<Int, Image>): RemoteKeyEntity? {
        return state.anchorPosition?.let { position ->
            state.closestItemToPosition(position)?.id?.let { id ->
                db.getRemoteKeysDao().getRemoteKeyByImageId(id)
            }
        }
    }

    private suspend fun getRemoteKeyForFirstItem(state: PagingState<Int, Image>): RemoteKeyEntity? {
        return state.pages.firstOrNull {
            it.data.isNotEmpty()
        }?.data?.firstOrNull()?.let { image ->
            db.getRemoteKeysDao().getRemoteKeyByImageId(image.id)
        }
    }

    private suspend fun getRemoteKeyForLastItem(state: PagingState<Int, Image>): RemoteKeyEntity? {
        return state.pages.lastOrNull {
            it.data.isNotEmpty()
        }?.data?.lastOrNull()?.let { image ->
            db.getRemoteKeysDao().getRemoteKeyByImageId(image.id)
        }
    }
}