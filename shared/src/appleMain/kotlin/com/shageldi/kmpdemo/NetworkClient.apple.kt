package com.shageldi.kmpdemo

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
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
import platform.UIKit.UIDevice

actual fun httpClient() = HttpClient(Darwin) {
    engine {
        configureRequest {
            setAllowsCellularAccess(true)
        }
    }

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
        header("X-Device-Name", UIDevice.currentDevice.name())
        header("X-Device-Model", UIDevice.currentDevice.model())
        header("X-Device-Firmware", UIDevice.currentDevice.systemName())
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