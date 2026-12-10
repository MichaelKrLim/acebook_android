package com.example.acebook_android

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import okio.Buffer
import retrofit2.HttpException

suspend fun <T> tryAndLogCall(
    block: suspend () -> T,
): T? {
    return try {
        withContext(Dispatchers.IO) { block() }
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val (requestInfo, errorBody) =
            withContext(Dispatchers.IO) {
                val request = formatRequest(e.response()?.raw()?.request)
                val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
                request to body
            }
        Log.e(
            "Api call",
            "HTTP error ${e.code()}: ${e.message()}\nRequest: $requestInfo\nResponse body: $errorBody",
            e,
        )
        null
    } catch (e: Exception) {
        Log.e("Api call", "API call failed: ${e.message}", e)
        null
    }
}

private fun formatRequest(request: Request?): String {
    if (request == null) return "unknown"
    val body = request.body
    val bodyText =
        when {
            body == null -> "<none>"
            body.isOneShot() -> "<one-shot body>"
            else ->
                runCatching { Buffer().apply { body.writeTo(this) }.readUtf8() }
                    .getOrElse { "<unreadable: ${it.message}>" }
        }
    val contentType = body?.contentType()?.toString()
    val headers = buildString {
        if (contentType != null && request.header("Content-Type") == null) {
            append("Content-Type: $contentType\n")
        }
        append(request.headers)
    }.trim()
    return buildString {
        append("${request.method} ${request.url}")
        if (headers.isNotEmpty()) {
            append("\nHeaders:\n$headers")
        }
        append("\nBody: $bodyText")
    }
}
