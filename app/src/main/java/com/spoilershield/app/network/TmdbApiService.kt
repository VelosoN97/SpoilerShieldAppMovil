
package com.spoilershield.app.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApiService {

    // Buscar películas
    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("language") language: String = "es-CL",
        @Query("include_adult") includeAdult: Boolean = false
    ): Response<TmdbSearchResponse>

    // Buscar series
    @GET("search/tv")
    suspend fun searchSeries(
        @Query("query") query: String,
        @Query("language") language: String = "es-CL"
    ): Response<TmdbSearchResponse>

    // Obtener detalles de una película por su ID
    @GET("movie/{movieId}")
    suspend fun getMovieDetails(
        @Path("movieId") movieId: Int,
        @Query("language") language: String = "es-CL"
    ): Response<TmdbMedia>

    // Obtener detalles de una serie por su ID
    @GET("tv/{seriesId}")
    suspend fun getSeriesDetails(
        @Path("seriesId") seriesId: Int,
        @Query("language") language: String = "es-CL"
    ): Response<TmdbMedia>
}
