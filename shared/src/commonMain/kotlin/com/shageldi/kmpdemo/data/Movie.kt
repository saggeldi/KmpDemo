package com.shageldi.kmpdemo.data

import kotlinx.serialization.Serializable
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

@OptIn(ExperimentalJsExport::class)
@JsExport
@Serializable
data class Movie(
    val id: String,
    val title: String,
    val imageUrl: String,
    val watchUrl: String,
    val rating: Int,
    val year: String,
    val country: String,
    val genre: String,
    val duration: String,
    val uploadDate: String,
    val viewCount: String,
    val seriesInfo: String? = null
)

@OptIn(ExperimentalJsExport::class)
@JsExport
@Serializable
data class MoviesResponse(
    val movies: List<Movie>,
    val currentPage: Int,
    val totalPages: Int,
    val hasNextPage: Boolean,
    val hasPreviousPage: Boolean
)