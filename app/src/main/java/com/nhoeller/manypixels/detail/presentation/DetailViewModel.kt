package com.nhoeller.manypixels.detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhoeller.manypixels.core.domain.utils.onError
import com.nhoeller.manypixels.core.domain.utils.onSuccess
import com.nhoeller.manypixels.core.presentation.utils.toUiText
import com.nhoeller.manypixels.detail.domain.DetailRepo
import com.nhoeller.manypixels.detail.presentation.model.toDetailImageUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repo: DetailRepo,
) : ViewModel() {
    private val _state = MutableStateFlow(DetailScreenState())
    val state = _state.asStateFlow()

    fun fetchDetailImage(imageId: String) {
        _state.update {
            it.copy(
                errorMessage = null,
                isLoading = true,
            )
        }

        viewModelScope.launch {
            repo.fetchDetail(imageId)
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            result = result.toDetailImageUi()
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.toUiText(),
                            result = null
                        )
                    }
                }
        }
    }
}