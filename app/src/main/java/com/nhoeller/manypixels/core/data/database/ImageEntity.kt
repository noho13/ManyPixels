package com.nhoeller.manypixels.core.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "images")
data class ImageEntity(
    @PrimaryKey(autoGenerate = false)
    val id: Int,
    val originalId: String,
    val imageUrlRaw: String,
    val imageUrlFull: String,
    val imageUrlSmall: String,
    val description: String?,
    val topic: String,
)


