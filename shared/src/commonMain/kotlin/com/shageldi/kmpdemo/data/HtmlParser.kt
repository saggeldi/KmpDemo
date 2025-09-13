package com.shageldi.kmpdemo.data

class HtmlParser {
    
    fun parseMoviesFromHtml(html: String): List<Movie> {
        val movies = mutableListOf<Movie>()
        
        // Find all movie containers
        val movieContainers = extractMovieContainers(html)
        
        movieContainers.forEach { container ->
            try {
                val movie = parseMovieContainer(container)
                movies.add(movie)
            } catch (e: Exception) {
                // Skip invalid movie entries
                println("Error parsing movie: ${e.message}")
            }
        }
        
        return movies
    }
    
    fun parsePaginationInfo(html: String): PaginationInfo {
        val currentPageRegex = """<li class="page-item active"[^>]*><span class="page-link">(\d+)</span></li>""".toRegex()
        val lastPageRegex = """<li class="page-item"><a class="page-link" href="[^"]*page=(\d+)">(\d+)</a></li>""".toRegex()
        val nextPageRegex = """<a class="page-link" href="[^"]*page=(\d+)" rel="next"""".toRegex()
        
        val currentPage = currentPageRegex.find(html)?.groupValues?.get(1)?.toIntOrNull() ?: 1
        val allPageMatches = lastPageRegex.findAll(html).toList()
        val lastPage = allPageMatches.lastOrNull()?.groupValues?.get(2)?.toIntOrNull() ?: currentPage
        val hasNext = nextPageRegex.find(html) != null
        val hasPrevious = currentPage > 1
        
        return PaginationInfo(currentPage, lastPage, hasNext, hasPrevious)
    }
    
    private fun extractMovieContainers(html: String): List<String> {
        val containers = mutableListOf<String>()
        
        // Check if this is a search results page
        if (html.contains("""<div class="product col-md-12">""")) {
            return extractSearchResultContainers(html)
        }
        
        // Original movie listing containers
        var startIndex = 0
        while (true) {
            val containerStart = html.indexOf("""<div class="col-md-3 col-lg-2 px-2">""", startIndex)
            if (containerStart == -1) break
            
            val containerEnd = findClosingDiv(html, containerStart)
            if (containerEnd == -1) break
            
            containers.add(html.substring(containerStart, containerEnd))
            startIndex = containerEnd
        }
        
        return containers
    }
    
    private fun extractSearchResultContainers(html: String): List<String> {
        val containers = mutableListOf<String>()
        var startIndex = 0
        
        while (true) {
            val containerStart = html.indexOf("""<div class="product col-md-12">""", startIndex)
            if (containerStart == -1) break
            
            // Find the end of this product container
            val nextContainerStart = html.indexOf("""<div class="product col-md-12">""", containerStart + 1)
            val containerEnd = if (nextContainerStart == -1) {
                // This is the last container, find the end of the content
                val endIndex = html.indexOf("</div>", containerStart + 500)
                if (endIndex != -1) endIndex + 6 else html.length
            } else {
                nextContainerStart
            }
            
            containers.add(html.substring(containerStart, containerEnd))
            startIndex = containerEnd
        }
        
        println("Found ${containers.size} search result containers")
        return containers
    }
    
    private fun findClosingDiv(html: String, startPos: Int): Int {
        var depth = 0
        var pos = startPos
        var inTag = false
        var inAttribute = false
        var attributeQuote: Char? = null
        
        while (pos < html.length) {
            val char = html[pos]
            
            when {
                !inTag && char == '<' -> {
                    inTag = true
                    val tagStart = pos + 1
                    
                    // Check if it's a closing tag
                    if (pos + 1 < html.length && html[pos + 1] == '/') {
                        val tagEnd = html.indexOf('>', pos)
                        if (tagEnd != -1) {
                            val tagName = html.substring(pos + 2, tagEnd).trim()
                            if (tagName == "div") {
                                depth--
                                if (depth == 0) {
                                    return tagEnd + 1
                                }
                            }
                        }
                    } else {
                        // Opening tag
                        val tagEnd = html.indexOf('>', pos)
                        if (tagEnd != -1) {
                            val tagContent = html.substring(pos + 1, tagEnd)
                            val tagName = tagContent.split(' ', '\t', '\n')[0].trim()
                            if (tagName == "div") {
                                depth++
                            }
                        }
                    }
                }
                inTag && char == '>' && !inAttribute -> {
                    inTag = false
                }
                inTag && (char == '"' || char == '\'') -> {
                    if (!inAttribute) {
                        inAttribute = true
                        attributeQuote = char
                    } else if (char == attributeQuote) {
                        inAttribute = false
                        attributeQuote = null
                    }
                }
            }
            
            pos++
        }
        
        return -1
    }
    
    private fun parseMovieContainer(container: String): Movie {
        val id = extractMovieId(container)
        val title = extractTitle(container)
        val imageUrl = extractImageUrl(container)
        val watchUrl = extractWatchUrl(container)
        val rating = extractRating(container)
        val movieInfo = extractMovieInfo(container)
        val uploadDate = extractUploadDate(container)
        val viewCount = extractViewCount(container)
        val seriesInfo = extractSeriesInfo(container)
        
        return Movie(
            id = id,
            title = title,
            imageUrl = imageUrl,
            watchUrl = watchUrl,
            rating = rating,
            year = movieInfo.year,
            country = movieInfo.country,
            genre = movieInfo.genre,
            duration = movieInfo.duration,
            uploadDate = uploadDate,
            viewCount = viewCount,
            seriesInfo = seriesInfo
        )
    }
    
    private fun extractMovieId(container: String): String {
        val regex = """href="https://horjuntv\.com\.tm/ru/watch/([^"]+)"""".toRegex()
        return regex.find(container)?.groupValues?.get(1) ?: ""
    }
    
    private fun extractTitle(container: String): String {
        val regex = """title="([^"]+)"""".toRegex()
        val title = regex.find(container)?.groupValues?.get(1) ?: ""
        return title.ifEmpty {
            // Fallback: extract from anchor text
            val anchorRegex = """<a[^>]+>([^<]+)</a>""".toRegex()
            anchorRegex.findAll(container).lastOrNull()?.groupValues?.get(1)?.trim() ?: ""
        }
    }
    
    private fun extractImageUrl(container: String): String {
        val regex = """<img[^>]+src="([^"]+)"""".toRegex()
        return regex.find(container)?.groupValues?.get(1) ?: ""
    }
    
    private fun extractWatchUrl(container: String): String {
        val regex = """href="(https://horjuntv\.com\.tm/ru/watch/[^"]+)"""".toRegex()
        return regex.find(container)?.groupValues?.get(1) ?: ""
    }
    
    private fun extractRating(container: String): Int {
        val regex = """<div class="nbl-ratingCompact__valueInteger">\s*(\d+)\s*</div>""".toRegex()
        return regex.find(container)?.groupValues?.get(1)?.toIntOrNull() ?: 5
    }
    
    private fun extractMovieInfo(container: String): MovieInfo {
        val infoRegex = """<div style="margin-left: 5px;" class="nbl-poster__propertiesRow">\s*(.*?)\s*</div>""".toRegex()
        val matches = infoRegex.findAll(container).toList()
        
        val firstInfo = matches.getOrNull(0)?.groupValues?.get(1) ?: ""
        val duration = matches.getOrNull(1)?.groupValues?.get(1) ?: ""
        
        return parseFirstInfoLine(firstInfo, duration)
    }
    
    private fun parseFirstInfoLine(info: String, duration: String): MovieInfo {
        // Remove HTML tags and clean up text
        val cleanInfo = info.replace("""<[^>]+>""".toRegex(), "").trim()
        val parts = cleanInfo.split(",").map { it.trim() }
        
        val year = parts.getOrNull(0) ?: ""
        val country = parts.getOrNull(1) ?: ""
        val genre = parts.getOrNull(2) ?: ""
        
        return MovieInfo(year, country, genre, duration.trim())
    }
    
    private fun extractUploadDate(container: String): String {
        val regex = """<i class="fas fa-calendar-alt"></i>\s*(.*?)</a>""".toRegex()
        return regex.find(container)?.groupValues?.get(1)?.trim() ?: ""
    }
    
    private fun extractViewCount(container: String): String {
        val regex = """<i class="fas fa-eye"></i>&nbsp;(\d+)</a>""".toRegex()
        return regex.find(container)?.groupValues?.get(1) ?: "0"
    }
    
    private fun extractSeriesInfo(container: String): String? {
        val regex = """<div class="nbl-textBadge__text">\s*(.*?)\s*</div>""".toRegex()
        return regex.find(container)?.groupValues?.get(1)?.trim()
    }
}

data class MovieInfo(
    val year: String,
    val country: String,
    val genre: String,
    val duration: String
)

data class PaginationInfo(
    val currentPage: Int,
    val totalPages: Int,
    val hasNext: Boolean,
    val hasPrevious: Boolean
)