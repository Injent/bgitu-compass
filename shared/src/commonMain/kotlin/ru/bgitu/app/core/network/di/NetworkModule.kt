package ru.bgitu.app.core.network.di

import io.ktor.client.HttpClient
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.io.EOFException
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ru.bgitu.app.platform.AppInfo as BuildConfig
import ru.bgitu.app.core.common.exception.ApiException
import ru.bgitu.app.core.common.exception.NetworkException
import ru.bgitu.app.core.network.service.CompassApi

val networkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            coerceInputValues = true
        }
    }

    single {
        val json = get<Json>()

        HttpClient {
            expectSuccess = true
            followRedirects = true

            install(ContentNegotiation) {
                json(get())
            }

            defaultRequest {
                header(HttpHeaders.ContentType, ContentType.Application.Json)
                url(BuildConfig.BASE_URL)
            }

            install(HttpRequestRetry) {
                maxRetries = 2
                exponentialDelay()
                retryOnExceptionIf { _, e ->
                    e is NetworkException
                }
            }

            HttpResponseValidator {
                handleResponseExceptionWithRequest { cause, _ ->
                    val mappedException = when (cause) {
                        is HttpRequestTimeoutException,
                        is ConnectTimeoutException,
                        is UnresolvedAddressException,
                        is EOFException,
                        is kotlinx.io.IOException -> NetworkException(cause)
                        is ClientRequestException,
                        is ServerResponseException -> ApiException(
                            cause = cause,
                            code = cause.response.status.value,
                            errorBody = cause.response.bodyAsText(),
                            message = cause.response.status.toString(),
                            format = json
                        )
                        else -> cause
                    }

                    throw mappedException
                }
            }
        }
    }

    singleOf(::CompassApi)
}
