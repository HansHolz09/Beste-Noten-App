package com.hansholz.bestenotenapp.api

import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import io.ktor.client.plugins.HttpResponseValidator
import kotlinx.io.IOException

actual fun createHttpClient(forLogin: Boolean): HttpClient =
    HttpClient(Js) {
        commonHttpClientConfig(this, forLogin)
        // Ktor's JS engine reports failed fetches as kotlin.Error
        HttpResponseValidator {
            handleResponseExceptionWithRequest { cause, _ -> if (cause is Error) throw IOException(cause.message, cause) }
        }
    }
