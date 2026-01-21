package com.nhoeller.manypixels.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ImageEntity::class, RemoteKeyEntity::class],
    version = 1,
)
abstract class ImagesDatabase : RoomDatabase() {
    abstract fun getImagesDao(): ImagesDao
    abstract fun getRemoteKeysDao(): RemoteKeysDao
}