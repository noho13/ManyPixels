package com.nhoeller.manypixels.search.data.mappers

import com.nhoeller.manypixels.core.data.database.ImageEntity
import com.nhoeller.manypixels.core.data.networking.dto.ImageDto
import com.nhoeller.manypixels.core.data.util.IdGenerator
import com.nhoeller.manypixels.core.domain.Image

fun ImageDto.toImageEntity(topic: String, page: Int): ImageEntity {
    return ImageEntity(
        id = IdGenerator.getNextId(),
        originalId = id,
        imageUrlRaw = urls.raw,
        imageUrlFull = urls.full,
        imageUrlSmall = urls.small,
        description = description,
        topic = topic,
    )
}

fun ImageEntity.toImage(): Image {
    return Image(
        id = id,
        originalId = originalId,
        imageUrlRaw = imageUrlRaw,
        imageUrlFull = imageUrlFull,
        imageUrlSmall = imageUrlSmall,
        description = description,
        topic = topic
    )
}