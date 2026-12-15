
package com.spoilershield.app.repository

import com.spoilershield.app.network.RetrofitClient
import com.spoilershield.app.network.TmdbMedia

class TmdbRepository {

    private val api = RetrofitClient.api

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
}
