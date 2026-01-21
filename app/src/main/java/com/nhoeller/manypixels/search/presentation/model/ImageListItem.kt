package com.nhoeller.manypixels.search.presentation.model

import com.nhoeller.manypixels.core.domain.Image

data class ImageListItem(
    val id: Int,
    val originalId: String,
    val imageUrlSmall: String,
    val imageUrlFull: String,
    val imageDescription: String = "no description available",
)

//fun Image.toImageListItem(): ImageListItem {
//    return ImageListItem(
//        id = id,
//        imageUrlSmall = imageUrlSmall,
//        imageUrlFull = imageUrlFull,
//        imageDescription = description ?: "no description available",
//    )
//}