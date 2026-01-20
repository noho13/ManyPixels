package com.nhoeller.manypixels.search.data.mappers

import com.nhoeller.manypixels.core.data.networking.dto.ImageDto
import com.nhoeller.manypixels.core.domain.Image

fun ImageDto.toImage(): Image {
    return Image(
        id = id,
        imageUrlRaw = urls.raw,
        imageUrlFull = urls.full,
        imageUrlSmall = urls.small,
        description = description
    )
}