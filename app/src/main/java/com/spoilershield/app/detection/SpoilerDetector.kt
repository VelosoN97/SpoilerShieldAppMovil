
package com.spoilershield.app.detection

import java.text.Normalizer
import java.util.Locale

data class SpoilerMatch(
    val title: String,
    val mediaType: String
)

object SpoilerDetector {

    fun detect(
        recognizedText: String,
        protectedTitles: List<SpoilerMatch>
    ): List<SpoilerMatch> {

        if (recognizedText.isBlank() || protectedTitles.isEmpty()) {
            return emptyList()
        }

        val normalizedText = normalize(recognizedText)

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
