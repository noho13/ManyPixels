package com.nhoeller.manypixels.search.presentation

import androidx.paging.PagingData
import com.nhoeller.manypixels.MainDispatcherRule
import com.nhoeller.manypixels.core.domain.Image
import com.nhoeller.manypixels.search.domain.ImageRepository
import kotlinx.coroutines.flow.Flow
import org.junit.Before
import org.junit.Rule

class SearchViewModelTest {

    @get:Rule
    var mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: SearchScreenViewModel
    private lateinit var repo: ImageRepository

    @Before
    fun setup() {
        repo = FakeImageRepo()
        viewModel = SearchScreenViewModel(repo)
    }


}

class FakeImageRepo() : ImageRepository {
    override fun searchForImages(
        query: String,
        resultLimit: Int,
    ): Flow<PagingData<Image>> {
        TODO("Not yet implemented")
    }
}