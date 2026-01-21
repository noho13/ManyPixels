package com.nhoeller.manypixels.search.data

import android.util.Log
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.nhoeller.manypixels.BuildConfig
import com.nhoeller.manypixels.core.data.database.ImageEntity
import com.nhoeller.manypixels.core.data.database.ImagesDatabase
import com.nhoeller.manypixels.core.data.database.RemoteKeyEntity
import com.nhoeller.manypixels.core.data.networking.constructUrl
import com.nhoeller.manypixels.core.data.networking.dto.ImageSearchResponseDto
import com.nhoeller.manypixels.core.data.networking.safeCall
import com.nhoeller.manypixels.core.domain.Image
import com.nhoeller.manypixels.core.domain.utils.map
import com.nhoeller.manypixels.core.domain.utils.onError
import com.nhoeller.manypixels.core.domain.utils.onSuccess
import com.nhoeller.manypixels.search.data.mappers.toImageEntity
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter

@OptIn(ExperimentalPagingApi::class)
class ImagesRemoteMediator(
    private val httpClient: HttpClient,
    private val db: ImagesDatabase,
    private val query: String,
) : RemoteMediator<Int, ImageEntity>() {

    val apiKey = BuildConfig.API_KEY
    lateinit var result: MediatorResult

//    override suspend fun initialize(): InitializeAction {
//        val cacheTimeout = TimeUnit.MILLISECONDS.convert(1, TimeUnit.HOURS)
//
//        return if (System.currentTimeMillis() - (db.getRemoteKeysDao().getCreationTime() ?: 0) < cacheTimeout) {
//            InitializeAction.SKIP_INITIAL_REFRESH
//        } else {
//            InitializeAction.LAUNCH_INITIAL_REFRESH
//        }
//    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ImageEntity>,
    ): MediatorResult {
        Log.d("Mediator", "loadType: $loadType")
        val page: Int = when (loadType) {
            LoadType.REFRESH -> {
                1
            }
            LoadType.PREPEND -> {
                return MediatorResult.Success(endOfPaginationReached = true)
            }
            LoadType.APPEND -> {
                val lastItem = state.pages.lastOrNull()
                if (lastItem == null) {
                    1
                } else {
                    lastItem.data.lastOrNull()?.let { imageEntity ->
                        Log.d("Mediator", "last item id: ${imageEntity.id!!}")
                        Log.d("Mediator", "pageSize: ${state.config.pageSize}")
                        imageEntity.page + 1
                    } ?: return MediatorResult.Success(endOfPaginationReached = false)
                }
            }
        }

        Log.d("Mediator", "page: $page")
        safeCall<ImageSearchResponseDto> {
            httpClient.get(
                urlString = constructUrl("/search/photos"),
            ) {
                header("Authorization", apiKey)
                header("Accept-Version", "1")

                parameter("page", page)
                parameter("query", query)
                parameter("per_page", 10)
            }
        }.map { response ->
            response.results.map { it.toImageEntity(query, page) }
        }.onSuccess {
            db.withTransaction {
                if (loadType == LoadType.REFRESH) {
//                    db.getRemoteKeysDao().clearRemoteKeys()
                    db.getImagesDao().clearAllImages()
                }
//                val prevKey = if (page > 1) page - 1 else null
//                val nextKey = if (it.isEmpty()) null else page + 1
//                val remoteKeys = it.map { image ->
//                    RemoteKeyEntity(
//                        imageId = image.id!!,
//                        prevKey = prevKey,
//                        currentPage = page,
//                        nextKey = nextKey,
//                        queryTopic = query
//                    )
//                }
//
//                db.getRemoteKeysDao().insertAll(remoteKeys)
                db.getImagesDao().insertAll(it)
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
                db.getRemoteKeysDao().getRemoteKeyByImageId(id, query)
            }
        }
    }

    private suspend fun getRemoteKeyForFirstItem(state: PagingState<Int, Image>): RemoteKeyEntity? {
        return state.pages.firstOrNull {
            it.data.isNotEmpty()
        }?.data?.firstOrNull()?.let { image ->
            db.getRemoteKeysDao().getRemoteKeyByImageId(image.id, query)
        }
    }

    private suspend fun getRemoteKeyForLastItem(state: PagingState<Int, Image>): RemoteKeyEntity? {
        return state.pages.lastOrNull {
            it.data.isNotEmpty()
        }?.data?.lastOrNull()?.let { image ->
            db.getRemoteKeysDao().getRemoteKeyByImageId(image.id, query)
        }
    }
}