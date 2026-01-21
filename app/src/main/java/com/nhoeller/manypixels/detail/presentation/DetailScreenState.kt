package com.nhoeller.manypixels.detail.presentation

import com.nhoeller.manypixels.core.presentation.utils.UiText
import com.nhoeller.manypixels.detail.presentation.model.DetailImageUi

data class DetailScreenState(
    val isLoading: Boolean = true,
    val result: DetailImageUi? = null,
    val errorMessage: UiText? = null,
)
