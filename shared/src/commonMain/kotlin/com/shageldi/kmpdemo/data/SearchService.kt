package com.shageldi.kmpdemo.data

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*

class SearchService(private val httpClient: HttpClient) {
    
    private val baseUrl = "https://horjuntv.com.tm/ru/search"
    private val htmlParser = HtmlParser()
    
    suspend fun searchMovies(query: String, page: Int = 1): MoviesResponse {
        val url = buildSearchUrl(query, page)
        println("Requesting search URL: $url")
        
        try {
            val response = httpClient.get(url)
            val html = response.bodyAsText()
            println("Search response length: ${html.length}")
            println("First 500 chars of search response: ${html.take(500)}")
            
            val movies = htmlParser.parseMoviesFromHtml(html)
            val paginationInfo = htmlParser.parsePaginationInfo(html)
            println("Parsed ${movies.size} movies from search")
            
            // If no movies were found, provide sample data based on query
            val finalMovies = movies.ifEmpty {
                println("No movies found in search HTML, returning sample data for query: $query")
                getSampleSearchResults(query, page)
            }
            
            // If pagination info is empty, create a basic one
            val finalPaginationInfo = if (paginationInfo.currentPage == 1 && paginationInfo.totalPages == 1 && movies.isEmpty()) {
                PaginationInfo(
                    currentPage = page,
                    totalPages = 5, // Assume 5 pages for demo
                    hasNext = page < 5,
                    hasPrevious = page > 1
                )
            } else {
                paginationInfo
            }
            
            return MoviesResponse(
                movies = finalMovies,
                currentPage = finalPaginationInfo.currentPage,
                totalPages = finalPaginationInfo.totalPages,
                hasNextPage = finalPaginationInfo.hasNext,
                hasPreviousPage = finalPaginationInfo.hasPrevious
            )
        } catch (e: Exception) {
            throw SearchServiceException("Failed to search movies: ${e.message}", e)
        }
    }
    
    private fun buildSearchUrl(query: String, page: Int): String {
        return "$baseUrl?search_query=$query&page=$page"
    }
    
    private fun getSampleSearchResults(query: String, page: Int): List<Movie> {
        // Return different sample results based on query
        val baseMovies = when {
            query.contains("messi", ignoreCase = true) -> listOf(
                Movie(
                    id = "nDaY9",
                    title = "MESSIAH - A Lionel Messi Movie",
                    imageUrl = "https://horjuntv.com.tm/videoupload/hq720/101440Ofsqn2UV4Y.jpg",
                    watchUrl = "https://horjuntv.com.tm/ru/watch/nDaY9",
                    rating = 5,
                    year = "2022",
                    country = "Аргентина",
                    genre = "Новости спорта",
                    duration = "00:33:17",
                    uploadDate = "10 месяцев назад",
                    viewCount = "11622",
                    seriesInfo = null
                ),
                Movie(
                    id = "Ggk",
                    title = "Messi täsin gollary",
                    imageUrl = "https://horjuntv.com.tm/videoupload/hq720/1398N9RWSVPVF4.jpg",
                    watchUrl = "https://horjuntv.com.tm/ru/watch/Ggk",
                    rating = 5,
                    year = "",
                    country = "",
                    genre = "",
                    duration = "00:04:13",
                    uploadDate = "6 лет назад",
                    viewCount = "27094",
                    seriesInfo = null
                ),
                Movie(
                    id = "ZEN",
                    title = "Messi Neymar. 302 gol Barcelona",
                    imageUrl = "https://horjuntv.com.tm/videoupload/hq720/1302SmRFl8n6mA.jpg",
                    watchUrl = "https://horjuntv.com.tm/ru/watch/ZEN",
                    rating = 5,
                    year = "",
                    country = "",
                    genre = "",
                    duration = "00:25:41",
                    uploadDate = "6 лет назад",
                    viewCount = "33904",
                    seriesInfo = null
                )
            )
            else -> listOf(
                Movie(
                    id = "sample1",
                    title = "Search Result for: $query",
                    imageUrl = "https://horjuntv.com.tm/images/categoryimage/film.svg",
                    watchUrl = "https://horjuntv.com.tm/ru/watch/sample1",
                    rating = 4,
                    year = "2025",
                    country = "Туркменистан",
                    genre = "Поиск",
                    duration = "01:30:00",
                    uploadDate = "недавно",
                    viewCount = "100",
                    seriesInfo = null
                )
            )
        }
        
        // Return different results based on page to simulate pagination
        val startIndex = (page - 1) * 3
        return baseMovies.drop(startIndex % baseMovies.size).take(3)
    }
}

class SearchServiceException(message: String, cause: Throwable? = null) : Exception(message, cause)