package com.hansholz.bestenotenapp.google

import bestenotenapp.composeapp.generated.resources.Res
import bestenotenapp.composeapp.generated.resources.message_google_not_connected
import io.ktor.client.plugins.timeout
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.compose.resources.getString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

abstract class GoogleApi(
    private val authProvider: GoogleAuthProvider,
    private val service: String,
    protected val requestTimeout: Duration = 5.seconds,
) {
    // A rejected token is refreshed once regardless of its stored expiry, e.g. after the device clock was changed
    protected suspend fun authorizedRequest(request: suspend (forceRefresh: Boolean) -> HttpResponse): HttpResponse {
        val response = request(false)
        return if (response.status == HttpStatusCode.Unauthorized) request(true) else response
    }

    protected suspend fun HttpRequestBuilder.authorize(forceRefresh: Boolean) {
        timeout {
            requestTimeoutMillis = requestTimeout.inWholeMilliseconds
            connectTimeoutMillis = 3000
            socketTimeoutMillis = requestTimeout.inWholeMilliseconds
        }
        val token = withTimeout(5.seconds) { authProvider.getAccessToken(forceRefresh) } ?: throw MissingGoogleAuthException(getString(Res.string.message_google_not_connected))
        bearerAuth(token)
        header(HttpHeaders.Accept, ContentType.Application.Json)
    }

    protected suspend fun HttpResponse.orThrow(): HttpResponse = orThrow(service)
}

internal suspend fun HttpResponse.orThrow(service: String): HttpResponse {
    if (status.isSuccess()) return this
    val responseBody = bodyAsText()
    val detail =
        runCatching {
            Json
                .parseToJsonElement(responseBody)
                .jsonObject["error"]
                ?.jsonObject
                ?.get("message")
                ?.jsonPrimitive
                ?.content
        }.getOrNull()
    throw GoogleApiException(service, status.value, detail ?: responseBody.take(500))
}

class GoogleApiException(
    service: String,
    val status: Int,
    detail: String,
) : IllegalStateException("$service ($status): $detail")
