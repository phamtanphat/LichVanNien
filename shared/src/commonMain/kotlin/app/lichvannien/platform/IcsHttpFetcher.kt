package app.lichvannien.platform

sealed interface HttpFetchResult {
    data class Success(val body: String) : HttpFetchResult
    data object PayloadTooLarge : HttpFetchResult
    data class Failure(val reason: String) : HttpFetchResult
}

interface IcsHttpFetcher {
    suspend fun fetchHttps(
        url: String,
        maxBytes: Int = 2 * 1024 * 1024,
        timeoutMillis: Int = 15_000,
    ): HttpFetchResult
}

expect fun createIcsHttpFetcher(): IcsHttpFetcher
