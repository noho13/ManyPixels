package com.nhoeller.manypixels.search.presentation

import androidx.paging.PagingData
import com.nhoeller.manypixels.MainDispatcherRule
import com.nhoeller.manypixels.core.domain.Image
import com.nhoeller.manypixels.search.domain.ImageRepository
import com.nhoeller.manypixels.search.presentation.model.ImageListItem
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

const val DEFAULT_QUERY = "Berlin"

class SearchViewModelTest {

    @get:Rule
    var mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: SearchScreenViewModel
    private lateinit var repo: FakeImageRepo

    @Before
    fun setup() {
        repo = FakeImageRepo()
        viewModel = SearchScreenViewModel(repo)
    }

    @Test
    fun `default query should be Berlin`() {
        val actual = viewModel.query.value
        assertEquals(DEFAULT_QUERY, actual)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `test query updates`() = runTest {
        val queryData = mutableListOf<String>()
        val imageData = mutableListOf<PagingData<ImageListItem>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.pagingDataFlow.toList(imageData)
        }

        backgroundScope.launch {
            viewModel.query.collect { query ->
                queryData.add(query)
            }
        }

        viewModel.onAction(SearchScreenAction.OnSearchQueryChanged("lo"))
        advanceUntilIdle()

        viewModel.onAction(SearchScreenAction.OnSearchQueryChanged("los angeles"))
        advanceUntilIdle()


        assert(queryData[0] == "lo")
        assert(queryData[1] == "los angeles")

    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `repo should only be triggered when query length is bigger than 2`() = runTest {
        val imageData = mutableListOf<PagingData<ImageListItem>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.pagingDataFlow.toList(imageData)
        }

        backgroundScope.launch {
            viewModel.query.collect {}
        }

        viewModel.onAction(SearchScreenAction.OnSearchQueryChanged("los angeles"))
        advanceUntilIdle()

        assert(repo.methodCalls == 1)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `repo should not be triggered when query length is smaller than 3`() = runTest {
        val imageData = mutableListOf<PagingData<ImageListItem>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.pagingDataFlow.toList(imageData)
        }

        backgroundScope.launch {
            viewModel.query.collect {}
        }

        viewModel.onAction(SearchScreenAction.OnSearchQueryChanged("lo"))
        advanceUntilIdle()

        assert(repo.methodCalls == 0)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `test for empty result`() = runTest {
        val imageData = mutableListOf<PagingData<ImageListItem>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.pagingDataFlow.toList(imageData)
        }

        advanceUntilIdle()

        backgroundScope.launch {
            viewModel.query.collect {}
        }

        assert(imageData.isEmpty())
        repo.emit(imageDataResult)
        advanceUntilIdle()
        assert(imageData.size == 1)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `test for non empty result`() = runTest {
        val imageData = mutableListOf<PagingData<ImageListItem>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.pagingDataFlow.toList(imageData)
        }

        advanceUntilIdle()

        backgroundScope.launch {
            viewModel.query.collect {}
        }

        repo.emit(imageDataResult)
        advanceUntilIdle()
        assert(imageData.size == 1)
    }
}

class FakeImageRepo() : ImageRepository {

    var methodCalls = 0

    private val flow = MutableSharedFlow<PagingData<Image>>()
    suspend fun emit(value: PagingData<Image>) = flow.emit(value)

    override fun searchForImages(
        query: String,
        resultLimit: Int,
    ): Flow<PagingData<Image>> {
        methodCalls++
        return flow
    }
}

val imageDataResult = PagingData.from(
    listOf(
        Image(
            id = 13,
            originalId = "oId",
            imageUrlSmall = "",
            imageUrlFull = "",
            description = "description",
            imageUrlRaw = "",
            topic = ""
        )
    )
)