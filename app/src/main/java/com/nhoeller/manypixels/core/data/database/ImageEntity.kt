package com.nhoeller.manypixels.core.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nhoeller.manypixels.core.domain.Image

@Entity(tableName = "images")
data class ImageEntity(
    @PrimaryKey(autoGenerate = false)
    val id: Int,
    val imageUrlRaw: String,
    val imageUrlFull: String,
    val imageUrlSmall: String,
    val description: String?,
    val page: Int,
)

//fun Image.toImageEntity(): ImageEntity {
//    return ImageEntity(
//        id = id,
//        imageUrlRaw = imageUrlRaw,
//        imageUrlFull = imageUrlFull,
//        imageUrlSmall = imageUrlSmall,
//        description = description
//    )
//}

fun ImageEntity.toImage(): Image {
    return Image(
        id = id,
        imageUrlRaw = imageUrlRaw,
        imageUrlFull = imageUrlFull,
        imageUrlSmall = imageUrlSmall,
        description = description,
        page = page
    )
}
