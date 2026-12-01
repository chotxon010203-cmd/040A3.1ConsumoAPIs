package com.example.a040a31consumoapis.data.remote

import com.example.a040a31consumoapis.BuildConfig
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Single Retrofit/OkHttp instance for the whole app.
 *
 * Created once: building an [OkHttpClient] per request would throw away the connection pool
 * and the DNS cache, which is what keeps the list scrolling smooth.
 */
object PokeApiClient {

    private const val BASE_URL = "https://pokeapi.co/api/v2/"

    /** PokéAPI keeps growing; unknown keys must never break deserialization. */
    val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                // Network logs are a debugging aid, never shipped in release builds.
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            },
        )
        .build()

    val service: PokeApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(httpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(PokeApiService::class.java)
}
