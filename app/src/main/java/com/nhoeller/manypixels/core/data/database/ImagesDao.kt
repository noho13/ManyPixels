package com.nhoeller.manypixels.core.data.database

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nhoeller.manypixels.core.domain.Image

@Dao
interface ImagesDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(images: List<Image>)

    @Query("Select * From images Order By page")
    fun getImages(): PagingSource<Int, Image>

    @Query("Delete From images")
    suspend fun clearAllMovies()
}