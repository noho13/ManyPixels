package com.nhoeller.manypixels.search.domain

import com.nhoeller.manypixels.core.domain.utils.Image
import com.nhoeller.manypixels.core.domain.utils.NetworkError
import com.nhoeller.manypixels.core.domain.utils.Result

interface ImageRepository {

    suspend fun searchForImages(
        query: String,
        resultLimit: Int = 15,
    ): Result<List<Image>, NetworkError>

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