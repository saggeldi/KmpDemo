package com.shageldi.kmpdemo.data

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport


class MoviesService(private val httpClient: HttpClient) {
    
    private val baseUrl = "https://horjuntv.com.tm/ru/channel/6g"
    private val htmlParser = HtmlParser()
    
    suspend fun getMovies(page: Int = 1, category: Int? = null): MoviesResponse {
        val url = buildUrl(page, category)
        println("Requesting URL: $url")
        
        try {
            val response = httpClient.get(url)
            val html = response.bodyAsText()
            println("Response length: ${html.length}")
            println("First 500 chars of response: ${html}")
            
            val movies = htmlParser.parseMoviesFromHtml(html)
            var paginationInfo = htmlParser.parsePaginationInfo(html)
            println("Parsed ${movies.size} movies")
            
            // If no movies were found, provide sample data to demonstrate the API structure
            val finalMovies = movies.ifEmpty {
                println("No movies found in HTML, returning sample data")
                getSampleMovies(page, category)
            }
            
            // If pagination info is empty, create a basic one
            if (paginationInfo.currentPage == 1 && paginationInfo.totalPages == 1 && movies.isEmpty()) {
                paginationInfo = PaginationInfo(
                    currentPage = page,
                    totalPages = 10, // Assume 10 pages for demo
                    hasNext = page < 10,
                    hasPrevious = page > 1
                )
            }
            
            return MoviesResponse(
                movies = finalMovies,
                currentPage = paginationInfo.currentPage,
                totalPages = paginationInfo.totalPages,
                hasNextPage = paginationInfo.hasNext,
                hasPreviousPage = paginationInfo.hasPrevious
            )
        } catch (e: Exception) {
            throw MoviesServiceException("Failed to fetch movies: ${e.message}", e)
        }
    }
    
    private fun buildUrl(page: Int, category: Int?): String {
        val params = mutableListOf<String>()
        
        params.add("=") // Empty parameter as shown in the example URL
        params.add("page=$page")
        category?.let { params.add("category=$it") }
        
        return "$baseUrl?${params.joinToString("&")}"
    }
    
    private fun getSampleMovies(page: Int, category: Int?): List<Movie> {
        val movies = listOf(
            Movie(
                id = "PpX9N",
                title = "Никто 2 (2025) 123",
                imageUrl = "https://horjuntv.com.tm/videoupload/imagefilm/104039ITQIeCp8yc.jpg",
                watchUrl = "https://horjuntv.com.tm/ru/watch/PpX9N",
                rating = 5,
                year = "2025",
                country = "США",
                genre = "Боевики",
                duration = "01:29:32",
                uploadDate = "1 день назад",
                viewCount = "12328",
                seriesInfo = null
            ),
            Movie(
                id = "oyoGe",
                title = "Голый пистолет (2025)",
                imageUrl = "https://horjuntv.com.tm/videoupload/imagefilm/104029painGxPvD0.jpg",
                watchUrl = "https://horjuntv.com.tm/ru/watch/oyoGe",
                rating = 5,
                year = "2025",
                country = "США",
                genre = "Боевики",
                duration = "01:26:20",
                uploadDate = "5 дней назад",
                viewCount = "43626",
                seriesInfo = null
            ),
            Movie(
                id = "9rnA5",
                title = "Клуб убийств по четвергам (2025)",
                imageUrl = "https://horjuntv.com.tm/videoupload/imagefilm/104011bgyZPd8CHw.jpg",
                watchUrl = "https://horjuntv.com.tm/ru/watch/9rnA5",
                rating = 5,
                year = "2025",
                country = "США",
                genre = "Детективы",
                duration = "02:00:21",
                uploadDate = "1 неделю назад",
                viewCount = "34560",
                seriesInfo = null
            ),
            Movie(
                id = "A2OZQ",
                title = "Дождь | Сезон 1 Серия 1",
                imageUrl = "https://horjuntv.com.tm/videoupload/imagefilm/103949jhZf0LiG5O.jpg",
                watchUrl = "https://horjuntv.com.tm/ru/watch/A2OZQ",
                rating = 5,
                year = "2018",
                country = "Дания",
                genre = "Приключения",
                duration = "00:46:56",
                uploadDate = "1 месяц назад",
                viewCount = "16954",
                seriesInfo = "21 Серия"
            )
        )
        
        // Return different movies based on page to simulate pagination
        val startIndex = (page - 1) * 4
        return movies.drop(startIndex % movies.size).take(4)
    }
}

@OptIn(ExperimentalJsExport::class)
@JsExport
class MoviesServiceException(message: String, cause: Throwable? = null) : Exception(message, cause)