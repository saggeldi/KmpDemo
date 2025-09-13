package com.shageldi.kmpdemo.domain

import com.shageldi.kmpdemo.core.Resource
import com.shageldi.kmpdemo.data.MovieRepositoryImpl
import com.shageldi.kmpdemo.data.MoviesResponse
import com.shageldi.kmpdemo.httpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport


class MovieUseCase(
    private val movieRepository: MovieRepository
) {
    suspend fun getMovieList(
        page: Int,
        query: String,
        onSuccess: (MoviesResponse?) -> Unit,
        onError: (String) -> Unit
    ) = withContext(Dispatchers.Default) {
        movieRepository.getMovieList(page, query).onEach { result->
            when(result) {
                is Resource.Error -> {
                    onError(result.message?:"Unknown error")
                }
                is Resource.Loading -> {

                }
                is Resource.Success -> {
                    onSuccess(result.data)
                }
            }
        }.launchIn(this)
    }
}


@OptIn(ExperimentalJsExport::class)
@JsExport
fun getMoviesJs(
    page: Int,
    query: String,
    onSuccess: (Any?) -> Unit,
    onError: (String) -> Unit
) {
    val coroutine = CoroutineScope(Dispatchers.Default)
    val httpClient = httpClient()

    coroutine.launch {
        try {
            val response = httpClient.get("api/search?query=${query}&${page}")
            if (response.status.value in 200..299) {
                onSuccess(response.bodyAsText())
            } else {
                onError(response.status.description)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
            onError(ex.message?:"Unknown error")
        }
    }
}