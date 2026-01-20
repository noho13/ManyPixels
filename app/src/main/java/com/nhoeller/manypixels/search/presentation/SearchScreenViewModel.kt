package com.nhoeller.manypixels.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhoeller.manypixels.core.domain.Image
import com.nhoeller.manypixels.core.domain.utils.onError
import com.nhoeller.manypixels.core.domain.utils.onSuccess
import com.nhoeller.manypixels.core.presentation.utils.toUiText
import com.nhoeller.manypixels.search.domain.ImageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SearchScreenViewModel @Inject constructor(
    private val dataSource: ImageRepository,
) : ViewModel() {

    private var searchJob: Job? = null
    private var cachedRecords: List<Image> = emptyList()

    private val _state = MutableStateFlow(SearchScreenState())
    val state = _state
        .onStart {
            observeSearchQuery()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            _state.value
        )

    fun onAction(action: SearchScreenAction) {
        when (action) {
            is SearchScreenAction.OnImageClick -> {}
            is SearchScreenAction.OnSearchQueryChanged -> {
                _state.update {
                    it.copy(searchQuery = action.query)
                }
            }
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeSearchQuery() {
        state
            .map { it.searchQuery }
            .distinctUntilChanged()
            .debounce(500L)
            .onEach { query ->
                when {
                    query.isBlank() -> {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = null,
                                searchResult = cachedRecords
                            )
                        }
                    }

                    query.length > 2 -> {
                        searchJob?.cancel()
                        searchJob = searchImages(query)
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun searchImages(query: String) = viewModelScope.launch {
        _state.update {
            it.copy(isLoading = true)
        }
        dataSource.searchForImages(query)
            .onSuccess { searchResult ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        searchResult = searchResult
                    )
                }
            }
            .onError { error ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.toUiText()
                    )
                }
            }
    }
}

val searchResult = (1..100).map {
    Image(
        id = "image #it",
        imageUrlRaw = "",
        imageUrlFull = "",
        imageUrlSmall = "",
        description = ""
    )
//    RecordUi(
//        id = it,
//        albumType = "album",
//        name = "record $it",
//        imageUrl = "",
//        releaseDate = "1976",
//        resourceUrl = ""
//    )
}