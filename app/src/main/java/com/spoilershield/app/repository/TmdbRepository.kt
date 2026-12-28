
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
                    Exception("Error al buscar películas: ${response.code()}")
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
                    Exception("Error al buscar series: ${response.code()}")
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
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Respuesta vacía de TMDb"))
            } else {
                Result.failure(
                    Exception("Error al obtener película: ${response.code()}")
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
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Respuesta vacía de TMDb"))
            } else {
                Result.failure(
                    Exception("Error al obtener serie: ${response.code()}")
                )
            }

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // Obtener títulos alternativos de una película
    suspend fun getMovieAlternativeTitles(
        movieId: Int
    ): Result<List<String>> {

        return try {
            val response = api.getMovieAlternativeTitles(movieId)

            if (response.isSuccessful) {
                val titles = response.body()?.titles
                    ?.map { it.title }
                    ?.filter { it.isNotBlank() }
                    ?: emptyList()

                Result.success(titles)

            } else {
                Result.failure(
                    Exception("Error al obtener títulos alternativos: ${response.code()}")
                )
            }

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    // Obtener títulos alternativos de una serie
    suspend fun getSeriesAlternativeTitles(
        seriesId: Int
    ): Result<List<String>> {

        return try {
            val response = api.getSeriesAlternativeTitles(seriesId)

            if (response.isSuccessful) {
                val titles = response.body()?.results
                    ?.map { it.title }
                    ?.filter { it.isNotBlank() }
                    ?: emptyList()

                Result.success(titles)

            } else {
                Result.failure(
                    Exception("Error al obtener títulos alternativos: ${response.code()}")
                )
            }

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
