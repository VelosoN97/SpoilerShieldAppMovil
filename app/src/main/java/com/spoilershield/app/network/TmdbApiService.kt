package com.spoilershield.app.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface TmdbApiService {

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("language") language: String = "es-CL",
        @Query("include_adult") includeAdult: Boolean = false
    ): Response<TmdbSearchResponse>

    @GET("search/tv")
    suspend fun searchSeries(
        @Query("query") query: String,
        @Query("language") language: String = "es-CL"
    ): Response<TmdbSearchResponse>
}