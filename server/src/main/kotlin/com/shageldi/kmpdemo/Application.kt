package com.shageldi.kmpdemo

import com.shageldi.kmpdemo.data.MoviesService
import com.shageldi.kmpdemo.data.MoviesServiceException
import com.shageldi.kmpdemo.data.SearchService
import com.shageldi.kmpdemo.data.SearchServiceException
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

fun main() {
    embeddedServer(Netty, port = SERVER_PORT) {
        install(CORS) {
            anyHost()
        }
        module()

    }.start(wait = true)
}

fun Application.module() {
    // Create HTTP client
    val httpClient = HttpClient(CIO)

    val moviesService = MoviesService(httpClient)
    val searchService = SearchService(httpClient)
    val json = Json {
        prettyPrint = true
        isLenient = true
        ignoreUnknownKeys = true
    }

    routing {
        get("/") {
            call.respondText("Ktor: ${Greeting().greet()}")
        }

        get("/api/movies") {
            try {
                val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
                val category = call.request.queryParameters["category"]?.toIntOrNull()

                val moviesResponse = moviesService.getMovies(page, category)
                val jsonString = json.encodeToString(moviesResponse)
                call.respondText(jsonString, ContentType.Application.Json)
            } catch (e: MoviesServiceException) {
                val errorJson = json.encodeToString(mapOf("error" to e.message))
                call.respondText(
                    errorJson,
                    ContentType.Application.Json,
                    HttpStatusCode.InternalServerError
                )
            } catch (e: Exception) {
                val errorJson =
                    json.encodeToString(mapOf("error" to "An unexpected error occurred: ${e.message}"))
                call.respondText(
                    errorJson,
                    ContentType.Application.Json,
                    HttpStatusCode.InternalServerError
                )
            }
        }

        get("/api/search") {
            try {
                val query =
                    call.request.queryParameters["q"] ?: call.request.queryParameters["query"] ?: ""
                val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1


                println(query)

                if (query.isBlank()) {
                    val errorJson =
                        json.encodeToString(mapOf("error" to "Query parameter 'q' or 'query' is required"))
                    call.respondText(
                        errorJson,
                        ContentType.Application.Json,
                        HttpStatusCode.BadRequest
                    )
                    return@get
                }

                val searchResponse = searchService.searchMovies(query, page)
                val jsonString = json.encodeToString(searchResponse)
                call.respondText(jsonString, ContentType.Application.Json)
            } catch (e: SearchServiceException) {
                val errorJson = json.encodeToString(mapOf("error" to e.message))
                call.respondText(
                    errorJson,
                    ContentType.Application.Json,
                    HttpStatusCode.InternalServerError
                )
            } catch (e: Exception) {
                val errorJson =
                    json.encodeToString(mapOf("error" to "An unexpected error occurred: ${e.message}"))
                call.respondText(
                    errorJson,
                    ContentType.Application.Json,
                    HttpStatusCode.InternalServerError
                )
            }
        }
    }
}