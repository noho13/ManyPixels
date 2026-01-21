package com.nhoeller.manypixels.search.presentation

import androidx.paging.PagingData
import com.nhoeller.manypixels.core.presentation.utils.UiText
import com.nhoeller.manypixels.search.presentation.model.ImageListItem

data class SearchScreenState(
    val isLoading: Boolean = false,
    val searchQuery: String = "Ortler",
    val searchResult: PagingData<ImageListItem>? = null,
    val errorMessage: UiText? = null,
)
