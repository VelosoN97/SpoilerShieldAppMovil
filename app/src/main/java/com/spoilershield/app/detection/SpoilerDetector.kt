
package com.spoilershield.app.detection

import java.text.Normalizer
import java.util.Locale

data class SpoilerMatch(
    val title: String,
    val mediaType: String,
    val originalTitle: String? = null,
    val alternativeTitles: List<String> = emptyList()
)

object SpoilerDetector {

    private val titleAliases = mapOf(
        "vengadores doomsday" to listOf("avengers doomsday"),
        "avengers doomsday" to listOf("vengadores doomsday")
    )

    // Indicadores habituales de posibles spoilers.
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
        "sobrevivir",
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
        "die",
        "dead",
        "killed",
        "betrays",
        "betrayal",
        "survive",
        "survives",
        "survived",
        "survivor",
        "secret identity",
        "true villain",
        "ending explained",
        "the ending reveals",
        "post credits scene",
        "after credits scene",
        "major revelation",
        "shocking twist"
    ).map { normalize(it) }

    // Negaciones que pueden cambiar el sentido de un indicador.
    private val negationIndicators = listOf(
        "no",
        "not",
        "never",
        "nobody",
        "no one",
        "neither",
        "dont",
        "doesnt",
        "didnt",
        "isnt",
        "wasnt",
        "cant",
        "cannot",
        "ningun",
        "ninguna",
        "ninguno",
        "nadie",
        "nunca",
        "jamas",
        "tampoco"
    ).map { normalize(it) }

    // Indicadores relacionados con sobrevivir.
    // Una negación delante de ellos también puede revelar un spoiler.
    private val survivalIndicators = setOf(
        "sobrevive",
        "sobrevivir",
        "sobreviviente",
        "survive",
        "survives",
        "survived",
        "survivor"
    )

    fun detect(
        recognizedBlocks: List<String>,
        protectedTitles: List<SpoilerMatch>
    ): List<SpoilerMatch> {

        if (recognizedBlocks.isEmpty() || protectedTitles.isEmpty()) {
            return emptyList()
        }

        val normalizedBlocks = recognizedBlocks
            .filter { it.isNotBlank() }
            .map { normalize(it) }

        return protectedTitles.filter { protectedMedia ->

            val variants = getTitleVariants(protectedMedia)

            normalizedBlocks.any { block ->

                val titleFound = variants.any { variant ->

                    if (variant.isBlank()) {
                        false
                    } else {

                        val titlePattern = Regex(
                            "(?<![a-z0-9])${Regex.escape(variant)}(?![a-z0-9])"
                        )

                        titlePattern.containsMatchIn(block)
                    }
                }

                titleFound && containsSpoilerIndicator(block)
            }
        }
    }

    private fun containsSpoilerIndicator(text: String): Boolean {

        return spoilerIndicators.any { indicator ->

            val pattern = Regex(
                "(?<![a-z0-9])${Regex.escape(indicator)}(?![a-z0-9])"
            )

            pattern.findAll(text).any { match ->

                val precedingWords = text
                    .substring(0, match.range.first)
                    .trim()
                    .split(Regex("\\s+"))
                    .takeLast(3)

                val precedingContext = precedingWords.joinToString(" ")

                val isNegated = negationIndicators.any { negation ->

                    val negationPattern = Regex(
                        "(?<![a-z0-9])${Regex.escape(negation)}(?![a-z0-9])"
                    )

                    negationPattern.containsMatchIn(precedingContext)
                }

                // "No muere" o "does not die" no activan alerta.
                // "No sobrevive" o "does not survive" sí pueden ser spoilers.
                if (indicator in survivalIndicators) {
                    true
                } else {
                    !isNegated
                }
            }
        }
    }

    private fun getTitleVariants(
        media: SpoilerMatch
    ): Set<String> {

        val variants = mutableSetOf<String>()

        val titles = listOfNotNull(
            media.title,
            media.originalTitle
        ) + media.alternativeTitles

        titles.forEach { title ->

            val normalizedTitle = normalize(title)

            if (normalizedTitle.isNotBlank()) {

                variants.add(normalizedTitle)

                titleAliases[normalizedTitle]?.let { aliases ->

                    variants.addAll(
                        aliases.map { normalize(it) }
                    )
                }
            }
        }

        return variants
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
