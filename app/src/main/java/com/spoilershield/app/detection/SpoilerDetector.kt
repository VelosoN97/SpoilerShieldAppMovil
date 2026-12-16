
package com.spoilershield.app.detection

import java.text.Normalizer
import java.util.Locale

data class SpoilerMatch(
    val title: String,
    val mediaType: String
)

object SpoilerDetector {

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

        // Comprobar si el texto contiene algún indicador de spoiler.
        val containsSpoilerIndicator = spoilerIndicators.any { indicator ->

            val pattern = Regex(
                "(?<![a-z0-9])${Regex.escape(indicator)}(?![a-z0-9])"
            )

            pattern.containsMatchIn(normalizedText)
        }

        // Sin indicios de spoiler, no generar coincidencias.
        if (!containsSpoilerIndicator) {
            return emptyList()
        }

        // Buscar los títulos protegidos.
        return protectedTitles.filter { protectedMedia ->

            val normalizedTitle = normalize(protectedMedia.title)

            if (normalizedTitle.isBlank()) {
                false
            } else {

                val pattern = Regex(
                    "(?<![a-z0-9])${Regex.escape(normalizedTitle)}(?![a-z0-9])"
                )

                pattern.containsMatchIn(normalizedText)
            }
        }
    }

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
