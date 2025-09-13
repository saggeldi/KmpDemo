package com.shageldi.kmpdemo.domain

import com.shageldi.kmpdemo.core.Resource
import com.shageldi.kmpdemo.data.MoviesResponse
import kotlinx.coroutines.flow.Flow


interface MovieRepository {
    suspend fun getMovieList(page: Int, query: String): Flow<Resource<MoviesResponse>>
}