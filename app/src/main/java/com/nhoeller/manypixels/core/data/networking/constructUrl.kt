package com.nhoeller.manypixels.core.data.networking

private const val BASE_URL = "https://api.unsplash.com/"

fun constructUrl(url: String): String {
    return when {
        url.contains(BASE_URL) -> url
        url.startsWith("/") -> BASE_URL + url.drop(1)
        else -> BASE_URL + url
    }
}