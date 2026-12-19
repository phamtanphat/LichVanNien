package app.lichvannien.platform

import app.lichvannien.domain.ics.IcsParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

private class AndroidIcsHttpFetcher : IcsHttpFetcher {
    override suspend fun fetchHttps(
        url: String,
        maxBytes: Int,
        timeoutMillis: Int,
    ): HttpFetchResult = withContext(Dispatchers.IO) {
        var currentUrl = url
        var redirects = 0
        var finalResult: HttpFetchResult? = null

        while (finalResult == null && redirects <= MAX_REDIRECTS) {
            val (normalized, validationError) = IcsParser.validateAndNormalizeFeedUrl(currentUrl)
            if (validationError != null || normalized == null) {
                finalResult = HttpFetchResult.Failure(validationError?.messageVi ?: "URL không hợp lệ.")
            } else {
                val step = executeRequest(normalized, maxBytes, timeoutMillis)
                when (step) {
                    is RequestStep.Redirect -> {
                        currentUrl = step.nextUrl
                        redirects += 1
                    }
                    is RequestStep.Terminal -> finalResult = step.result
                }
            }
        }
        finalResult ?: HttpFetchResult.Failure("Quá nhiều lần chuyển hướng (> $MAX_REDIRECTS).")
    }

    private sealed interface RequestStep {
        data class Redirect(val nextUrl: String) : RequestStep
        data class Terminal(val result: HttpFetchResult) : RequestStep
    }

    private fun executeRequest(
        targetUrl: String,
        maxBytes: Int,
        timeoutMillis: Int,
    ): RequestStep = runCatching {
        val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = false
            connectTimeout = timeoutMillis
            readTimeout = timeoutMillis
            setRequestProperty("Accept", "text/calendar, text/plain;q=0.9")
        }
        try {
            val code = conn.responseCode
            val location = conn.getHeaderField("Location")
            when {
                code in 301..308 && !location.isNullOrBlank() -> RequestStep.Redirect(location)
                code !in 200..299 -> RequestStep.Terminal(HttpFetchResult.Failure("Máy chủ trả về mã HTTP $code."))
                else -> RequestStep.Terminal(readBoundedBody(conn, maxBytes))
            }
        } finally {
            conn.disconnect()
        }
    }.getOrElse { err ->
        RequestStep.Terminal(HttpFetchResult.Failure(err.message ?: "Không thể kết nối máy chủ lịch."))
    }

    private fun readBoundedBody(conn: HttpURLConnection, maxBytes: Int): HttpFetchResult {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        conn.inputStream.use { stream ->
            while (true) {
                val read = stream.read(buffer)
                if (read < 0) break
                total += read
                if (total > maxBytes) return HttpFetchResult.PayloadTooLarge
                out.write(buffer, 0, read)
            }
        }
        return HttpFetchResult.Success(out.toString(Charsets.UTF_8.name()))
    }

    companion object {
        private const val MAX_REDIRECTS = 3
    }
}

actual fun createIcsHttpFetcher(): IcsHttpFetcher = AndroidIcsHttpFetcher()
