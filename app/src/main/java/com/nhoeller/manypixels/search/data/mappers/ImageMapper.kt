package com.nhoeller.manypixels.search.data.mappers

import com.nhoeller.manypixels.core.data.networking.dto.ImageDto
import com.nhoeller.manypixels.core.domain.Image

fun ImageDto.toImage(page: Int = 1): Image {
    return Image(
        id = id.toInt(),
        imageUrlRaw = urls.raw,
        imageUrlFull = urls.full,
        imageUrlSmall = urls.small,
        description = description,
        page = page
    )
}