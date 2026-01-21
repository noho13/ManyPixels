package com.nhoeller.manypixels.search.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.nhoeller.manypixels.core.data.networking.dto.ImageDto
import com.nhoeller.manypixels.core.domain.Image

class ImagePagingSource() : PagingSource<Int, Image>() {

    override fun getRefreshKey(state: PagingState<Int, Image>): Int? {
        TODO("Not yet implemented")
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Image> {
        TODO("Not yet implemented")
    }
}