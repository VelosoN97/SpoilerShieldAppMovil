
package com.spoilershield.app.network

import com.google.gson.annotations.SerializedName

data class TmdbSearchResponse(
    val page: Int,
    val results: List<TmdbMedia>,
    @SerializedName("total_pages")
    val totalPages: Int,
    @SerializedName("total_results")
    var totalResults: Int
)

data class TmdbMedia(
    val id: Int,

    val title: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("original_title")
    val originalTitle: String? = null,

    @SerializedName("original_name")
    val originalName: String? = null,

    @SerializedName("poster_path")
    val posterPath: String? = null,

    @SerializedName("release_date")
    val releaseDate: String? = null,

    @SerializedName("first_air_date")
    val firstAirDate: String? = null,

    val overview: String? = null,

    @SerializedName("media_type")
    val mediaType: String? = null
) {
    val displayTitle: String
        get() = title ?: name ?: "Título desconocido"

    val displayOriginalTitle: String?
        get() = originalTitle ?: originalName

    val displayDate: String
        get() = releaseDate ?: firstAirDate ?: ""
}

// Respuesta de títulos alternativos de películas
data class TmdbMovieAlternativeTitlesResponse(
    val titles: List<TmdbAlternativeTitle> = emptyList()
)

// Respuesta de títulos alternativos de series
data class TmdbSeriesAlternativeTitlesResponse(
    val results: List<TmdbAlternativeTitle> = emptyList()
)

// Modelo individual de un título alternativo
data class TmdbAlternativeTitle(
    val title: String,

    @SerializedName("iso_3166_1")
    val countryCode: String? = null,

    val type: String? = null
)
