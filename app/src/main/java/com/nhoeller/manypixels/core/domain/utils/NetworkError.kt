package com.nhoeller.manypixels.core.domain.utils

enum class NetworkError: Error {
    REQUEST_TIMEOUT,
    TOO_MANY_REQUESTS,
    NO_INTERNET,
    SERVER_ERROR,
    SERIALIZATION,
    UNKNOWN,
    RESOURCE_NOT_AVAILABLE,
    RATE_LIMIT_EXCEEDED
}