
package com.spoilershield.app.network

import com.spoilershield.app.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object RetrofitClient {

    private const val BASE_URL = "https://api.themoviedb.org/3/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->

            val originalRequest = chain.request()

            val newRequest = originalRequest.newBuilder()
                .addHeader(
                    "Authorization",
                    "Bearer ${BuildConfig.TMDB_READ_ACCESS_TOKEN}"
                )
                .addHeader(
                    "accept",
                    "application/json"
                )
                .build()

            chain.proceed(newRequest)
        }
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: TmdbApiService =
        retrofit.create(TmdbApiService::class.java)
}
