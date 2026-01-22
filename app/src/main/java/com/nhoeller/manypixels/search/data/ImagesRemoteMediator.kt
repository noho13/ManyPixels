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
import com.nhoeller.manypixels.core.domain.utils.map
import com.nhoeller.manypixels.core.domain.utils.onError
import com.nhoeller.manypixels.core.domain.utils.onSuccess
import com.nhoeller.manypixels.search.data.mappers.toImageEntity
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter

private const val UNSPLASH_STARTING_PAGE_INDEX = 1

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
                val remoteKeys = remoteKeyClosestToCurrentPosition(state)
                remoteKeys?.nextKey?.minus(1) ?: UNSPLASH_STARTING_PAGE_INDEX
            }
            LoadType.PREPEND -> {
                val remoteKeys = remoteKeyForFirstItem(state)
                // If remoteKeys is null, that means the refresh result is not in the database yet.
                val prevKey =
                    remoteKeys?.prevKey ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                prevKey
            }
            LoadType.APPEND -> {
                val remoteKeys = remoteKeyForLastItem(state)
                // If remoteKeys is null, that means the refresh result is not in the database yet.
                // We can return Success with endOfPaginationReached = false because Paging
                // will call this method again if RemoteKeys becomes non-null.
                // If remoteKeys is NOT NULL but its nextKey is null, that means we've reached
                // the end of pagination for append.
                val nextKey =
                    remoteKeys?.nextKey ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                Log.d("Mediator", "nextKey: $nextKey")
                nextKey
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
        }.onSuccess { imageEntities ->
            val endOfPaginationReached = imageEntities.isEmpty()
            db.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    db.getRemoteKeysDao().clearRemoteKeys()
                    db.getImagesDao().clearAllImages()
                }

                val prevKey = if (page == UNSPLASH_STARTING_PAGE_INDEX) null else page - 1
                val nextKey = if (endOfPaginationReached) null else page + 1
                val keys = imageEntities.map { imageEntity ->
                    RemoteKeyEntity(imageId = imageEntity.id, prevKey = prevKey, nextKey = nextKey)
                }
                db.getRemoteKeysDao().insertAll(keys)
                db.getImagesDao().insertAll(imageEntities)

            }

            result = MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
        }.onError {
            result = MediatorResult.Error(Throwable(it.name))
        }

        return result
    }

    private suspend fun remoteKeyForLastItem(state: PagingState<Int, ImageEntity>): RemoteKeyEntity? {
        // Get the last page that was retrieved, that contained items.
        // From that last page, get the last item
        return state.pages.lastOrNull() { it.data.isNotEmpty() }?.data?.lastOrNull()
            ?.let { imageEntity ->
                db.getRemoteKeysDao().getRemoteKeyByImageId(imageEntity.id)
            }
    }

    private suspend fun remoteKeyClosestToCurrentPosition(
        state: PagingState<Int, ImageEntity>,
    ): RemoteKeyEntity? {
        // The paging library is trying to load data after the anchor position
        // Get the item closest to the anchor position
        return state.anchorPosition?.let { position ->
            state.closestItemToPosition(position)?.id?.let { imageId ->
                db.getRemoteKeysDao().getRemoteKeyByImageId(imageId)
            }
        }
    }

    private suspend fun remoteKeyForFirstItem(state: PagingState<Int, ImageEntity>): RemoteKeyEntity? {
        // Get the first page that was retrieved, that contained items.
        // From that first page, get the first item
        return state.pages.firstOrNull { it.data.isNotEmpty() }?.data?.firstOrNull()
            ?.let { imageEntity ->
                // Get the remote keys of the first items retrieved
                db.getRemoteKeysDao().getRemoteKeyByImageId(imageEntity.id)
            }
    }
}