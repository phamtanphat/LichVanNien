package app.lichvannien.platform

import app.lichvannien.domain.ics.IcsParser
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSData
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSMutableURLRequest
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLSession
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataTaskWithRequest
import platform.Foundation.setValue
import kotlin.coroutines.resume

private class IosIcsHttpFetcher : IcsHttpFetcher {

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun fetchHttps(
        url: String,
        maxBytes: Int,
        timeoutMillis: Int,
    ): HttpFetchResult {
        val (normalized, validationError) = IcsParser.validateAndNormalizeFeedUrl(url)
        if (validationError != null || normalized == null) {
            return HttpFetchResult.Failure(validationError?.messageVi ?: "URL không hợp lệ.")
        }
        val nsUrl = NSURL.URLWithString(normalized)
            ?: return HttpFetchResult.Failure("URL không hợp lệ.")

        val request = NSMutableURLRequest.requestWithURL(nsUrl).apply {
            setTimeoutInterval(timeoutMillis / 1000.0)
            setValue("text/calendar, text/plain;q=0.9", forHTTPHeaderField = "Accept")
        }

        return suspendCancellableCoroutine { cont ->
            val task = NSURLSession.sharedSession.dataTaskWithRequest(request) { data, response, error ->
                if (!cont.isActive) return@dataTaskWithRequest
                when {
                    error != null -> cont.resume(HttpFetchResult.Failure(error.localizedDescription))
                    response is NSHTTPURLResponse && response.statusCode !in 200L..299L ->
                        cont.resume(HttpFetchResult.Failure("Máy chủ trả về mã HTTP ${response.statusCode}."))
                    data == null -> cont.resume(HttpFetchResult.Failure("Phản hồi rỗng."))
                    data.length.toLong() > maxBytes.toLong() -> cont.resume(HttpFetchResult.PayloadTooLarge)
                    else -> {
                        val text = decodeUtf8(data)
                        cont.resume(
                            if (text != null) {
                                HttpFetchResult.Success(text)
                            } else {
                                HttpFetchResult.Failure("Không thể đọc nội dung UTF-8.")
                            },
                        )
                    }
                }
            }
            cont.invokeOnCancellation { task.cancel() }
            task.resume()
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun decodeUtf8(data: NSData): String? =
        NSString.create(data = data, encoding = NSUTF8StringEncoding)?.toString()
}

actual fun createIcsHttpFetcher(): IcsHttpFetcher = IosIcsHttpFetcher()
