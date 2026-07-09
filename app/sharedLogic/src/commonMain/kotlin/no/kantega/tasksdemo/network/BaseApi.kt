package no.kantega.tasksdemo.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json

/** Default backend base URL, used when a client is created without an explicit one. */
const val DEFAULT_BASE_URL = "http://localhost:8080"

expect fun defaultApiClient(baseUrl: String = DEFAULT_BASE_URL): HttpClient

internal val apiJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

internal suspend fun <T> nullOn404(block: suspend () -> T): T? = try {
    block()
} catch (e: ClientRequestException) {
    if (e.response.status == HttpStatusCode.NotFound) null else throw e
}
