package com.shageldi.kmpdemo.data

import com.shageldi.kmpdemo.core.Resource
import com.shageldi.kmpdemo.domain.MovieRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MovieRepositoryImpl(
    private val httpClient: HttpClient
): MovieRepository {
    override suspend fun getMovieList(
        page: Int,
        query: String
    ): Flow<Resource<MoviesResponse>> = flow {
        emit(Resource.Loading())
        try {
            val response = SearchService(httpClient).searchMovies(query, page)
            emit(Resource.Success(response))
        } catch (ex: Exception) {
            ex.printStackTrace()
            emit(Resource.Error(ex.message))
        }
    }
}