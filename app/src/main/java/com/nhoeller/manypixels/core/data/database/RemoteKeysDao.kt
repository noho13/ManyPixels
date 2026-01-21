package com.nhoeller.manypixels.core.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RemoteKeysDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(remoteKey: List<RemoteKeyEntity>)

    @Query("Select * From remoteKeys Where image_id = :id And query_topic = :topic")
    suspend fun getRemoteKeyByImageId(id: Int, topic: String): RemoteKeyEntity?

    @Query("Delete From remoteKeys")
    suspend fun clearRemoteKeys()

    @Query("Select created_at From remoteKeys Order By created_at DESC LIMIT 1")
    suspend fun getCreationTime(): Long?
}