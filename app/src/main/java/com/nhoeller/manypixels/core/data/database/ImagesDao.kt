package com.nhoeller.manypixels.core.data.database

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ImagesDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(images: List<ImageEntity>)

    @Query("Select * From images Where topic = :topic")
    fun getImages(topic: String): PagingSource<Int, ImageEntity>

    @Query("Delete From images")
    suspend fun clearAllImages()
}