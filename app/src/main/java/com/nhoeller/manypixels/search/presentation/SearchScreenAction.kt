package com.nhoeller.manypixels.search.presentation

sealed interface SearchScreenAction {
    data class OnRecordClicked(val resourceUrl: String, val coverUrl: String? = null) :
        SearchScreenAction

    data class OnSearchQueryChanged(val query: String) : SearchScreenAction
}