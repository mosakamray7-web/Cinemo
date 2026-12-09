package com.cinemo.app.data.tmdb

import com.cinemo.app.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object TmdbClient {
    private val authInterceptor = Interceptor { chain ->
        val token = BuildConfig.TMDB_READ_ACCESS_TOKEN
        val requestBuilder = chain.request().newBuilder()
            .header("accept", "application/json")
        if (token.isNotBlank()) requestBuilder.header("Authorization", "Bearer $token")
        chain.proceed(requestBuilder.build())
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .build()

    val service: TmdbService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/3/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbService::class.java)
    }

    fun isConfigured(): Boolean = BuildConfig.TMDB_READ_ACCESS_TOKEN.isNotBlank()
}
