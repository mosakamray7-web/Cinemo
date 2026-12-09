package com.cinemo.app.data.sources

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Optional gateway discovered in the uploaded APK.
 *
 * This is an external service owned/operated outside Cinemo. It is not enabled
 * automatically in the UI. Confirm service permission, availability and terms
 * before using it in a public release.
 */
object DiscoveredGatewayClient {
    private const val BASE_URL = "https://api.hamyra.xyz/"

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val service: DiscoveredGatewayService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DiscoveredGatewayService::class.java)
    }
}
