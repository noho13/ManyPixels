package com.nhoeller.manypixels.detail.presentation

import com.nhoeller.manypixels.MainDispatcherRule
import com.nhoeller.manypixels.core.data.networking.dto.Urls
import com.nhoeller.manypixels.core.domain.DetailImage
import com.nhoeller.manypixels.core.domain.User
import com.nhoeller.manypixels.core.domain.utils.NetworkError
import com.nhoeller.manypixels.core.domain.utils.Result
import com.nhoeller.manypixels.detail.domain.DetailRepo
import com.nhoeller.manypixels.detail.presentation.model.toDetailImageUi
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DetailViewModelTest {

    @get:Rule
    var mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: DetailViewModel
    private lateinit var repo: DetailRepo

    @Before
    fun setup() {
        repo = FakeDetailRepo()
        viewModel = DetailViewModel(repo)
    }

    @Test
    fun `default state should be loading is true and other values are null`() {
        val state = viewModel.state.value

        assert(state.isLoading)
        assertNull(state.result)
        assertNull(state.errorMessage)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `fetch image returns success`() = runTest {

        // trigger call
        viewModel.fetchDetailImage("someId")
        advanceUntilIdle()

        val actual = viewModel.state.value
        assertEquals(expected.data.toDetailImageUi(), actual.result)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `fetch image returns error`() = runTest {
        viewModel = DetailViewModel(FakeDetailRepo(false))
        // trigger call
        viewModel.fetchDetailImage("someId")
        advanceUntilIdle()

        val actual = viewModel.state.value
        assertFalse(actual.isLoading)
        assertNotNull(actual.errorMessage)
        assertNull(actual.result)
    }
}

class FakeDetailRepo(
    private val shouldReturnSuccess: Boolean = true,
) : DetailRepo {

    override suspend fun fetchDetail(id: String): Result<DetailImage, NetworkError> {
        return if (shouldReturnSuccess) {
            expected
        } else Result.Error(NetworkError.NO_INTERNET)
    }
}

val expected = Result.Success(
    DetailImage(
        id = "abc",
        urls = Urls(raw = "", full = "", regular = "", small = ""),
        user = User(name = "Hans", bio = "Photographer"),
        tags = emptyList()
    )
)
