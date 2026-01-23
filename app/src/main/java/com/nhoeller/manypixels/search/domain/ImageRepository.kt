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

//    suspend fun fetchRelease(
//        releaseUrl: String
//    ): Result<Release, NetworkError>
//
//    suspend fun insertRecord(record: Record)
//
//    suspend fun deleteRecord(recordId: String)
//
//    fun isRecordInFavorites(recordId: Int): Flow<Boolean>
//
//    fun getFavorites(): Flow<List<Record>>
}