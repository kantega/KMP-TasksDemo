package no.kantega.tasksdemo.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.http.takeFrom
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

actual fun defaultApiClient(baseUrl: String): HttpClient = HttpClient(Js) {
    expectSuccess = true
    install(Resources)
    defaultRequest {
        url.takeFrom(baseUrl)
    }
    install(ContentNegotiation) {
        json(apiJson)
    }
}

/** Backend base URL used to build [sharedApiClient]. Override via [configureApiBaseUrl]. */
private var apiBaseUrl: String = DEFAULT_BASE_URL

/**
 * Points the shared API client at [baseUrl]. Must be called once at app startup, before the
 * first API request — [sharedApiClient] is built lazily on first use and cannot be reconfigured
 * afterwards.
 */
@JsExport
fun configureApiBaseUrl(baseUrl: String) {
    apiBaseUrl = baseUrl
}

val sharedApiClient: HttpClient by lazy { defaultApiClient(apiBaseUrl) }


val apiScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
