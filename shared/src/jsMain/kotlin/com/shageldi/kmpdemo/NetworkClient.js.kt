package com.shageldi.kmpdemo

import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import io.ktor.client.plugins.HttpRedirect
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.browser.window
import kotlinx.serialization.json.Json

actual fun httpClient() = HttpClient(Js) {
    install(HttpTimeout) {
        requestTimeoutMillis = 1000000L
        socketTimeoutMillis = 1000000L
        connectTimeoutMillis = 1000000L

    }

    defaultRequest {
        header("Content-Type", "application/json")
        header("X-Device-Name", window.navigator.platform)
        header("X-Device-Model", window.navigator.userAgent)
        header("X-Device-Firmware", window.navigator.vendor)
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