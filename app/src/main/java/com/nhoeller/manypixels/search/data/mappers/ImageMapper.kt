package com.nhoeller.manypixels.search.data.mappers

import com.nhoeller.manypixels.core.data.database.ImageEntity
import com.nhoeller.manypixels.core.data.networking.dto.ImageDto
import com.nhoeller.manypixels.core.domain.Image
import kotlin.random.Random

fun ImageDto.toImage(topic: String): Image {
    return Image(
        id = id.hashCode(),
        imageUrlRaw = urls.raw,
        imageUrlFull = urls.full,
        imageUrlSmall = urls.small,
        description = description,
        topic = topic
    )
}

fun ImageDto.toImageEntity(topic: String, page: Int): ImageEntity {
    return ImageEntity(
        id = id.hashCode(),
        originalId = id,
        imageUrlRaw = urls.raw,
        imageUrlFull = urls.full,
        imageUrlSmall = urls.small,
        description = description,
        topic = topic,
    )
}