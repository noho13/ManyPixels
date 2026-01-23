package com.nhoeller.manypixels.core.presentation.utils

import com.nhoeller.manypixels.R
import com.nhoeller.manypixels.core.domain.utils.NetworkError

fun NetworkError.toUiText(): UiText {
    val resId = when (this) {
        NetworkError.REQUEST_TIMEOUT -> R.string.error_request_timeout
        NetworkError.TOO_MANY_REQUESTS -> R.string.error_too_many_requests
        NetworkError.NO_INTERNET -> R.string.error_no_internet
        NetworkError.SERVER_ERROR -> R.string.error_unknown
        NetworkError.SERIALIZATION -> R.string.error_serialization
        NetworkError.UNKNOWN -> R.string.error_unknown
        NetworkError.RESOURCE_NOT_AVAILABLE -> R.string.resource_not_available
        NetworkError.RATE_LIMIT_EXCEEDED -> R.string.rate_limit_exceeded
    }
    return UiText.StringResourceId(resId)
}