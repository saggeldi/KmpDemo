package com.shageldi.kmpdemo

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpRedirect
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import java.net.InetAddress

actual fun httpClient() = HttpClient(CIO) {
    install(HttpTimeout) {
        requestTimeoutMillis = 1000000L
        socketTimeoutMillis = 1000000L
        connectTimeoutMillis = 1000000L

    }

    followRedirects = true
    install(HttpRedirect) {
        checkHttpMethod = false
    }



    defaultRequest {
        header("Content-Type", "application/json")
        header("Accept", "application/vnd.github+json")
        header("X-Device-Name", InetAddress.getLocalHost().hostName)
        header("X-Device-Model", InetAddress.getLocalHost().address)
        header("X-Device-Firmware", InetAddress.getLocalHost().hostAddress)
        url(BASE_URL)

    }
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }
    install(Logging) {
        logger = object: Logger {
            override fun log(message: String) {
                println(message)
            }
        }
        level = LogLevel.HEADERS
    }
}