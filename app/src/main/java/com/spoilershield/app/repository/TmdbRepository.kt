
package com.spoilershield.app.repository

import com.spoilershield.app.network.RetrofitClient
import com.spoilershield.app.network.TmdbMedia

class TmdbRepository {

    private val api = RetrofitClient.api

    // Buscar películas
    suspend fun searchMovies(
        query: String
    ): Result<List<TmdbMedia>> {

        return try {
            val response = api.searchMovies(query)

            if (response.isSuccessful) {
                Result.success(
                    response.body()?.results ?: emptyList()
                )
            } else {
                Result.failure(
                    Exception(
                        "Error al buscar películas: ${response.code()}"
                    )
                )
            }

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // Buscar series
    suspend fun searchSeries(
        query: String
    ): Result<List<TmdbMedia>> {

        return try {
            val response = api.searchSeries(query)

            if (response.isSuccessful) {
                Result.success(
                    response.body()?.results ?: emptyList()
                )
            } else {
                Result.failure(
                    Exception(
                        "Error al buscar series: ${response.code()}"
                    )
                )
            }

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // Obtener detalles de una película
    suspend fun getMovieDetails(
        movieId: Int
    ): Result<TmdbMedia> {

        return try {
            val response = api.getMovieDetails(movieId)

            if (response.isSuccessful) {
                val media = response.body()

                if (media != null) {
                    Result.success(media)
                } else {
                    Result.failure(
                        Exception("TMDb devolvió una respuesta vacía.")
                    )
                }

            } else {
                Result.failure(
                    Exception(
                        "Error al obtener película: ${response.code()}"
                    )
                )
            }

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // Obtener detalles de una serie
    suspend fun getSeriesDetails(
        seriesId: Int
    ): Result<TmdbMedia> {

        return try {
            val response = api.getSeriesDetails(seriesId)

            if (response.isSuccessful) {
                val media = response.body()

                if (media != null) {
                    Result.success(media)
                } else {
                    Result.failure(
                        Exception("TMDb devolvió una respuesta vacía.")
                    )
                }

            } else {
                Result.failure(
                    Exception(
                        "Error al obtener serie: ${response.code()}"
                    )
                )
            }

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
