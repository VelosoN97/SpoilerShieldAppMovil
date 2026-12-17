
package com.spoilershield.app.detection

import java.text.Normalizer
import java.util.Locale

data class SpoilerMatch(
    val title: String,
    val mediaType: String
)

object SpoilerDetector {

    // Títulos alternativos conocidos.
    // Las equivalencias se pueden ampliar posteriormente.
    private val titleAliases = mapOf(
        "vengadores doomsday" to listOf(
            "avengers doomsday"
        ),
        "avengers doomsday" to listOf(
            "vengadores doomsday"
        )
    )

    // Expresiones que pueden indicar una revelación argumental.
    private val spoilerIndicators = listOf(

        // Español
        "muere",
        "muerto",
        "muerta",
        "fallece",
        "asesinado",
        "asesinada",
        "traiciona",
        "traicion",
        "sobrevive",
        "sobreviviente",
        "revela su identidad",
        "identidad secreta",
        "verdadero villano",
        "verdadera identidad",
        "el final revela",
        "final explicado",
        "escena post creditos",
        "escena despues de los creditos",
        "gran revelacion",
        "plot twist",
        "giro inesperado",

        // Inglés
        "dies",
        "dead",
        "killed",
        "betrays",
        "betrayal",
        "survives",
        "secret identity",
        "true villain",
        "ending explained",
        "the ending reveals",
        "post credits scene",
        "after credits scene",
        "major revelation",
        "shocking twist"
    ).map { normalize(it) }

    fun detect(
        recognizedText: String,
        protectedTitles: List<SpoilerMatch>
    ): List<SpoilerMatch> {

        if (recognizedText.isBlank() || protectedTitles.isEmpty()) {
            return emptyList()
        }

        val normalizedText = normalize(recognizedText)

        // Comprobar indicadores de posibles spoilers.
        val containsSpoilerIndicator = spoilerIndicators.any { indicator ->

            val pattern = Regex(
                "(?<![a-z0-9])${Regex.escape(indicator)}(?![a-z0-9])"
            )

            pattern.containsMatchIn(normalizedText)
        }

        if (!containsSpoilerIndicator) {
            return emptyList()
        }

        // Comprobar títulos protegidos y sus variantes.
        return protectedTitles.filter { protectedMedia ->

            val variants = getTitleVariants(protectedMedia.title)

            variants.any { variant ->

                if (variant.isBlank()) {
                    false
                } else {

                    val pattern = Regex(
                        "(?<![a-z0-9])${Regex.escape(variant)}(?![a-z0-9])"
                    )

                    pattern.containsMatchIn(normalizedText)
                }
            }
        }
    }

    /**
     * Obtiene el título original y sus títulos alternativos.
     */
    private fun getTitleVariants(title: String): Set<String> {

        val normalizedTitle = normalize(title)

        val variants = mutableSetOf(normalizedTitle)

        // Buscar equivalencias registradas.
        titleAliases[normalizedTitle]?.let { aliases ->
            variants.addAll(aliases.map { normalize(it) })
        }

        return variants
    }

    /**
     * Normaliza mayúsculas, acentos y signos de puntuación.
     */
    private fun normalize(text: String): String {

        val withoutAccents = Normalizer.normalize(
            text.lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replace(Regex("\\p{Mn}+"), "")

        return withoutAccents
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
    }
}
